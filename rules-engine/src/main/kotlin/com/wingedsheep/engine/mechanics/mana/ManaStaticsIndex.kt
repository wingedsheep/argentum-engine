package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.core.activeConspiracies
import com.wingedsheep.engine.core.ConspiracyComponent
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.chosenColor
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.EmblemActivatedAbilityComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.RoomFaceStatics
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.AdditionalManaOnTap
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.BonusManaRecipient
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards
import com.wingedsheep.sdk.scripting.MultiplyManaOnSourceTap
import com.wingedsheep.sdk.scripting.OverrideEnchantedLandManaColor
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor
import com.wingedsheep.sdk.scripting.filters.unified.Scope

/**
 * In a tapper's bonus, "you tap" refers to the player activating the mana ability. A player
 * can tap someone else's land, or sacrifice their own land to pay the activation cost.
 */
internal fun AdditionalManaOnSourceTap.matchesTap(
    state: GameState, sourceId: EntityId, tapper: EntityId,
    holder: EntityId, holderController: EntityId, predicates: PredicateEvaluator,
): Boolean {
    val projected = state.projectedState
    val filter = if (recipient == BonusManaRecipient.TAPPING_PLAYER &&
        sourceFilter.controllerPredicate == ControllerPredicate.ControlledByYou
    ) {
        if (holderController != tapper) return false
        if (projected.getController(sourceId) == tapper) sourceFilter else sourceFilter.copy(controllerPredicate = null)
    } else sourceFilter
    return predicates.matches(state, projected, sourceId, filter, PredicateContext(controllerId = holderController, sourceId = holder))
}

/** A projected grant of a mana ability to the holder itself, usable on the battlefield. */
internal val GrantActivatedAbility.isSelfManaGrant: Boolean
    get() = filter.scope == Scope.Self && recipientZone == Zone.BATTLEFIELD &&
        ability.isManaAbility && ability.activateFromZone == Zone.BATTLEFIELD

/**
 * Projection already chose the recipients and applied ability loss in layer order. Read these
 * grants directly off each holder. Adding one entry per land to [ManaStaticsIndex.manaAbilityGrantors]
 * would make every land check every other land, even though each grant reaches only itself.
 */
internal fun ProjectedState.selfGrantedManaAbilities(holder: EntityId): List<ActivatedAbility> {
    val held = getStaticAbilities(holder)
    if (held.isEmpty()) return emptyList()
    return held.mapNotNull { grant ->
        if (grant is GrantActivatedAbility && grant.isSelfManaGrant && holder !in grant.filter.excludedEntities)
            grant.ability else null
    }
}

/**
 * The handful of battlefield statics [ManaSolver] has to consult for *every* candidate mana
 * source, collected in one pass instead of one pass per source.
 *
 * Five of the solver's helpers used to open with `for (id in state.getBattlefield())` and were
 * called once per candidate source, making mana enumeration O(battlefield²) — and enumeration runs
 * at every priority window. Every one of them is hunting for a static that is absent from the vast
 * majority of boards, so the fix is to look for all of them at once, up front: [build] costs one
 * battlefield walk, and each list is empty on a board with no Greenhouse / Fertile Ground /
 * Lavaleaper / Pulse of Llanowar / Shimmerwilds Growth / Virtue of Strength in play, which is
 * nearly all of them.
 *
 * Each bucket reproduces its helper's original collection rules exactly, including where those
 * rules disagree with each other:
 *
 * - [manaAbilityGrantors] skips face-down permanents (CR 708.2) and reads
 *   [RoomFaceStatics.printedStaticAbilities], so an unlocked Room face's grant counts (CR 709.5).
 *   A grant wrapped in a [ConditionalStaticAbility] ("as long as you control six or more lands,
 *   lands you control have …" — The World Tree; Nature's Embrace's "as long as enchanted permanent
 *   is a land") is unwrapped and kept only while its condition holds, evaluated once per build
 *   against the granter — the same gate `CastPermissionUtils.getStaticGrantedAbilitiesWithGranter`
 *   applies for a manual activation, so the auto-payer and a manual tap agree.
 * - The others read `script.staticAbilities` and do **not** skip face-down permanents.
 *
 * Those differences are pre-existing behaviour, preserved deliberately: this is a hoist, not a
 * rules change.
 */
class ManaStaticsIndex private constructor(
    /**
     * [GrantActivatedAbility] statics whose granted ability is a mana ability — Clement, the
     * Worrywort and Greenhouse (battlefield scope), Nature's Embrace (enchanted permanent), The
     * World Tree (gated by a condition). The per-source work that remains is one scope/filter match
     * against each grantor, in `ManaSolver.getStaticGrantedManaAbilities`.
     */
    val manaAbilityGrantors: List<ManaAbilityGrantor>,
    /**
     * [HasAllActivatedAbilitiesOfCards] statics (Mirran Safehouse, Territory Forge, Agatha's Soul
     * Cauldron): a donor card's mana abilities are mana abilities of the receiving permanent, so the
     * solver must see them too. Same face-down / Room rules as [manaAbilityGrantors].
     */
    val donorGrantors: List<DonorGrantor>,
    /**
     * Colors forced onto an enchanted land by an attached [OverrideEnchantedLandManaColor]
     * (Shimmerwilds Growth), keyed by the enchanted land. Later attachments in battlefield order
     * overwrite earlier ones, matching the original loop's last-write-wins.
     *
     * This is now the single source for both the solver and the mana-ability *labeller*
     * (`ManaAbilityEnumerator`), which each carried their own copy of the scan. It must stay in
     * sync with `ActivatedManaAbilityResolver.findEnchantedLandManaColorOverride`, which resolves the
     * same override once per activation — if they disagree, the label, the affordability check and
     * the mana actually produced drift apart.
     */
    val landColorOverrideByTarget: Map<EntityId, Color>,
    /** [ReplaceLandManaColor] statics (Pulse of Llanowar) with the controller to evaluate them as. */
    val landColorReplacements: List<LandColorReplacement>,
    /** Attached [AdditionalManaOnTap] statics (Fertile Ground), keyed by the enchanted permanent. */
    val auraBonusManaByTarget: Map<EntityId, List<AuraBonusMana>>,
    /** [AdditionalManaOnSourceTap] statics (Lavaleaper, Badgermole Cub) anywhere on the battlefield. */
    val sourceTapBonuses: List<SourceTapBonus>,
    /** [MultiplyManaOnSourceTap] statics (Virtue of Strength) anywhere on the battlefield. */
    val sourceTapMultipliers: List<SourceTapMultiplier>,
) {
    /**
     * A grant of a mana ability, with the granter's projected controller and — for an
     * enchanted/equipped-permanent grant — the permanent the granter is attached to. [staticGainedAt]
     * is when the granter gained the static from a resolved effect, null for one it has itself.
     */
    data class ManaAbilityGrantor(
        val granterId: EntityId,
        val grant: GrantActivatedAbility,
        val granterControllerId: EntityId,
        val attachedToId: EntityId? = null,
        val staticGainedAt: Long? = null,
    )

    /** A [HasAllActivatedAbilitiesOfCards] static and the permanent carrying it. */
    data class DonorGrantor(
        val granterId: EntityId,
        val grant: HasAllActivatedAbilitiesOfCards,
    )

    /** A [ReplaceLandManaColor] static, with the projected controller its filter reads as "you". */
    data class LandColorReplacement(
        val sourceId: EntityId,
        val static: ReplaceLandManaColor,
        val sourceControllerId: EntityId,
    )

    /**
     * An [AdditionalManaOnTap] on a permanent attached to a mana source. [chosenColor] is the
     * attachment's chosen color, read at index time so the solver need not re-fetch the container.
     */
    data class AuraBonusMana(
        val auraId: EntityId,
        val static: AdditionalManaOnTap,
        val chosenColor: Color?,
    )

    /** An [AdditionalManaOnSourceTap] static, with the projected controller its filter reads as "you". */
    data class SourceTapBonus(
        val sourceId: EntityId,
        val static: AdditionalManaOnSourceTap,
        val sourceControllerId: EntityId,
    )

    /** A [MultiplyManaOnSourceTap] static, with the projected controller its filter reads as "you". */
    data class SourceTapMultiplier(
        val sourceId: EntityId,
        val static: MultiplyManaOnSourceTap,
        val sourceControllerId: EntityId,
    )

    /** True when no bucket holds anything — the overwhelmingly common case. */
    val isEmpty: Boolean =
        manaAbilityGrantors.isEmpty() &&
            donorGrantors.isEmpty() &&
            landColorOverrideByTarget.isEmpty() &&
            landColorReplacements.isEmpty() &&
            auraBonusManaByTarget.isEmpty() &&
            sourceTapBonuses.isEmpty() &&
            sourceTapMultipliers.isEmpty()

    companion object {
        val EMPTY =
            ManaStaticsIndex(emptyList(), emptyList(), emptyMap(), emptyList(), emptyMap(), emptyList(), emptyList())

        /**
         * Walk the battlefield once and bucket every mana-relevant static on it.
         *
         * Entities with no card definition, and statics of no interest here, cost one `when`
         * branch each; nothing is retained for an ordinary land or creature.
         */
        fun build(state: GameState, cardRegistry: CardRegistry, conditions: ConditionEvaluator): ManaStaticsIndex {
            var grantors: MutableList<ManaAbilityGrantor>? = null
            var donorGrantors: MutableList<DonorGrantor>? = null
            var overrides: MutableMap<EntityId, Color>? = null
            var replacements: MutableList<LandColorReplacement>? = null
            var auraBonuses: MutableMap<EntityId, MutableList<AuraBonusMana>>? = null
            var sourceTapBonuses: MutableList<SourceTapBonus>? = null
            var sourceTapMultipliers: MutableList<SourceTapMultiplier>? = null

            val projected = state.projectedState

            for (permanentId in state.getBattlefield()) {
                val container = state.getEntity(permanentId) ?: continue
                val card = container.get<CardComponent>() ?: continue
                val cardDef = cardRegistry.getCard(card.cardDefinitionId) ?: continue
                val attachedTo = container.get<AttachedToComponent>()?.targetId
                val faceDown = container.has<FaceDownComponent>()

                // Bucket 1 — mana-ability grants (battlefield group, enchanted/equipped permanent,
                // self), unwrapping a conditional grant while its condition holds. Face-down
                // permanents have no abilities (CR 708.2), nor do ones that lost them; an unlocked
                // Room face's statics do count (CR 709.5).
                if (!faceDown && !projected.hasLostAllAbilities(permanentId)) {
                    val printed = RoomFaceStatics.printedStaticAbilities(container, cardDef)
                    // Copiable rules text can add an activated mana ability as a self grant.
                    val statics = if (card.copyStaticAbilities.isEmpty()) printed else printed + card.copyStaticAbilities
                    for (rawAbility in statics.withTextChangesOf(state, permanentId)) {
                        val ability = if (rawAbility is ConditionalStaticAbility) {
                            val inner = rawAbility.ability
                            if (inner !is GrantActivatedAbility && inner !is HasAllActivatedAbilitiesOfCards) continue
                            if (inner is GrantActivatedAbility && !inner.ability.isManaAbility) continue
                            val controller = projected.getController(permanentId)
                                ?: container.get<ControllerComponent>()?.playerId
                                ?: continue
                            val context = EffectContext(sourceId = permanentId, controllerId = controller)
                            if (!conditions.evaluate(state, rawAbility.condition, context, projected)) continue
                            inner
                        } else {
                            rawAbility
                        }
                        if (ability is HasAllActivatedAbilitiesOfCards) {
                            (donorGrantors ?: mutableListOf<DonorGrantor>().also { donorGrantors = it })
                                .add(DonorGrantor(permanentId, ability))
                            continue
                        }
                        if (ability !is GrantActivatedAbility) continue
                        if (ability.recipientZone != com.wingedsheep.sdk.core.Zone.BATTLEFIELD) continue
                        if (ability.filter.scope == Scope.AttachedTo && attachedTo == null) continue
                        if (!ability.ability.isManaAbility) continue
                        val granterController = projected.getController(permanentId) ?: continue
                        (grantors ?: mutableListOf<ManaAbilityGrantor>().also { grantors = it })
                            .add(ManaAbilityGrantor(permanentId, ability, granterController, attachedTo))
                    }
                }

                // Buckets 2–5 — read the printed statics the permanent has right now (none face down
                // or after losing all abilities), plus any *granted* to it at runtime that it still
                // has (`ProjectedState.liveStaticGrants`); the tap-bonus shapes among those are read
                // with every other holder's in the last loop below. That is the same
                // point-of-use read the combat checks do, and it is what lets a durational grant
                // reach the mana path at all: the layer projector does not carry granted statics,
                // so a `{U}: … until end of turn` mana rule (Deep Water) has nowhere else to live.
                val printedHere = state.functioningPrintedStatics(permanentId, cardRegistry)
                val grantedHere = projected.liveStaticGrantsOn(permanentId)
                    .filterNot { it is AdditionalManaOnSourceTap || it is MultiplyManaOnSourceTap }
                val staticsHere = if (grantedHere.isEmpty()) printedHere else printedHere + grantedHere
                for (static in staticsHere) {
                    when (static) {
                        is OverrideEnchantedLandManaColor -> {
                            if (attachedTo == null) continue
                            val color = static.color ?: container.chosenColor() ?: continue
                            (overrides ?: mutableMapOf<EntityId, Color>().also { overrides = it })[attachedTo] = color
                        }

                        is ReplaceLandManaColor -> {
                            val controller = projected.getController(permanentId) ?: continue
                            (replacements ?: mutableListOf<LandColorReplacement>().also { replacements = it })
                                .add(LandColorReplacement(permanentId, static, controller))
                        }

                        is AdditionalManaOnTap -> {
                            if (attachedTo == null) continue
                            val bonuses = auraBonuses
                                ?: mutableMapOf<EntityId, MutableList<AuraBonusMana>>().also { auraBonuses = it }
                            bonuses.getOrPut(attachedTo) { mutableListOf() }
                                .add(AuraBonusMana(permanentId, static, container.chosenColor()))
                        }

                        is AdditionalManaOnSourceTap -> {
                            val controller = projected.getController(permanentId) ?: continue
                            (sourceTapBonuses ?: mutableListOf<SourceTapBonus>().also { sourceTapBonuses = it })
                                .add(SourceTapBonus(permanentId, static, controller))
                        }

                        is MultiplyManaOnSourceTap -> {
                            val controller = projected.getController(permanentId) ?: continue
                            (
                                sourceTapMultipliers
                                    ?: mutableListOf<SourceTapMultiplier>().also { sourceTapMultipliers = it }
                                ).add(SourceTapMultiplier(permanentId, static, controller))
                        }

                        else -> {}
                    }
                }
            }

            // Granted statics, not just printed ones. A *spell* can create a mana bonus that no
            // permanent carries — High Tide's "until end of turn, whenever a player taps an Island
            // for mana, that player adds an additional {U}" — by granting the static to its own
            // controller for the turn. Only the battlefield-wide bonus shapes are read here; the
            // attachment-scoped ones (AdditionalManaOnTap) need a host to be attached to.
            //
            // A mana-ability grant a permanent gained (Roar of the Fifth People's "Creatures you
            // control have '{T}: Add {R}, {G}, or {W}'") joins bucket 1 on the conditions
            // `CastPermissionUtils.getGrantedStaticGrantActivatedAbilities` sets for a manual tap.
            for (granted in projected.liveStaticGrants) {
                when (val static = granted.ability) {
                    is ReplaceLandManaColor -> {
                        // A player can hold a turn-wide rule. Permanent holders were indexed above.
                        if (granted.entityId !in state.turnOrder) continue
                        (replacements ?: mutableListOf<LandColorReplacement>().also { replacements = it })
                            .add(LandColorReplacement(granted.entityId, static, granted.entityId))
                    }
                    is GrantActivatedAbility -> {
                        if (!static.ability.isManaAbility || static.recipientZone != com.wingedsheep.sdk.core.Zone.BATTLEFIELD) continue
                        val holder = state.getEntity(granted.entityId) ?: continue
                        if (granted.entityId !in state.getBattlefield()) continue
                        val controller = projected.getController(granted.entityId) ?: continue
                        (grantors ?: mutableListOf<ManaAbilityGrantor>().also { grantors = it }).add(
                            ManaAbilityGrantor(
                                granted.entityId, static, controller,
                                holder.get<AttachedToComponent>()?.targetId, granted.layerTimestamp,
                            )
                        )
                    }
                    is AdditionalManaOnSourceTap -> {
                        // The filter's "you" is the grant holder — a player entity for a
                        // spell-created grant, a permanent's controller otherwise.
                        val controller = projected.getController(granted.entityId) ?: granted.entityId
                        (sourceTapBonuses ?: mutableListOf<SourceTapBonus>().also { sourceTapBonuses = it })
                            .add(SourceTapBonus(granted.entityId, static, controller))
                    }
                    is MultiplyManaOnSourceTap -> {
                        val controller = projected.getController(granted.entityId) ?: granted.entityId
                        (
                            sourceTapMultipliers
                                ?: mutableListOf<SourceTapMultiplier>().also { sourceTapMultipliers = it }
                            ).add(SourceTapMultiplier(granted.entityId, static, controller))
                    }
                    else -> {}
                }
            }

            // Emblem grants — Liliana of the Dark Realms' "Swamps you control have '{T}: Add
            // {B}{B}{B}{B}.'" An emblem is a synthetic, non-zoned entity the battlefield walk above
            // never visits, but its grant reads exactly like a battlefield-scope static of a
            // permanent its owner controls, so it joins the same bucket the mana-ability
            // enumerator's `getEmblemGrantedActivatedAbilities` mirrors.
            if (state.anyEntityHas<ConspiracyComponent>()) {
                for (player in state.turnOrder) for (id in state.activeConspiracies(player)) {
                    val grant = state.getEntity(id)?.get<ConspiracyComponent>()?.activatedGrant ?: continue
                    if (!grant.ability.isManaAbility) continue
                    (grantors ?: mutableListOf<ManaAbilityGrantor>().also { grantors = it })
                        .add(ManaAbilityGrantor(id, grant, player))
                }
            }
            for (emblemId in state.emblems) {
                val container = state.getEntity(emblemId) ?: continue
                val grant = container.get<EmblemActivatedAbilityComponent>() ?: continue
                val controller = container.get<ControllerComponent>()?.playerId ?: continue
                for (ability in grant.abilities) {
                    if (!ability.isManaAbility || ability.activateFromZone != com.wingedsheep.sdk.core.Zone.BATTLEFIELD) continue
                    (grantors ?: mutableListOf<ManaAbilityGrantor>().also { grantors = it })
                        .add(ManaAbilityGrantor(emblemId, GrantActivatedAbility(ability, grant.filter), controller))
                }
            }

            if (grantors == null && donorGrantors == null && overrides == null && replacements == null &&
                auraBonuses == null && sourceTapBonuses == null && sourceTapMultipliers == null
            ) {
                return EMPTY
            }

            return ManaStaticsIndex(
                manaAbilityGrantors = grantors ?: emptyList(),
                donorGrantors = donorGrantors ?: emptyList(),
                landColorOverrideByTarget = overrides ?: emptyMap(),
                landColorReplacements = replacements ?: emptyList(),
                auraBonusManaByTarget = auraBonuses ?: emptyMap(),
                sourceTapBonuses = sourceTapBonuses ?: emptyList(),
                sourceTapMultipliers = sourceTapMultipliers ?: emptyList(),
            )
        }
    }
}
