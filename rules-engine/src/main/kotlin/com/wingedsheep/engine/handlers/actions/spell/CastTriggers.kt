package com.wingedsheep.engine.handlers.actions.spell

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.event.PendingTrigger
import com.wingedsheep.engine.event.TriggerContext
import com.wingedsheep.engine.handlers.ObjectReferenceEnvironment
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.FlashTypeGrants
import com.wingedsheep.engine.mechanics.ObjectNames
import com.wingedsheep.engine.mechanics.OffspringGrants
import com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver
import com.wingedsheep.engine.mechanics.mana.ReplicateSource
import com.wingedsheep.engine.mechanics.stack.StackResolver
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.AfterResolveDestinationComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderRegistryComponent
import com.wingedsheep.engine.state.components.player.GrantedSpellKeywordsComponent
import com.wingedsheep.engine.state.components.stack.AdditionalEntryCounters
import com.wingedsheep.engine.state.components.stack.EntryKeywordGrant
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CopyTargetSpellEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.effects.StormCopyEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetRequirement

/** The spell just cast, as the cast triggers and riders see it. */
internal class CastSpellOnStack(
    val action: CastSpell,
    val cardDef: CardDefinition?,
    val cardComponent: CardComponent,
    /** The requirements its targets were chosen against — a copy may choose new ones from them. */
    val targetRequirements: List<TargetRequirement>,
    /** The zone it was cast from (read before it moved to the stack); `null` when unknown. */
    val castFromZone: com.wingedsheep.sdk.core.Zone? = null,
)

/**
 * The abilities that trigger on, and the one-shot riders consumed by, the casting of a spell — the
 * things the cast itself sets off rather than an event the settle boundary detects:
 *
 * - cascade (CR 702.85), ripple (CR 702.60) and demonstrate (CR 702.144) granted to the spell;
 * - copy triggers: storm (CR 702.40), conspire (CR 702.78), casualty (CR 702.153),
 *   replicate (CR 702.56);
 * - riders carried by the mana that paid (Cavern of Souls, Path of Ancestry, Pyromancer's Goggles, Scaled Nurturer,
 *   Carnelian Orb of Dragonkind);
 * - "the next spell you cast" riders — copies (Howl of the Horde), can't-be-countered (Mistrise
 *   Village) and other next-spell stamps (Savage Summoning), affinity (Don & Raph), free cast (World War Hulk I), resolution destination
 *   (Soulfire Grand Master).
 */
internal class CastTriggers(
    private val predicateEvaluator: PredicateEvaluator,
    private val grantedKeywordResolver: GrantedKeywordResolver,
    private val stackResolver: StackResolver,
) {

    /**
     * A triggered ability of the spell itself, put on the stack above it: "when you cast this
     * spell" shapes, sourced by and triggered by the spell.
     */
    private fun selfTrigger(
        state: GameState,
        spell: CastSpellOnStack,
        key: String,
        effect: Effect,
        description: String,
    ): PendingTrigger {
        val action = spell.action
        val ability = TriggeredAbility(
            id = AbilityId("cast_$key"),
            trigger = EventPattern.SpellCastEvent(player = Player.You),
            binding = TriggerBinding.SELF,
            effect = effect,
            activeZones = setOf(Zone.STACK),
            descriptionOverride = description
        )
        val self = state.objectRef(action.cardId)
        return PendingTrigger(
            ability = ability,
            sourceId = action.cardId,
            objectReferences = ObjectReferenceEnvironment(captured = true, origin = self, source = self, triggering = self),
            sourceName = spell.cardComponent.name,
            controllerId = action.playerId,
            triggerContext = TriggerContext(
                triggeringEntityId = action.cardId,
                triggeringPlayerId = action.playerId,
                // Kept for when the spell leaves the stack first; blank for a nameless (face-down) spell.
                triggeringSpellName = state.getEntity(action.cardId)?.let { ObjectNames.of(it) }.orEmpty(),
            )
        )
    }

    /** The ability belongs to the permanent that gave the spell assist, not to the spell. */
    fun assisted(
        state: GameState, spell: CastSpellOnStack, helper: EntityId, grant: Assist.Grant, effect: Effect
    ): PendingTrigger {
        val trigger = selfTrigger(state, spell, "assist", effect, "Another player helped pay for the spell: ${effect.description}")
        val source = state.objectRef(grant.sourceId)
        return trigger.copy(
            sourceId = grant.sourceId,
            sourceName = grant.sourceName,
            objectReferences = trigger.objectReferences.copy(origin = source, source = source),
            triggerContext = trigger.triggerContext.copy(triggeringPlayerId = helper)
        )
    }

    private fun copyEffect(spell: CastSpellOnStack, spellEffect: Effect?, copyCount: Int) = StormCopyEffect(
        copyCount = copyCount,
        spellEffect = spellEffect,
        spellTargetRequirements = spell.targetRequirements,
        spellName = spell.cardComponent.name
    )

    /**
     * Casualty's copy. A printed casualty may carry riders for its copy — "The copy isn't legendary
     * and has starting loyalty X." (Ob Nixilis, the Adversary) — which the copy-target-spell path
     * applies (copiable-value exceptions on the stack, starting loyalty on the token, CR 707.10f);
     * a riderless casualty shares storm's copy.
     */
    private fun casualtyCopyEffect(spell: CastSpellOnStack, cardDef: CardDefinition, spellEffect: Effect?): Effect {
        val printed = cardDef.keywordAbilities.filterIsInstance<KeywordAbility.Casualty>().firstOrNull()
        if (printed == null || !printed.hasCopyRiders) return copyEffect(spell, spellEffect, 1)
        return CopyTargetSpellEffect(
            target = EffectTarget.TriggeringEntity,
            exceptions = printed.copyExceptions,
            tokenStartingLoyalty = printed.copyStartingLoyalty
        )
    }

    fun replicateSources(state: GameState, action: CastSpell, cardDef: CardDefinition?): List<ReplicateSource?> =
        if (action.declaredCostSlot != ChoiceSlot.REPLICATED || cardDef == null) emptyList()
        else grantedKeywordResolver.replicateSources(
            state, action.playerId, OffspringGrants.spellForOptionalCosts(cardDef, action.faceIndex), action.cardId
        )

    /**
     * Storm, conspire and casualty — each "copy this spell" trigger, reusing [StormCopyEffect] so
     * the retargeting, modal-copy, and stack-object clone plumbing is shared. A face-down spell has
     * no abilities (CR 708.2), so it triggers none.
     *
     * Storm triggers once per instance (CR 702.40b): the card's printed keyword, each matching
     * [GrantedSpellKeywordsComponent] grant (Ral's emblem), and each matching
     * `GrantKeywordToOwnSpells` static the caster controls (Prismari, the Inspiration). It triggers
     * even when it copies zero times (CR 702.40a) — the executor is a no-op at copyCount 0, but the
     * trigger must still land on the stack so "whenever an ability triggers" effects see it.
     *
     * Conspire and casualty are reflexive: "When you do, copy it and you may choose new targets for
     * the copy." — present only when their optional additional cost was paid.
     *
     * A permanent spell (Amphibian Downpour's storm) has no spell effect: its copies resolve into
     * token permanents (CR 707.10f), and an Aura copy's enchant target is among
     * [CastSpellOnStack.targetRequirements], so each copy may choose a new host like any target.
     */
    fun copyTriggers(
        state: GameState, spell: CastSpellOnStack, stormCount: Int, lockedReplicateSources: List<ReplicateSource?>
    ): List<PendingTrigger> {
        val action = spell.action
        val cardDef = spell.cardDef ?: return emptyList()
        val spellEffect = cardDef.script.spellEffect
        // A printed cascade, ripple or demonstrate is a self-cast trigger in the card definition. Add one separate
        // trigger for each grant (CR 702.60b, 702.85c), including on a face-down spell cast from a covered zone.
        val grantedCascade = List(grantedKeywordResolver.countGrants(
            state, action.playerId, cardDef, Keyword.CASCADE, action.cardId,
        )) {
            selfTrigger(state, spell, "cascade", com.wingedsheep.sdk.scripting.effects.CascadeEffect, "Cascade")
        }
        val grantedRipple = grantedKeywordResolver.grantParameters(
            state, action.playerId, cardDef, Keyword.RIPPLE, action.cardId,
        ).filterNotNull().map { n -> selfTrigger(state, spell, "ripple", Patterns.Mechanic.ripple(n), "Ripple $n") }
        val grantedDemonstrate = List(grantedKeywordResolver.countGrants(
            state, action.playerId, cardDef, Keyword.DEMONSTRATE, action.cardId,
        )) {
            selfTrigger(state, spell, "demonstrate", Patterns.Mechanic.demonstrate(), "Demonstrate")
        }
        val granted = grantedCascade + grantedRipple + grantedDemonstrate
        if (action.castFaceDown) return granted
        val name = spell.cardComponent.name

        val conspire = if (action.conspiredCreatures.isNotEmpty()) {
            listOf(selfTrigger(state, spell, "conspire", copyEffect(spell, spellEffect, 1), "Conspire — copy $name"))
        } else emptyList()
        val casualty = if (action.casualtyCreature != null) {
            listOf(selfTrigger(state, spell, "casualty", casualtyCopyEffect(spell, cardDef, spellEffect), "Casualty — copy $name"))
        } else emptyList()
        // Replicate (CR 702.56a): "When you cast this spell, if a replicate cost was paid for it,
        // copy it for each time its replicate cost was paid." Each paid instance triggers separately.
        val replicate = if (action.declaredCostSlot == ChoiceSlot.REPLICATED) {
            val second = action.declaredSecondCostTimes
            val counts = action.additionalCostPayment?.replicatePayments.orEmpty()
                .ifEmpty { listOf(action.declaredCostTimes - second, second) }
            // Payments stay locked. A static grant that ended during payment cannot trigger, and
            // another grant at the same price cannot inherit its payments (CR 702.56b).
            val live = if (lockedReplicateSources.any { it != null }) replicateSources(state, action, cardDef) else emptyList()
            lockedReplicateSources.mapIndexedNotNull { index, source ->
                val times = counts.getOrNull(index) ?: 0
                if (times <= 0 || (source != null && source !in live)) return@mapIndexedNotNull null
                selfTrigger(state, spell, "replicate", copyEffect(spell, spellEffect, times), "Replicate — copy $name $times time(s)")
            }
        } else emptyList()
        val storm = List(stormInstances(state, action, cardDef)) {
            selfTrigger(state, spell, "storm", copyEffect(spell, spellEffect, stormCount), "Storm — copy $name $stormCount time(s)")
        }
        return conspire + casualty + replicate + storm + granted
    }

    private fun stormInstances(state: GameState, action: CastSpell, cardDef: CardDefinition): Int {
        val grants = state.getEntity(action.playerId)?.get<GrantedSpellKeywordsComponent>()?.grants ?: emptyList()
        val evalContext = PredicateContext(controllerId = action.playerId)
        val componentGrants = grants.count { grant ->
            grant.keyword == Keyword.STORM &&
                predicateEvaluator.matches(state, state.projectedState, action.cardId, grant.spellFilter, evalContext)
        }
        // Each matching permanent is a separate instance of storm (CR 702.40b), so count them all
        // rather than short-circuiting.
        val staticGrants = grantedKeywordResolver.countGrants(state, action.playerId, cardDef, Keyword.STORM, action.cardId)
        val printed = if (cardDef.hasKeyword(Keyword.STORM)) 1 else 0
        return printed + componentGrants + staticGrants
    }

    // ---------------------------------------------------------------------------------------------
    // Mana riders
    // ---------------------------------------------------------------------------------------------

    /**
     * Applies every rider carried by the mana that paid for this spell. Some riders mutate the spell
     * directly (Cavern's MakesSpellUncounterable stamps a component) while others queue a triggered
     * ability above the spell (Path of Ancestry's conditional scry). A list, not a set: two
     * rider-carrying mana must fire the rider twice.
     */
    fun applyManaRiders(state: GameState, spell: CastSpellOnStack, riders: List<ManaSpellRider>): Pair<GameState, List<PendingTrigger>> {
        var newState = state
        val triggers = mutableListOf<PendingTrigger>()
        for (rider in riders) {
            val (afterRider, riderTriggers) = applyManaRider(newState, spell, rider)
            newState = afterRider
            triggers.addAll(riderTriggers)
        }
        return newState to triggers
    }

    /**
     * Applies the cast-this-way rider of the top-of-library permission this spell was cast through.
     * A spell goes through one permission, so at most one rider applies: the one the caster named
     * ([CastSpell.topLibraryCastRider]), else the first that does anything for it. The spell must match the permission as cast, not only as the card it was — a card cast
     * face down, or as another of its faces, may not be a spell that permission allows.
     */
    fun applyTopLibraryRider(
        state: GameState, spell: CastSpellOnStack, riders: List<TopLibraryCastRider>
    ): Pair<GameState, List<PendingTrigger>> {
        for (candidate in riders.sortedByDescending { it.rider == spell.action.topLibraryCastRider }) {
            if (!spellMatchesRider(state, spell, spell.action.playerId, candidate.sourceId, candidate.permissionFilter)) continue
            val applied = applyManaRider(state, spell, candidate.rider, candidate.sourceId)
            if (applied.first !== state || applied.second.isNotEmpty()) return applied
        }
        return state to emptyList()
    }

    /** [sourceId] is the permanent whose permission supplied the rider; null when mana or a pending grant did. */
    private fun applyManaRider(
        state: GameState, spell: CastSpellOnStack, rider: ManaSpellRider, sourceId: EntityId? = null
    ): Pair<GameState, List<PendingTrigger>> =
        when (rider) {
            is ManaSpellRider.MakesSpellUncounterable ->
                makeUncounterableWhenSpent(state, spell, rider.spellFilter) to emptyList()
            is ManaSpellRider.ScryOnSharedTypeWithCommander ->
                state to scryOnSharedTypeWithCommander(state, spell, rider.amount)
            is ManaSpellRider.TriggersWhenSpent ->
                state to triggerWhenSpent(state, spell, rider.spellFilter, rider.effect)
            is ManaSpellRider.GrantsKeywordWhenSpent ->
                grantKeywordWhenSpent(state, spell, rider.keyword, rider.spellFilter, rider.duration, sourceId) to emptyList()
            is ManaSpellRider.EntersWithCountersWhenSpent ->
                oweEntryCountersWhenSpent(state, spell, rider) to emptyList()
        }

    private fun spellMatches(state: GameState, action: CastSpell, filter: GameObjectFilter): Boolean =
        predicateEvaluator.matches(state, state.projectedState, action.cardId, filter, PredicateContext(controllerId = action.playerId))

    /**
     * Cavern of Souls' / Boseiju's rider: if the cast spell matches [spellFilter], it can't be
     * countered. Matched at payment time against the spell's cast characteristics, like the other
     * filtered riders — Boseiju's {C} spent on a creature spell leaves that spell counterable.
     */
    private fun makeUncounterableWhenSpent(state: GameState, spell: CastSpellOnStack, spellFilter: GameObjectFilter): GameState {
        if (!spellMatches(state, spell.action, spellFilter)) return state
        // On the spell, not the card: the card may be cast again later, with other mana.
        return state.updateEntity(spell.action.cardId) { c ->
            c.get<SpellOnStackComponent>()?.let { c.with(it.copy(grantedCantBeCountered = true)) } ?: c
        }
    }

    /**
     * Carnelian Orb of Dragonkind's / Hall of the Bandit Lord's rider: if the cast spell matches
     * [spellFilter], freeze [keyword] onto the spell's [SpellOnStackComponent.entryKeywordGrants]
     * for [duration]; `PermanentEntry` grants it as the spell becomes a permanent, so haste is live
     * the instant the permanent exists. Otherwise no-op (the mana paid for something else).
     *
     * Unlike the copy / scry riders this queues nothing onto the stack — "it gains haste" is a
     * continuous effect the printed card applies without a triggered ability.
     *
     * The spell is matched against its stack characteristics at payment time rather than at
     * resolution. That's what the printed rulings require: mana spent on a non-Dragon spell that
     * *becomes* a Dragon later in the turn grants nothing.
     *
     * Freezing the grant on the stack object rather than floating it at the spell's entity id keeps
     * a countered spell from carrying the keyword onto the same card if it's put onto the
     * battlefield later that turn (CR 400.7).
     */
    private fun grantKeywordWhenSpent(
        state: GameState,
        spell: CastSpellOnStack,
        keyword: String,
        spellFilter: GameObjectFilter,
        duration: Duration,
        sourceId: EntityId?,
    ): GameState {
        val action = spell.action
        if (!spellMatches(state, action, spellFilter)) return state
        return state.updateEntity(action.cardId) { c ->
            val onStack = c.get<SpellOnStackComponent>() ?: return@updateEntity c
            c.with(onStack.copy(entryKeywordGrants = onStack.entryKeywordGrants + EntryKeywordGrant(keyword, duration, sourceId)))
        }
    }

    /**
     * Guildmages' Forum's rider: if the cast spell matches the rider's filter, owe it the rider's
     * counters on [SpellOnStackComponent.additionalEntryCounters]; `PermanentEntry` places them as
     * the permanent enters, so counter-placement replacements apply then. Queues nothing — "that
     * creature enters with an additional +1/+1 counter" isn't a triggered ability. Matched at
     * payment time, like the other filtered riders.
     */
    private fun oweEntryCountersWhenSpent(
        state: GameState,
        spell: CastSpellOnStack,
        rider: ManaSpellRider.EntersWithCountersWhenSpent,
    ): GameState {
        val action = spell.action
        if (!spellMatches(state, action, rider.spellFilter)) return state
        // SpellCaster has already counted the current cast if it came from the command zone.
        val count = predicateEvaluator.amounts.evaluate(
            state, rider.count, EffectContext(sourceId = action.cardId, controllerId = action.playerId)
        )
        if (count <= 0) return state
        return state.updateEntity(action.cardId) { c ->
            val onStack = c.get<SpellOnStackComponent>() ?: return@updateEntity c
            c.with(
                onStack.copy(
                    additionalEntryCounters = onStack.additionalEntryCounters +
                        AdditionalEntryCounters(rider.counterType, count)
                )
            )
        }
    }

    /**
     * Pyromancer's Goggles' / Scaled Nurturer's rider: if the cast spell matches [spellFilter],
     * queue a trigger running [effect] above the spell. Otherwise no-op (the mana was spent on
     * something else).
     *
     * The trigger resolves *before* the spell — for Goggles' copy that is the printed behavior (the
     * copy is put onto the stack above the original and resolves first, CR 707.10), and the copy's
     * own retarget pause lets its controller choose new targets. Matching reads color/type off the
     * spell's [CardComponent] — projected *battlefield* state doesn't apply to an object on the
     * stack — and happens now, at payment time, not at trigger resolution.
     */
    private fun triggerWhenSpent(
        state: GameState,
        spell: CastSpellOnStack,
        spellFilter: GameObjectFilter,
        effect: Effect,
    ): List<PendingTrigger> {
        if (!spellMatches(state, spell.action, spellFilter)) return emptyList()
        return listOf(selfTrigger(state, spell, "trigger_when_spent", effect, effect.description))
    }

    /**
     * Path of Ancestry's rider: if the cast spell is a creature spell that shares a creature type
     * with any of the controller's commanders, queue a scry trigger above the spell. Otherwise no-op.
     *
     * Subtypes are read from base [CardComponent] for both the spell (it's on the stack, not the
     * battlefield, so projected battlefield state doesn't apply) and for each commander (looked up
     * via [CommanderRegistryComponent]). This matches the printed ruling that the commander's
     * creature types are checked at the moment the mana is spent.
     */
    private fun scryOnSharedTypeWithCommander(state: GameState, spell: CastSpellOnStack, amount: Int): List<PendingTrigger> {
        val cardComponent = spell.cardComponent
        if (!cardComponent.typeLine.isCreature) return emptyList()
        val spellSubtypes = cardComponent.typeLine.subtypes.mapTo(mutableSetOf()) { it.value.lowercase() }
        if (spellSubtypes.isEmpty()) return emptyList()

        val registry = state.getEntity(spell.action.playerId)?.get<CommanderRegistryComponent>() ?: return emptyList()
        val sharesType = registry.commanderIds.any { commanderId ->
            val commanderCard = state.getEntity(commanderId)?.get<CardComponent>() ?: return@any false
            commanderCard.typeLine.subtypes.any { it.value.lowercase() in spellSubtypes }
        }
        if (!sharesType) return emptyList()
        return listOf(selfTrigger(state, spell, "path_of_ancestry_scry", Patterns.Library.scry(amount), "Scry $amount"))
    }

    // ---------------------------------------------------------------------------------------------
    // "The next spell you cast" riders
    // ---------------------------------------------------------------------------------------------

    /**
     * Consumes every "next spell you cast" rider the spell matches. Each rider's filter is evaluated
     * with the rider's *own* source in the context, so a filter that reads a characteristic off the
     * permanent that created it resolves against that permanent at cast time. A copy rider puts its
     * copy trigger on the stack straight away; the returned result is a failure only if that fails.
     */
    fun consumeNextSpellRiders(state: GameState, spell: CastSpellOnStack, events: List<GameEvent>): ExecutionResult {
        val (afterCopies, copyEvents) = when (val copies = consumeCopyRiders(state, spell)) {
            null -> state to emptyList()
            else -> if (copies.outcome !is Outcome.Done) return copies else copies.newState to copies.events
        }
        var newState = afterCopies
        newState = consumeNextSpellRiderGrants(newState, spell)
        newState = consumeAffinityRiders(newState, spell)
        newState = consumeKeywordRiders(newState, spell)
        newState = consumeFreeCastRiders(newState, spell)
        newState = consumeNextSpellFlashGrants(newState, spell)
        newState = consumeResolveDestinationRiders(newState, spell)
        newState = consumeNextSpellCostModifiers(newState, spell)
        return ExecutionResult.success(newState, events + copyEvents)
    }

    /**
     * Pending spell copies (e.g., Howl of the Horde). Each entry carries its own spellFilter
     * (instant or sorcery by default, but e.g. "creature" is expressible). Face-down spells have no
     * characteristics, so they never match. Returns null when nothing matched.
     */
    private fun consumeCopyRiders(state: GameState, spell: CastSpellOnStack): ExecutionResult? {
        val action = spell.action
        if (action.castFaceDown) return null
        val matchingCopies = state.pendingSpellCopies.filter { pending ->
            if (pending.controllerId != action.playerId) return@filter false
            // Loki Laufeyson's "with mana value less than or equal to Loki's power" is
            // `manaValueAtMostDynamic(sourcePower())`, checked as the spell is cast, not when the
            // rider was created. If the source has since left the battlefield,
            // `lastKnownSourceSnapshot` carries what it last was there (stamped at departure by
            // ZoneTransitionService), so the cap reads its last-known power rather than its printed
            // one — CR 608.2h. Null while the source is still in play, which is the common case.
            val copyEvalContext = PredicateContext(
                controllerId = action.playerId,
                sourceId = pending.sourceId,
                lastKnownSourceSnapshot = pending.lastKnownSourceSnapshot
            )
            predicateEvaluator.matches(state, state.projectedState, action.cardId, pending.spellFilter, copyEvalContext)
        }
        if (matchingCopies.isEmpty()) return null
        // Remove consumed pending copies (keep persistent ones like The Mirari Conjecture Ch. III,
        // and any non-matching entries waiting for a different spell type).
        val newState = state.copy(
            pendingSpellCopies = state.pendingSpellCopies.filter { pending -> pending.persistent || pending !in matchingCopies }
        )
        val spellEffect = spell.cardDef?.script?.spellEffect
        if (spellEffect == null) return ExecutionResult.success(newState)

        // sourceId must point to the spell being copied (action.cardId), not the originating
        // permanent (e.g., Howl of the Horde). StormCopyEffectExecutor uses sourceId to clone the
        // SpellOnStackComponent via putSpellCopy; the originating permanent may be in the graveyard
        // by the time the trigger resolves.
        // Each rider is its own delayed trigger and so its own copy instruction: a copy-count
        // replacement (Twinning Staff) resizes each one, so they aren't merged into one copy effect.
        val self = newState.objectRef(action.cardId)
        var currentState = newState
        val events = mutableListOf<GameEvent>()
        for (rider in matchingCopies) {
            if (rider.copies <= 0) continue
            val copyAbility = TriggeredAbilityOnStackComponent(
                sourceId = action.cardId,
                objectReferences = ObjectReferenceEnvironment(captured = true, origin = self, source = self),
                sourceName = spell.cardComponent.name,
                controllerId = action.playerId,
                effect = copyEffect(spell, spellEffect, rider.copies),
                description = "Copy ${spell.cardComponent.name} ${rider.copies} time(s)"
            )
            val put = stackResolver.putTriggeredAbility(currentState, copyAbility)
            if (put.outcome !is Outcome.Done) return put
            currentState = put.newState
            events.addAll(put.events)
        }
        return ExecutionResult.success(currentState, events)
    }

    /**
     * "The next spell you cast this turn gets <rider>" grants (Mistrise Village's can't be countered,
     * Savage Summoning's additional +1/+1 counter). The first matching cast consumes every matching
     * entry and applies each one's rider to that spell, exactly as mana carrying the rider would have;
     * later spells get nothing. Unlike the copy rider, face-down spells aren't excluded — a face-down
     * spell is still "the next spell you cast", and the default Any filter matches it. A rider that
     * queues a trigger (`TriggersWhenSpent`) joins the pending-trigger wave like a mana rider's does.
     */
    private fun consumeNextSpellRiderGrants(state: GameState, spell: CastSpellOnStack): GameState {
        val matching = state.pendingNextSpellRiders.filter { spellMatchesRider(state, spell, it.controllerId, it.sourceId, it.spellFilter) }
        if (matching.isEmpty()) return state
        val consumed = state.copy(pendingNextSpellRiders = state.pendingNextSpellRiders.filter { it !in matching })
        val (afterRiders, triggers) = applyManaRiders(consumed, spell, matching.map { it.rider })
        return if (triggers.isEmpty()) afterRiders
        else afterRiders.copy(pendingTriggers = afterRiders.pendingTriggers + triggers)
    }

    /**
     * "The next time you cast an instant or sorcery spell from your hand this turn, put that card
     * into your hand instead of into your graveyard as it resolves" riders (Soulfire Grand Master).
     * The first matching cast consumes every matching entry — several activations all apply to that
     * one spell — and stamps it with a resolution-only destination: a countered or fizzled spell
     * still goes to the graveyard, and the rider is spent anyway (Soulfire ruling). "Your graveyard":
     * a spell cast by someone other than its owner is not redirected. A destination the spell
     * already carries (a cast-this-way rider that also covers counter and fizzle) is kept.
     */
    private fun consumeResolveDestinationRiders(state: GameState, spell: CastSpellOnStack): GameState {
        val matching = state.pendingNextSpellResolveDestinations.filter {
            it.allowsCastFrom(spell.castFromZone) &&
                spellMatchesRider(state, spell, it.controllerId, it.sourceId, it.spellFilter)
        }
        if (matching.isEmpty()) return state
        val consumed = state.copy(
            pendingNextSpellResolveDestinations = state.pendingNextSpellResolveDestinations.filter { it !in matching }
        )
        val cardId = spell.action.cardId
        val container = consumed.getEntity(cardId) ?: return consumed
        if (container.get<CardComponent>()?.ownerId != spell.action.playerId) return consumed
        if (container.has<AfterResolveDestinationComponent>()) return consumed
        return consumed.updateEntity(cardId) { c ->
            c.with(AfterResolveDestinationComponent(destination = matching.first().destination, onlyIfResolved = true))
        }
    }

    /**
     * "Next spell has affinity for X" riders (Don & Raph). The cost reduction was already applied
     * by the cost calculator while these riders were present; consuming them here means only the
     * *next* matching spell is affected.
     */
    private fun consumeAffinityRiders(state: GameState, spell: CastSpellOnStack): GameState {
        val matching = state.pendingNextSpellAffinities.filter { spellMatchesRider(state, spell, it.controllerId, it.sourceId, it.spellFilter) }
        if (matching.isEmpty()) return state
        return state.copy(pendingNextSpellAffinities = state.pendingNextSpellAffinities.filter { it !in matching })
    }

    /**
     * "Next spell has improvise" riders (Archway of Innovation). The granted-keyword resolver
     * already reported the keyword while the spell was being cast; consuming them here means only
     * the *next* matching spell has it — and, like the affinity rider, a matching spell spends the
     * rider whether or not it used the keyword.
     */
    private fun consumeKeywordRiders(state: GameState, spell: CastSpellOnStack): GameState {
        val matching = state.pendingNextSpellKeywords.filter { spellMatchesRider(state, spell, it.controllerId, it.sourceId, it.spellFilter) }
        if (matching.isEmpty()) return state
        // The rider is spent, but the spell still has the keyword. In particular, cast triggers
        // check for convoke even when its controller paid entirely with mana.
        return state.copy(pendingNextSpellKeywords = state.pendingNextSpellKeywords.filter { it !in matching })
            .updateEntity(spell.action.cardId) { entity ->
                val onStack = entity.get<SpellOnStackComponent>() ?: return@updateEntity entity
                entity.with(onStack.copy(castKeywordGrants = onStack.castKeywordGrants + matching.map { it.keyword }))
            }
    }

    /**
     * "The next matching spell you cast this turn can be cast without paying its mana cost" riders
     * (World War Hulk I). The permission was already offered while the rider was present. Not gated
     * on `useWithoutPayingManaCost`: the printed text names a spell ("the next red or green creature
     * spell you cast this turn"), so a matching spell cast for full price is that spell and spends
     * the rider — the same contract as the affinity rider. Whole-turn permissions (`nextSpellOnly =
     * false`, Chandra, Flame's Catalyst) are never consumed.
     */
    private fun consumeFreeCastRiders(state: GameState, spell: CastSpellOnStack): GameState {
        val matching = state.pendingFreeCastSpells.filter {
            it.nextSpellOnly && it.allowsCastFrom(spell.castFromZone) && spellMatchesRider(state, spell, it.controllerId, it.sourceId, it.spellFilter)
        }
        if (matching.isEmpty()) return state
        return state.copy(pendingFreeCastSpells = state.pendingFreeCastSpells.filter { it !in matching })
    }

    /**
     * One-shot "the next sorcery spell you cast this turn can be cast as though it had flash" grants
     * (Quicken). Flash was already honoured at cast legality while the grant was live; the first
     * matching cast spends every matching one-shot grant — even a spell cast at sorcery speed, per
     * the Quicken ruling — while whole-duration grants (Borne Upon a Wind) are never consumed. A grant
     * over cards played (Scout's Warning) is spent here by a matching spell and by `PlayLandHandler`
     * when the matching card is played as a land.
     */
    private fun consumeNextSpellFlashGrants(state: GameState, spell: CastSpellOnStack): GameState {
        val casterId = spell.action.playerId
        return FlashTypeGrants.spendOneShots(state, casterId) { spellMatchesRider(state, spell, casterId, null, it.filter) }
    }

    /**
     * One-shot "the next spell you cast this turn costs {N} less" modifiers (Peerless Samurai). The
     * cost calculator already applied them while they were present; consuming every matching one
     * here means only the *next* matching spell is discounted — several stacked instances all go to
     * that one spell. Repeating modifiers (`nextSpellOnly = false`) are left alone. A face-down
     * cast only spends unfiltered entries — the only ones `CostCalculator.calculateFaceDownCost`
     * applies to it.
     */
    private fun consumeNextSpellCostModifiers(state: GameState, spell: CastSpellOnStack): GameState {
        val faceDown = spell.action.castFaceDown
        val matching = state.spellCostModifiers.filter {
            it.nextSpellOnly &&
                if (faceDown) it.controllerId == spell.action.playerId &&
                    (it.spellFilter == GameObjectFilter.Any || it.spellFilter == GameObjectFilter.Creature.faceDown())
                else spellMatchesRider(state, spell, it.controllerId, it.sourceId, it.spellFilter)
        }
        if (matching.isEmpty()) return state
        return state.copy(spellCostModifiers = state.spellCostModifiers.filter { it !in matching })
    }

    /**
     * The rider's own sourceId goes into the context so `EffectTarget.Self` resolves to it. A spell
     * cast face down is already on the stack here, so it is matched as the 2/2 creature it is.
     */
    private fun spellMatchesRider(
        state: GameState,
        spell: CastSpellOnStack,
        riderController: com.wingedsheep.sdk.model.EntityId,
        riderSource: com.wingedsheep.sdk.model.EntityId?,
        spellFilter: GameObjectFilter,
    ): Boolean {
        val action = spell.action
        if (riderController != action.playerId) return false
        val context = PredicateContext(controllerId = action.playerId, sourceId = riderSource)
        return predicateEvaluator.matches(state, state.projectedState, action.cardId, spellFilter, context)
    }
}
