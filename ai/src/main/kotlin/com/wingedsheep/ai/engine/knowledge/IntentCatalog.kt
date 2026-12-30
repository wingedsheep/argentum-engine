package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.ai.engine.castingCosts
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.legalactions.utils.CastPermissionUtils
import com.wingedsheep.engine.mechanics.combat.CombatTaxes
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.ai.engine.castingCost
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.ai.engine.CombatMath
import com.wingedsheep.engine.state.components.identity.RoomComponent
import com.wingedsheep.engine.state.components.identity.roomDoors
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.RoomFaceId
import com.wingedsheep.engine.state.components.stack.AbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.targets.TargetRequirement

/**
 * Card-name → [CardIntent] lookup, and the switch that turns Phase 6 on.
 *
 * The AI only ever holds a card *name* (`CardComponent.name`) — resolving that to the
 * [CardDefinition] the analyzer needs takes a [CardRegistry], which only `AIPlayer.create` has. So
 * the catalog is built there, threaded into the consumers, and carried by an
 * [com.wingedsheep.ai.engine.AiProfile] flag.
 *
 * [NONE] is the off position and the default everywhere. It answers `null` to every question, and
 * every consumer falls back to exactly what it did before Phase 6 — which is what keeps
 * `AiProfile.LEGACY_V0`, the permanent reference opponent every published arena number is quoted
 * against, byte-for-byte frozen.
 *
 * Analysis itself is memoized process-wide in [CardIntentAnalyzer], so a catalog is a thin handle:
 * building one per seat per game costs nothing.
 */
class IntentCatalog private constructor(private val registry: CardRegistry?) {

    /** Whether this catalog can answer anything at all. False for [NONE]. */
    val isEnabled: Boolean get() = registry != null

    /**
     * A predicate evaluator over this catalog's registry, for the readers that must match a filter
     * against real cards ([DeadSearch]). Null for [NONE], like every other answer here.
     */
    val predicates: PredicateEvaluator? by lazy { registry?.let(::PredicateEvaluator) }

    /**
     * The simulator behind [com.wingedsheep.ai.engine.evaluation.CreatureValuation.growthPotential]:
     * what a permanent's recurring +1/+1-counter triggers will still add. Null for [NONE].
     */
    val growth: com.wingedsheep.ai.engine.evaluation.GrowthPotential? by lazy {
        registry?.let { com.wingedsheep.ai.engine.evaluation.GrowthPotential.of(it) }
    }

    private val manaSolver: ManaSolver? by lazy {
        val registry = registry ?: return@lazy null
        predicates?.let { ManaSolver(registry, it) }
    }

    /**
     * The mana [playerId] could produce right now — floating mana plus untapped sources, as the
     * engine's own solver counts it. Null for [NONE]. Read by [AmbushWindow]'s mana-contention
     * release.
     */
    fun availableMana(state: GameState, playerId: EntityId): Int? =
        manaSolver?.getAvailableManaCount(state, playerId)

    /**
     * The definition of the card called [name], for a reader that needs the script itself rather
     * than its [CardIntent] ([TargetlessEntry]). Null when the catalog is off or the name is not a
     * real card — "no information", as everywhere here.
     */
    fun definition(name: String): CardDefinition? = registry?.getCard(name)

    /**
     * [card] in a hand or library, priced as it will be cast: a split card carries both halves'
     * costs combined there, so it takes its cheaper half's ([castingCost]). Unchanged otherwise.
     */
    fun asCast(card: CardComponent): CardComponent {
        val definition = registry?.getCard(card.cardDefinitionId)?.takeIf { it.isSplit } ?: return card
        return card.copy(manaCost = definition.castingCost)
    }

    /**
     * Every way [card] can be cast from hand, each priced at its own cost ([castingCosts]): one per
     * half of a split card, just [card] otherwise. For a reader asking whether *some* half fits the
     * mana or colours at hand, which the cheapest half alone can't answer (Fire // Ice off Islands).
     */
    fun handCasts(card: CardComponent): List<CardComponent> {
        val definition = registry?.getCard(card.cardDefinitionId)?.takeIf { it.isSplit } ?: return listOf(card)
        return definition.castingCosts.map { card.copy(manaCost = it) }
    }

    /**
     * [card] priced at what [cast] pays for it: the half it casts, or both when fused (CR 702.102c).
     * Unchanged for a card that isn't split.
     */
    fun asCast(card: CardComponent, cast: CastSpell): CardComponent {
        val definition = registry?.getCard(card.cardDefinitionId)?.takeIf { it.isSplit } ?: return card
        val cost = if (cast.castFused) definition.manaCost
        else cast.faceIndex?.let { definition.cardFaces.getOrNull(it) }?.manaCost ?: definition.castingCost
        return card.copy(manaCost = cost)
    }

    /**
     * The intent of the card called [name], or null when the catalog is off or the name is not a
     * real card (a token, or a card from a set this registry never loaded).
     *
     * Callers must treat null as "no information" and keep their pre-Phase-6 behaviour, not as
     * "this card does nothing".
     */
    fun forName(name: String): CardIntent? {
        val definition = registry?.getCard(name) ?: return null
        return CardIntentAnalyzer.analyze(definition)
    }

    /**
     * The intent of casting the card called [cardName] the way [cast] does: for a modal spell with
     * its modes chosen, what *those* modes do ([CardIntentAnalyzer.analyzeModes]); for a face cast
     * alone (a split half, an Adventure, a Room door), that face alone ([CardIntentAnalyzer.analyzeCastFace]); otherwise the
     * card's own reading, exactly [forName]. The reading every "is this the window?" question about
     * a materialized cast should ask — a charm's union of modes answers "what is it worth in hand",
     * not "what does this cast do".
     */
    fun forCast(cardName: String, cast: CastSpell): CardIntent? {
        val definition = registry?.getCard(cardName) ?: return null
        if (cast.faceIndex == null && !cast.castFused) {
            CardIntentAnalyzer.analyzeModes(definition, cast.chosenModes)?.let { return it }
        }
        // A face cast alone (a split half, CR 709.3; an Adventure; a Room door) is the spell on the stack.
        if (!cast.castFused) {
            cast.faceIndex?.let { definition.cardFaces.getOrNull(it) }?.let { return CardIntentAnalyzer.analyzeCastFace(definition, it) }
        }
        return CardIntentAnalyzer.analyze(definition)
    }

    /**
     * The intent of the face called [faceName] on the card called [cardName], or null when the
     * catalog is off, the name is not a real card, or that card has no such face.
     *
     * What one *face* does is the question a Room asks (CR 709.5): a locked door's text does not
     * exist, so a Room permanent is worth what its unlocked faces do — see [forPermanent].
     */
    fun forFace(cardName: String, faceName: String): CardIntent? {
        val definition = registry?.getCard(cardName) ?: return null
        val face = definition.cardFaces.find { it.name == faceName } ?: return null
        return CardIntentAnalyzer.analyzeFace(definition, face)
    }

    /**
     * Every intent currently *in force* on the battlefield permanent [container], whose card is
     * called [cardName]. Empty when the catalog is off or the name is not a real card — which
     * callers must read as "no information", never as "this permanent does nothing".
     *
     * This is the only reading a permanent should ever be valued by, and it is deliberately the
     * one place that knows a Room from anything else:
     *
     *  - A Room (CR 709.5) contributes one entry per **unlocked** door, because a locked half's
     *    rules text does not exist. Unlocking is what raises the total — and a Room put onto the
     *    battlefield with both doors locked (CR 709.5d) contributes nothing, correctly.
     *  - Anything else contributes its own top-level reading, with the spell faces of an
     *    Adventure / Omen / modal DFC left out: those resolve away to exile, library or graveyard
     *    and are never the permanent standing here.
     *
     * Face membership is tested the same way
     * [com.wingedsheep.engine.state.components.identity.RoomFaceStatics] tests it — by [RoomFaceId]
     * against the card definition's faces — so the two cannot drift on which door is open.
     */
    fun forPermanent(
        container: ComponentContainer,
        cardName: String,
        /** Leave out its "when this enters" triggers — see [CardIntentAnalyzer.analyzeInPlay]. */
        entrySpent: Boolean = false,
    ): List<CardIntent> {
        val definition = registry?.getCard(cardName) ?: return emptyList()
        // Door designations outlive a copy effect that made this a Room ([roomDoors]), so ask the card.
        val room = container.get<RoomComponent>()?.takeIf { definition.isRoom }
            ?: return listOf(
                if (entrySpent && definition.sagaChapters.isNotEmpty()) {
                    CardIntentAnalyzer.analyzeSagaInPlay(
                        definition,
                        container.get<CountersComponent>()?.getCount(CounterType.LORE) ?: 0,
                    )
                } else if (entrySpent) CardIntentAnalyzer.analyzeInPlay(definition)
                else CardIntentAnalyzer.analyzeSelf(definition),
            )
        return definition.cardFaces
            .filter { RoomFaceId(it.name) in room.unlocked }
            .map { CardIntentAnalyzer.analyzeFace(definition, it) }
    }

    /**
     * Whether [cardName]'s printed script says "this creature can block any number of creatures"
     * (Palace Guard). The engine reads that static off the definition at declare-blockers time
     * rather than projecting it, so a board reader can't find it on the projected statics.
     * Callers skip face-down permanents and ones that lost all abilities.
     */
    fun blocksAnyNumber(cardName: String): Boolean =
        registry?.getCard(cardName)?.staticAbilities?.any {
            it is com.wingedsheep.sdk.scripting.CanBlockAnyNumber &&
                it.filter.scope == com.wingedsheep.sdk.scripting.filters.unified.Scope.Self
        } == true

    /** The intent of a definition already in hand. Always answers, even on [NONE]. */
    fun forCard(card: CardDefinition): CardIntent = CardIntentAnalyzer.analyze(card)

    /**
     * What the stack object [container] is doing, or null when nothing here can be read.
     *
     * A spell is its card. An **ability** is its effect, which the stack object carries itself — it
     * has no [com.wingedsheep.engine.state.components.identity.CardComponent] at all — so it has to
     * be read from there rather than from the permanent that produced it, which is a different and
     * much broader question.
     *
     * Both readers of the stack want exactly this: [HoldPolicy]'s response window, to decide whether
     * a trick has something it can answer, and [ExpiringGrantWindow]'s, to decide whether the thing
     * on the stack is a reason not to defer. Null is "no information", and both treat it as a reason
     * to decline rather than as "this object is harmless" — see each of their "silence is not a
     * veto" notes.
     */
    fun forStackObject(container: ComponentContainer): CardIntent? {
        val ability = container.get<TriggeredAbilityOnStackComponent>()?.effect
            ?: container.get<ActivatedAbilityOnStackComponent>()?.effect
            ?: container.get<AbilityOnStackComponent>()?.effect
        if (ability != null) return forEffect(ability)
        return container.get<CardComponent>()?.name?.let(::forName)
    }

    /**
     * The ability with [abilityId] printed on the card called [cardName], or null when the catalog
     * is off, the name is not a real card, or no face of it carries that ability.
     *
     * The one reader that wants the ability *itself* rather than a [CardIntent] of it, because
     * [ExpiringGrantWindow] asks two questions no tag carries: how long the effect lasts, and
     * whether the ability can be activated again later this turn.
     *
     * **Printed abilities only.** An ability *granted* to this permanent by something else — an
     * Equipment, an Aura, a `GrantActivatedAbility` — is not on the card definition and answers
     * null, as does a Class whose level gates which abilities exist. Both are the same "no
     * information" every other lookup here returns, and every consumer must keep its pre-flag
     * behaviour on it rather than reading it as "this ability does nothing".
     */
    fun activatedAbility(cardName: String, abilityId: AbilityId): ActivatedAbility? {
        val definition = registry?.getCard(cardName) ?: return null
        definition.script.activatedAbilities.find { it.id == abilityId }?.let { return it }
        return definition.cardFaces.firstNotNullOfOrNull { face ->
            face.script.activatedAbilities.find { it.id == abilityId }
        }
    }

    /**
     * The activated ability [abilityId] of [permanentId] as it stands in [state]: printed on it, or
     * handed to it by a static ability, its own included (Possessed Nomad's threshold ability).
     */
    fun activatedAbility(state: GameState, permanentId: EntityId, abilityId: AbilityId): ActivatedAbility? {
        val name = state.getEntity(permanentId)?.get<CardComponent>()?.name ?: return null
        return activatedAbility(name, abilityId)
            ?: grants?.getStaticGrantedActivatedAbilities(permanentId, state)?.find { it.id == abilityId }
    }

    /** Whether [attacker] can be declared attacking each of [defenders] without paying anything. */
    fun attacksUntaxed(state: GameState, attacker: EntityId, defenders: Collection<EntityId>): Boolean {
        val registry = registry ?: return false
        val predicates = predicates ?: return false
        return defenders.all {
            CombatTaxes.attackCosts(state, registry, mapOf(attacker to it), state.projectedState, predicates).isEmpty()
        }
    }

    /**
     * Whether the planeswalker called [cardName] can only *spend* loyalty: it prints at least one
     * loyalty ability and every one of them costs −N or −X. The empower-Jace token
     * ("−1: Surveil 1. −3: Draw a card.") is the shape. Such a walker's loyalty is nothing but a
     * budget of activations, so a counter it does not spend this turn is not saved for anything a
     * later turn could not also spend it on.
     *
     * Printed abilities only, like [activatedAbility]: a "+1" granted by another permanent is not
     * seen, and false (no information) is the answer for anything the catalog cannot read. The
     * `(state, permanentId)` overload reads the granted ones too.
     */
    fun loyaltyIsOnlyFuel(cardName: String): Boolean {
        val definition = registry?.getCard(cardName) ?: return false
        return onlySpendsLoyalty(definition.script.activatedAbilities.filter { it.isPlaneswalkerAbility })
    }

    /**
     * [loyaltyIsOnlyFuel] for the permanent [permanentId] as it stands in [state]: over every
     * loyalty ability it has there ([loyaltyAbilities]), granted ones included. A Jace token under
     * Way of the Pyromancer ("Planeswalkers you control have '[+1]: Add {R}.'") refuels; under Way
     * of the Healer (a granted −2) it still only spends.
     */
    fun loyaltyIsOnlyFuel(state: GameState, permanentId: EntityId): Boolean =
        onlySpendsLoyalty(loyaltyAbilities(state, permanentId))

    /**
     * Every loyalty ability [permanentId] has in [state]: the ones printed on it, plus the ones
     * another permanent's `GrantActivatedAbility` or an emblem hands it — read through the engine's
     * own grant lookup, so the filter ("planeswalkers you control") is matched exactly as the
     * activation itself would be. Empty when the catalog is off or nothing can be read.
     */
    fun loyaltyAbilities(state: GameState, permanentId: EntityId): List<ActivatedAbility> {
        val grants = grants ?: return emptyList()
        val name = state.getEntity(permanentId)?.get<CardComponent>()?.name ?: return emptyList()
        val printed = registry?.getCard(name)?.script?.activatedAbilities.orEmpty()
        val granted = grants.getStaticGrantedActivatedAbilities(permanentId, state) +
            grants.getEmblemGrantedActivatedAbilities(permanentId, state)
        return (printed + granted).filter { it.isPlaneswalkerAbility }
    }

    /**
     * The triggers of the card called [name] that make an opponent pay to attack
     * ([CardIntentAnalyzer.taxesAttacksOnUs]) every turn, with no "if" of their own. Read per
     * battlefield permanent by the evaluator, so memoized. Empty for [NONE].
     */
    fun attackTaxes(name: String): List<GatedEffect> = attackTaxesByName.getOrPut(name) {
        definition(name)?.script?.triggeredAbilities.orEmpty()
            .filter { it.interveningIf == null && CardIntentAnalyzer.taxesAttacksOnUs(it) }
            .flatMap { EffectWalker.leaves(it.effect) }
            .filterIsInstance<GatedEffect>()
            .filter { CardIntentAnalyzer.taxesAttacksOnUs(it) }
    }

    private val attackTaxesByName = java.util.concurrent.ConcurrentHashMap<String, List<GatedEffect>>()

    /** Whether the card called [name] prints a mana ability (a mana rock, a mana creature). */
    fun makesMana(name: String): Boolean = definition(name)?.script?.activatedAbilities.orEmpty().any { it.isManaAbility }

    private val grants: CastPermissionUtils? by lazy {
        val registry = registry ?: return@lazy null
        predicates?.let { CastPermissionUtils(registry, it, it.conditions) }
    }

    private fun onlySpendsLoyalty(loyalty: List<ActivatedAbility>): Boolean =
        loyalty.isNotEmpty() && loyalty.all { ability ->
            when (val cost = ability.cost) {
                is AbilityCost.Loyalty -> cost.change < 0
                AbilityCost.LoyaltyX -> true
                else -> false
            }
        }

    /**
     * [TargetPolarity] of each target slot of the card called [cardName] cast as a spell, in
     * requirement order. Empty when the catalog is off, the name is not a real card, or the card's
     * targeting cannot be read — callers treat every missing slot as [TargetPolarity.UNKNOWN].
     *
     * [transformed] reads the card's **back face** — the face a disturb, modal-back-face or
     * cast-transformed cast puts on the stack, whose targets are its own (Catlike Curiosity's
     * "enchant creature", not Mischievous Catgeist's none).
     */
    fun spellTargetPolarities(cardName: String, transformed: Boolean = false, faceIndex: Int? = null, castFused: Boolean = false): List<TargetPolarity> {
        val printed = registry?.getCard(cardName) ?: return emptyList()
        if (castFused) return printed.cardFaces.flatMap { face ->
            TargetPolarityAnalyzer.forSpell(printed.copy(name = face.name, script = face.script, cardFaces = emptyList()), ::tokenDefinition)
        }
        val definition = if (transformed) printed.backFace ?: return emptyList()
            else faceIndex?.let { printed.cardFaces.getOrNull(it)?.let { face -> printed.copy(name = face.name, script = face.script, cardFaces = emptyList()) } } ?: printed
        return TargetPolarityAnalyzer.forSpell(definition, ::tokenDefinition)
    }

    /**
     * [TargetPolarity] of each target slot of the modes [modeIndices] of the modal spell called
     * [cardName] — a choose-one spell is offered once per mode, so its slots are the chosen
     * mode's, not the card's (which has none). Empty under the same conditions as
     * [spellTargetPolarities], or when the card is not a plain modal spell.
     */
    fun spellModeTargetPolarities(
        cardName: String,
        modeIndices: List<Int>,
        transformed: Boolean = false,
    ): List<TargetPolarity> {
        val printed = registry?.getCard(cardName) ?: return emptyList()
        val definition = if (transformed) printed.backFace ?: return emptyList() else printed
        return TargetPolarityAnalyzer.forSpellModes(definition, modeIndices, ::tokenDefinition)
    }

    /**
     * [TargetPolarity] of each of [requirements], read off [effect] — a triggered ability being put
     * on the stack, whose effect and requirements travel on its continuation rather than on a card
     * the catalog can look up. Empty when the catalog is off.
     *
     * [sourceName] names the permanent the ability comes from, when known: Embercleave's "attach it
     * to target creature you control" is read off what that Equipment does to the creature it equips.
     */
    fun effectTargetPolarities(
        effect: Effect,
        requirements: List<TargetRequirement>,
        sourceName: String? = null,
    ): List<TargetPolarity> =
        if (!isEnabled) emptyList()
        else TargetPolarityAnalyzer.forRequirements(
            effect, requirements, ::tokenDefinition, source = sourceName?.let(::tokenDefinition),
        )

    /**
     * [TargetPolarity] of each target slot of the printed activated ability [abilityId] on the card
     * called [cardName]. Empty under the same conditions as [activatedAbility] answers null.
     */
    fun abilityTargetPolarities(cardName: String, abilityId: AbilityId): List<TargetPolarity> {
        val definition = registry?.getCard(cardName) ?: return emptyList()
        val ability = activatedAbility(cardName, abilityId) ?: return emptyList()
        return TargetPolarityAnalyzer.forAbility(definition, ability, ::tokenDefinition)
    }

    /**
     * The target slots of the card called [cardName] cast as a spell whose graveyard card ends up
     * under our control whoever owns it — see [TargetPolarityAnalyzer.takenSlots]. Empty when the
     * catalog is off or the name is not a real card.
     */
    fun spellTakenSlots(cardName: String): Set<Int> =
        registry?.getCard(cardName)?.let(TargetPolarityAnalyzer::takenSlotsForSpell).orEmpty()

    /** [spellTakenSlots] for the printed activated ability [abilityId] on the card called [cardName]. */
    fun abilityTakenSlots(cardName: String, abilityId: AbilityId): Set<Int> =
        activatedAbility(cardName, abilityId)
            ?.let { TargetPolarityAnalyzer.takenSlots(it.effect, it.targetRequirements) }.orEmpty()

    /** [spellTakenSlots] for [effect] over [requirements] — a triggered ability being put on the stack. */
    fun effectTakenSlots(effect: Effect, requirements: List<TargetRequirement>): Set<Int> =
        if (!isEnabled) emptySet() else TargetPolarityAnalyzer.takenSlots(effect, requirements)

    /**
     * The target slots of the card called [cardName] cast as a spell that matter only for a creature
     * able to block — see [TargetPolarityAnalyzer.blockerSlots]. Empty for a card with faces.
     */
    fun spellBlockerSlots(cardName: String): Set<Int> =
        registry?.getCard(cardName)?.takeIf { it.cardFaces.isEmpty() }
            ?.let { TargetPolarityAnalyzer.blockerSlots(it.script.spellEffect, it.script.targetRequirements) }.orEmpty()

    /** [spellBlockerSlots] for the printed activated ability [abilityId] on the card called [cardName]. */
    fun abilityBlockerSlots(cardName: String, abilityId: AbilityId): Set<Int> =
        activatedAbility(cardName, abilityId)
            ?.let { TargetPolarityAnalyzer.blockerSlots(it.effect, it.targetRequirements) }.orEmpty()

    /** [spellBlockerSlots] for [effect] over [requirements] — a triggered ability being put on the stack. */
    fun effectBlockerSlots(effect: Effect, requirements: List<TargetRequirement>): Set<Int> =
        if (!isEnabled) emptySet() else TargetPolarityAnalyzer.blockerSlots(effect, requirements)

    /**
     * Whether one of [attackers] could be blocked by [blocker], as far as evasion, protection and
     * block restrictions go.
     */
    fun canBlockAny(state: GameState, blocker: EntityId, attackers: List<EntityId>): Boolean =
        attackers.any { CombatMath.canBeBlockedBy(state, state.projectedState, it, blocker, registry) }

    /**
     * The per-candidate side of the Aura called [cardName] when what it does turns on the
     * creature or card type of what it enchants (Sea Legs, Armament of Nyx) — see [HostSplit]. Null
     * for every other card.
     */
    fun spellHostSplit(cardName: String): HostSplit? =
        registry?.getCard(cardName)?.let { TargetPolarityAnalyzer.hostSplit(it, ::tokenDefinition) }

    /** Which hosts the Aura called [cardName] raises a body on — see [HostAnimation]. Null for every other card. */
    fun spellHostAnimation(cardName: String): HostAnimation? =
        registry?.getCard(cardName)?.let(TargetPolarityAnalyzer::hostAnimation)

    /**
     * What the printed activated ability [abilityId] on the card called [cardName] does to the
     * permanent that card is attached to — Strands of Undeath's "{B}: Regenerate enchanted
     * creature" is [TargetPolarity.BENEFICIAL] to whoever controls the creature it enchants.
     * [TargetPolarity.UNKNOWN] when the catalog is off, the ability cannot be found, or it does
     * nothing readable to the host.
     */
    fun abilityHostPolarity(cardName: String, abilityId: AbilityId): TargetPolarity {
        val ability = activatedAbility(cardName, abilityId) ?: return TargetPolarity.UNKNOWN
        return TargetPolarityAnalyzer.forAttachedHost(ability.effect, ::tokenDefinition)
    }

    private val auraHostPolarities = java.util.concurrent.ConcurrentHashMap<String, TargetPolarity>()

    /**
     * What the Aura called [cardName] does to the permanent it enchants, for whoever controls that
     * permanent — the reading its enchant slot gets when it is cast ([spellTargetPolarities]), asked
     * of the Aura once it is on the battlefield. Stay Hidden, Stay Silent is
     * [TargetPolarity.HARMFUL]: on our own creature it is a liability, not an asset.
     *
     * [TargetPolarity.UNKNOWN] when the catalog is off, the card is no plain Aura, or it takes
     * control of what it enchants (Control Magic's host sits on its controller's side *because* the
     * Aura works). Memoized per catalog: the board evaluator asks at every leaf.
     */
    fun auraHostPolarity(cardName: String): TargetPolarity {
        if (registry == null) return TargetPolarity.UNKNOWN
        return auraHostPolarities.getOrPut(cardName) {
            val definition = registry.getCard(cardName)
            when {
                definition == null || definition.script.auraTarget == null -> TargetPolarity.UNKNOWN
                ControlEnchantedPermanent in definition.script.staticAbilities -> TargetPolarity.UNKNOWN
                else -> TargetPolarityAnalyzer.forSpell(definition, ::tokenDefinition).singleOrNull() ?: TargetPolarity.UNKNOWN
            }
        }
    }

    /** A definition the polarity reader needs by name — a Role token a card creates. */
    private fun tokenDefinition(name: String): CardDefinition? = registry?.getCard(name)

    /**
     * The intent of one ability's [effect] — what a triggered or activated ability sitting on the
     * stack is doing. Always answers, even on [NONE]: an effect needs no registry to read.
     *
     * See [CardIntentAnalyzer.analyzeEffect] for why an ability is read from its effect rather
     * than from the card that produced it.
     */
    fun forEffect(effect: Effect): CardIntent = CardIntentAnalyzer.analyzeEffect(effect)

    companion object {
        /** The off position: no registry, no answers, pre-Phase-6 behaviour everywhere. */
        val NONE = IntentCatalog(null)

        /** A catalog backed by [registry]. */
        fun of(registry: CardRegistry): IntentCatalog = IntentCatalog(registry)
    }
}
