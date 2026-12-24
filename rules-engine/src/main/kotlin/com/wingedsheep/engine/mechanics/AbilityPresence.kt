package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.legalactions.utils.CastPermissionUtils
import com.wingedsheep.engine.mechanics.durations.GrantDurationGate
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.layers.ProjectedValues
import com.wingedsheep.engine.mechanics.mana.IntrinsicManaAbilities
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.EmblemActivatedAbilityComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveCastKeyword
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveDredge
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveEscape
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.ReplacementEffect

/**
 * Whether an object has any ability at all — backs `CardPredicate.HasNoAbilities` (Muraganda
 * Petroglyphs, Rise from the Wreck).
 *
 * Counted: the object's own abilities (its rules text, or what a token was created with), unless it
 * is face down or has lost them; the mana ability a basic land type gives a land (CR 305.6); and
 * every ability an effect says it "has" or "gains". Not counted: a quality an effect merely states
 * ("can't be blocked this turn", "doesn't untap"), which is no ability of the object (CR 113.12).
 *
 * A permanent's answer is registry-free, so it is the same inside the layer projection as after it:
 * statics that grant an ability the layers don't carry leave [ProjectedValues.hasUnprojectedAbility]
 * behind. A card elsewhere also has what a permanent's static gives it ([hasStaticGrantOffBattlefield]).
 */
internal object AbilityPresence {

    private val FLAG_NAMES: Set<String> = AbilityFlag.entries.mapTo(HashSet()) { it.name }
    private val REMINDER_TEXT = Regex("""\([^)]*\)""")
    private val QUOTED_TEXT = Regex("\"[^\"]*\"")
    private val MANA_ABILITY_LINE = Regex("""(?m)^[^:\n]*:[^\n]*\bAdd\b""")

    /** Whether rules text [oracleText] prints an ability; reminder text alone isn't one (CR 207.2). */
    fun printsAbility(oracleText: String): Boolean = oracleText.replace(REMINDER_TEXT, "").isNotBlank()

    /** Whether [card] has an activated ability to hand on: a printed "[cost]: [effect]" (CR 602.1) or an intrinsic one. */
    fun hasActivatedAbilityToDonate(card: CardComponent): Boolean =
        card.hasActivatedAbility || IntrinsicManaAbilities.forCard(card).isNotEmpty() ||
            ':' in card.oracleText.replace(REMINDER_TEXT, "").replace(QUOTED_TEXT, "")

    /** [hasActivatedAbilityToDonate], counting mana abilities only. */
    fun hasManaAbilityToDonate(card: CardComponent): Boolean =
        IntrinsicManaAbilities.forCard(card).isNotEmpty() || printsManaAbility(card)

    private fun printsManaAbility(card: CardComponent): Boolean =
        MANA_ABILITY_LINE.containsMatchIn(card.oracleText.replace(REMINDER_TEXT, ""))

    /**
     * Whether a permanent has a mana ability while [projected] is still being built (no registry, so
     * its own are read from its rules text). [hasGrantedByStatic] is the layers' own record of a
     * static that gives it one (Cryptolith Rite), which a snapshot in progress doesn't expose.
     */
    fun hasManaAbilityMidProjection(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        card: CardComponent,
        hasGrantedByStatic: Boolean,
    ): Boolean {
        if (hasGrantedByStatic) return true
        if (IntrinsicManaAbilities.retainsIntrinsic(projected, entityId) &&
            IntrinsicManaAbilities.forEntity(state, projected, entityId).isNotEmpty()
        ) return true
        if (!projected.hasLostManaAbilities(entityId) &&
            (printsManaAbility(card) || card.copyActivatedAbilities.any { it.isManaAbility })
        ) return true
        return state.grantedActivatedAbilities.any {
            it.entityId == entityId && it.ability.isManaAbility && GrantDurationGate.activatedGrantLive(state, it, projected)
        }
    }

    fun hasAny(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        card: CardComponent,
        predicates: PredicateEvaluator,
        registry: CardRegistry?,
    ): Boolean {
        val values = projected.getProjectedValues(entityId)
        val ownAbilities = if (values == null) {
            // Off the battlefield there is no projection; a face-down card has no characteristics.
            // A graveyard card may have lost its abilities too (Yixlid Jailer).
            state.getEntity(entityId)?.has<FaceDownComponent>() != true &&
                !projected.hasLostAbilitiesInGraveyard(entityId) &&
                (hasOwn(card) || IntrinsicManaAbilities.forCard(card).isNotEmpty())
        } else {
            hasOwnOnBattlefield(state, projected, entityId, values, card) || values.keywords.any { it !in FLAG_NAMES } ||
                values.staticAbilities.isNotEmpty() || values.replacementEffects.isNotEmpty() ||
                values.hasExileOnDeathAbility || values.hasUnprojectedAbility
        }
        return ownAbilities || hasResolvedGrant(state, projected, entityId) ||
            if (values != null) hasEmblemGrant(state, projected, entityId, predicates)
            else registry != null && hasStaticGrantOffBattlefield(state, projected, entityId, card, predicates, registry)
    }

    /**
     * An ability a permanent's static gives a card outside the battlefield — "each creature card in
     * your graveyard has scavenge" (Varolz), unearth (Sedris), escape, mayhem, sneak, dredge. The
     * layers don't reach those cards, so the granting statics are read directly; without a
     * [registry] there are none to read.
     */
    private fun hasStaticGrantOffBattlefield(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        card: CardComponent,
        predicates: PredicateEvaluator,
        registry: CardRegistry,
    ): Boolean {
        val zone = state.logicalZone(entityId)?.zoneType ?: return false
        if (zone != Zone.GRAVEYARD && zone != Zone.HAND && zone != Zone.EXILE) return false
        val nested = predicates.duringManaAbilityQuery(entityId)
        val permissions = CastPermissionUtils(registry, nested, nested.conditions)
        if (permissions.getStaticGrantedAbilitiesWithGranter(entityId, state, projected).isNotEmpty()) return true
        val ownerId = card.ownerId
        if (zone != Zone.GRAVEYARD || ownerId == null) return false
        return GraveyardCastGrants.reaching<GraveyardCardsHaveCastKeyword>(
            state, entityId, ownerId, registry, predicates, { it.filter }, { it.duringYourTurnOnly }).any() ||
            GraveyardCastGrants.reaching<GraveyardCardsHaveEscape>(
                state, entityId, ownerId, registry, predicates, { it.filter }, { it.duringYourTurnOnly }).any() ||
            GraveyardCastGrants.reaching<GraveyardCardsHaveDredge>(
                state, entityId, ownerId, registry, predicates, { it.filter }, { false }).any() ||
            (card.typeLine.isCreature && SneakWindow.graveyardSneakGrantCost(state, ownerId, registry, entityId) != null)
    }

    private fun hasOwn(card: CardComponent): Boolean = card.baseKeywords.isNotEmpty() || hasOwnBesidesKeywords(card)

    /**
     * Own abilities other than plain keywords. On the battlefield those are read from the projected
     * keywords instead, so a creature whose only ability was flying has none once it loses flying.
     */
    private fun hasOwnBesidesKeywords(card: CardComponent): Boolean =
        printsMoreThanKeywords(card) || card.baseFlags.isNotEmpty() || card.copyNumericKeywords.isNotEmpty() || card.copyStaticAbilities.isNotEmpty() ||
            card.copyTriggeredAbilities.isNotEmpty() || card.copyActivatedAbilities.isNotEmpty() ||
            card.copyWardCosts.isNotEmpty()

    private fun printsMoreThanKeywords(card: CardComponent): Boolean =
        card.oracleText.replace(REMINDER_TEXT, "").split(',', ';', '\n').any { part ->
            part.isNotBlank() && card.baseKeywords.none { it.displayName.equals(part.trim(), ignoreCase = true) }
        }

    private fun hasOwnOnBattlefield(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        values: ProjectedValues,
        card: CardComponent,
    ): Boolean {
        // The intrinsic mana ability outlives an ability removal only when an effect set the land
        // type (Blood Moon) or the removal spared mana abilities (Blood Sun).
        if (IntrinsicManaAbilities.retainsIntrinsic(projected, entityId) &&
            IntrinsicManaAbilities.forEntity(state, projected, entityId).isNotEmpty()
        ) return true
        if (values.isFaceDown) return false
        if (!values.lostAllAbilities) return hasOwnBesidesKeywords(card)
        return values.keepsManaAbilities && printsManaAbility(card)
    }

    /** An ability a resolved effect gave the object, read from the grant stores the layers don't carry. */
    private fun hasResolvedGrant(state: GameState, projected: ProjectedState, entityId: EntityId): Boolean =
        state.grantedTriggeredAbilities.any {
            it.entityId == entityId &&
                GrantDurationGate.triggeredGrantLive(state, it, projected.abilitiesStrippedAt(entityId)) &&
                !projected.graveyardGrantLost(entityId, it.timestamp)
        } ||
            state.grantedStateTriggeredAbilities.any {
                it.entityId == entityId && !projected.abilityGrantLost(entityId, it.timestamp)
            } ||
            state.grantedActivatedAbilities.any {
                it.entityId == entityId && GrantDurationGate.activatedGrantLive(state, it, projected) &&
                    !projected.graveyardGrantLost(entityId, it.timestamp)
            } ||
            state.grantedKeywordAbilities.any {
                it.entityId == entityId && !projected.abilityGrantLost(entityId, it.timestamp) &&
                    !projected.graveyardGrantLost(entityId, it.timestamp)
            } ||
            projected.liveStaticGrants.any { it.entityId == entityId && it.isAbility } ||
            state.grantedReplacementEffects.any { it.entityId == entityId && it.replacement.isOwnAbilityOfHolder() }

    /** A granted replacement about its holder alone is an ability it gained; any other is a floating rule. */
    private fun ReplacementEffect.isOwnAbilityOfHolder(): Boolean = when (this) {
        is RedirectZoneChange -> selfOnly
        is EntersWithCounters -> selfOnly
        else -> false
    }

    /** "Creatures you control have '{T}: …'" on an emblem. */
    private fun hasEmblemGrant(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        predicates: PredicateEvaluator,
    ): Boolean = state.emblems.any { emblemId ->
        val emblem = state.getEntity(emblemId) ?: return@any false
        val grant = emblem.get<EmblemActivatedAbilityComponent>() ?: return@any false
        val controllerId = emblem.get<ControllerComponent>()?.playerId ?: return@any false
        predicates.matches(
            state, projected, entityId, grant.filter.baseFilter,
            PredicateContext(controllerId = controllerId, sourceId = emblemId),
        ) && grant.abilities.any { !projected.abilityGrantFromLost(entityId, emblemId, it.isManaAbility) }
    }
}
