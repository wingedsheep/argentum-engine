package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.engine.handlers.effects.composite.asConditional
import com.wingedsheep.engine.handlers.effects.composite.asMayDecide
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.HAUNTED_CREATURE
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.SagaChapterAbility
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.effects.AddSubtypeEffect
import com.wingedsheep.sdk.scripting.effects.BecomeCreatureEffect
import com.wingedsheep.sdk.scripting.effects.BeholdEffect
import com.wingedsheep.sdk.scripting.effects.MayRevealCardFromHandEffect
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CantAttackEffect
import com.wingedsheep.sdk.scripting.effects.CantBlockEffect
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.ChooseActionEffect
import com.wingedsheep.sdk.scripting.effects.ChooseColorThenEffect
import com.wingedsheep.sdk.scripting.effects.ChooseNumberThenEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.ConditionalOnCollectionEffect
import com.wingedsheep.sdk.scripting.effects.ConniveEffect
import com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenBatchEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ExchangeControlEffect
import com.wingedsheep.sdk.scripting.effects.FilterCollectionEffect
import com.wingedsheep.sdk.scripting.effects.FlipCoinEffect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.effects.GiveControlToTargetPlayerEffect
import com.wingedsheep.sdk.scripting.effects.GrantAttackBlockTaxPerCreatureTypeEffect
import com.wingedsheep.sdk.scripting.effects.GrantStaticAbilityEffect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.effects.LearnEffect
import com.wingedsheep.sdk.scripting.effects.LoseLifeEffect
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.RecordSourceObjectsEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.PayOrSufferEffect
import com.wingedsheep.sdk.scripting.effects.RepeatDynamicTimesEffect
import com.wingedsheep.sdk.scripting.effects.RepeatWhileEffect
import com.wingedsheep.sdk.scripting.effects.RevealCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect
import com.wingedsheep.sdk.scripting.effects.SecretChoice
import com.wingedsheep.sdk.scripting.effects.SecretChoiceEffect
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.effects.TapUntapCollectionEffect
import com.wingedsheep.sdk.scripting.effects.TapUntapEffect
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * The one traversal of a card's effect tree that both card scorers share.
 *
 * Two consumers want to read the same structure for different reasons:
 * [com.wingedsheep.ai.engine.LimitedCardRater] folds it into a 0–5 limited rating, and
 * [CardIntentAnalyzer] folds it into a set of [IntentTag]s. Before Phase 6 the rater owned a
 * private copy of the walk; extracting it here is what keeps the two from drifting.
 *
 * The shape it knows about is deliberately narrow — exactly what the rater walked before, so
 * moving it here changed no rating:
 *
 *  - **Gates.** `asConditional()` / `asMayDecide()` recognize the *lowered* `GatedEffect` forms of
 *    "if X, do Y" and "you may do Y" (see `ConditionalGate.kt`). Both branches are visited.
 *  - **Composites.** [CompositeEffect] children are visited in order.
 *  - **Named keyword actions that wrap a composite.** [ConniveEffect] and [LearnEffect] are a name
 *    around an ordinary pipeline, so the walk descends into the body. Without this the wrapper
 *    would hide the pipeline's `DrawCardsEffect` from every conniving or learning card and silently
 *    move their ratings and intent tags — the wrapper was introduced after this walk existed, and
 *    descending is what keeps the numbers identical to the pre-wrapper composite.
 *  - **A choice made at resolution that only parameterises its body.** [ChooseColorThenEffect]
 *    ("choose a color, then …") picks the color and runs `then` with it; what the card does is the
 *    body (Center Soul's protection grant), so the walk reads `then`.
 *    [ChooseNumberThenEffect] ("move any number of +1/+1 counters", Bioshift, Scrounging Bandar)
 *    is the same shape for a number: the body is the card, the number only sizes it.
 *  - **Everything else is a leaf**, including [ConditionalOnCollectionEffect] (which
 *    [payoffLeaves] and the rater's fold open onto both branches), [com.wingedsheep.sdk.scripting.effects.ModalEffect]
 *    modes, `ForEach` bodies and pipeline stages. Each consumer opens those in its own leaf instead:
 *    the rater folds a modal spell's best modes and a `ForEach` body and prices a pipeline by the
 *    analyzer's reading of it, and [CardIntentAnalyzer] reads them in `tagsOf` and by reading the script's
 *    *structural* slots (static abilities, activation costs, triggers) directly.
 *
 * The fold is generic because the two consumers combine children differently: the rater sums with
 * a per-composite cap, the analyzer unions. One recursion, two interpretations.
 */
object EffectWalker {

    /** A land retaining its old types adds its new creature types alongside the animation. */
    internal fun selfAnimationSubtype(leaf: Effect, leaves: List<Effect>): Boolean =
        leaf is AddSubtypeEffect && leaf.target == EffectTarget.Self && leaf.duration == Duration.EndOfTurn &&
            leaf.fromChosenValueKey == null && leaf.subtype in Subtype.ALL_CREATURE_TYPES &&
            leaves.any { it is BecomeCreatureEffect && it.target == leaf.target && it.duration == leaf.duration }

    /** Each player may exile cards before losing life for every card left in their own graveyard. */
    internal fun exileBeforeGraveyardLoss(root: Effect): SelectFromCollectionEffect? {
        val steps = (root as? CompositeEffect)?.effects ?: return null
        val collect = steps.getOrNull(0) as? ForEachEffect ?: return null
        val exile = steps.getOrNull(1) as? MoveCollectionEffect ?: return null
        val each = steps.getOrNull(2) as? ForEachEffect ?: return null
        val players = (collect.space as? IterationSpace.Players)?.players ?: return null
        if (players != Player.ActivePlayerFirst && players != Player.Each) return null
        if ((each.space as? IterationSpace.Players)?.players != players) return null
        val loss = each.body as? LoseLifeEffect ?: return null
        if (loss.target != EffectTarget.Controller ||
            loss.amount != DynamicAmount.AggregateZone(Player.You, Zone.GRAVEYARD)
        ) return null
        val body = (collect.body as? CompositeEffect)?.effects ?: return null
        val gather = body.getOrNull(0) as? GatherCardsEffect ?: return null
        val pick = body.getOrNull(1) as? SelectFromCollectionEffect ?: return null
        if (gather.source != CardSource.FromZone(Zone.GRAVEYARD) || pick.from != gather.storeAs ||
            pick.selection != SelectionMode.ChooseAnyNumber || pick.chooser != Chooser.Controller ||
            pick.filter != GameObjectFilter.Any || pick.restrictions.isNotEmpty() ||
            body.drop(2).any { it !is RevealCollectionEffect || it.from != pick.storeSelected }
        ) return null
        return pick.takeIf {
            collect.collectCollections[pick.storeSelected] == exile.from &&
                (exile.destination as? CardDestination.ToZone)?.zone == Zone.EXILE
        }
    }

    /** An entry trigger sets a permanent aside and links it to the source. */
    internal fun linkedExileSelection(leaves: List<Effect>): SelectFromCollectionEffect? {
        if (leaves.size != 3) return null
        val gather = leaves[0] as? GatherCardsEffect ?: return null
        val pick = leaves[1] as? SelectFromCollectionEffect ?: return null
        val exile = leaves[2] as? MoveCollectionEffect ?: return null
        return pick.takeIf {
            gather.source is CardSource.BattlefieldMatching && gather.storeAs == pick.from &&
                exile.from == pick.storeSelected && exile.linkToSource && exile.filter == null &&
                (exile.destination as? CardDestination.ToZone)?.zone == Zone.EXILE
        }
    }

    /** Whether [root] hands the permanent picked as [selection] to a player, for sure or on a lost flip. */
    internal fun givesPickAway(root: Effect, selection: String): Boolean = payoffLeaves(root).any {
        it is GiveControlToTargetPlayerEffect &&
            (it.permanent as? EffectTarget.PipelineTarget)?.collectionName == selection
    }

    /** A selection whose entire payoff is untapping the permanents just chosen. */
    internal fun untapSelection(leaves: List<Effect>): SelectFromCollectionEffect? {
        if (leaves.size != 3) return null
        val gather = leaves[0] as? GatherCardsEffect ?: return null
        val pick = leaves[1] as? SelectFromCollectionEffect ?: return null
        val untap = leaves[2] as? TapUntapCollectionEffect ?: return null
        return pick.takeIf {
            gather.source is CardSource.BattlefieldMatching && gather.storeAs == pick.from &&
                !untap.tap && untap.collectionName == pick.storeSelected
        }
    }

    /**
     * How to combine the parts of an effect tree into a `T`.
     *
     * Implement [leaf] for the effect types you care about and the three combinators for how a
     * parent node folds its children.
     */
    interface Fold<T> {
        /** An effect with no interior this walk descends into. */
        fun leaf(effect: Effect): T

        /** An immediate exile and return of the same object: a blink, not exile removal. */
        fun blink(exile: MoveToZoneEffect, returns: MoveToZoneEffect): T =
            composite(listOf(leaf(exile), leaf(returns)))

        /** A [CompositeEffect]'s children, already folded, in printed order. */
        fun composite(parts: List<T>): T

        /** "If <condition>, [thenValue]. Otherwise, [elseValue]." [elseValue] is null for no else. */
        fun conditional(thenValue: T, elseValue: T?): T

        /** "You may [thenValue]." */
        fun may(thenValue: T): T
    }

    /** Fold [effect] and everything under it with [f]. */
    fun <T> fold(effect: Effect, f: Fold<T>): T {
        effect.asConditional()?.let { branch ->
            return f.conditional(fold(branch.then, f), branch.otherwise?.let { fold(it, f) })
        }
        effect.asMayDecide()?.let { return f.may(fold(it.then, f)) }
        if (effect is CompositeEffect) {
            val parts = mutableListOf<T>()
            var index = 0
            while (index < effect.effects.size) {
                val exile = effect.effects[index] as? MoveToZoneEffect
                val returns = effect.effects.getOrNull(index + 1) as? MoveToZoneEffect
                if (exile != null && returns != null && isBlinkPair(exile, returns)) {
                    parts += f.blink(exile, returns)
                    index += 2
                } else {
                    // A successful-exile guard is bookkeeping for the same blink. Require the
                    // exact target/zone check and an immediate return, never an arbitrary condition.
                    val guarded = effect.effects.getOrNull(index + 1)?.asConditional()
                    val guardedParts = guarded?.then?.let {
                        if (it is CompositeEffect) it.effects else listOf(it)
                    }.orEmpty()
                    val guardedReturn = guardedParts.firstOrNull() as? MoveToZoneEffect
                    if (exile != null && guardedReturn != null && guarded?.otherwise == null &&
                        guarded?.condition == EntityMatches(exile.target, GameObjectFilter.Any.currentlyIn(Zone.EXILE)) &&
                        guardedReturn.fromZone == Zone.EXILE && isBlinkPair(exile, guardedReturn)) {
                        parts += f.blink(exile, guardedReturn)
                        if (guardedParts.size > 1) {
                            parts += f.conditional(f.composite(guardedParts.drop(1).map { fold(it, f) }), null)
                        }
                        index += 2
                    } else {
                        parts += fold(effect.effects[index++], f)
                    }
                }
            }
            return f.composite(parts)
        }
        if (effect is CreateTokenBatchEffect) return f.composite(effect.groups.map { fold(it, f) })
        if (effect is ConniveEffect) return fold(effect.body, f)
        if (effect is LearnEffect) return fold(effect.body, f)
        if (effect is com.wingedsheep.sdk.scripting.effects.PutStickerEffect && effect.whenPlaced != null) {
            return f.composite(listOf(f.leaf(effect), f.may(fold(requireNotNull(effect.whenPlaced), f))))
        }
        if (effect is ChooseColorThenEffect) return fold(effect.then, f)
        if (effect is ChooseNumberThenEffect) return fold(effect.then, f)
        return f.leaf(effect)
    }

    private fun isBlinkPair(exile: MoveToZoneEffect, returns: MoveToZoneEffect): Boolean =
        exile.destination == Zone.EXILE && returns.destination == Zone.BATTLEFIELD &&
            exile.target == returns.target && (exile.fromZone == null || exile.fromZone == Zone.BATTLEFIELD) &&
            (returns.fromZone == null || returns.fromZone == Zone.EXILE) &&
            returns.controllerOverride == null && exile.faceDown == null && returns.faceDown == null

    /**
     * The two steps of a blink that waits for the end step — "exile target creature you control.
     * Return it to the battlefield under its owner's control at the beginning of the next end step"
     * (Liberate, Niko, Light of Hope's exile before its Shards copy the creature): the exile and the
     * delayed trigger that brings the same object back. Like an immediate blink
     * ([blinkMoves]) the object comes back, so the exile is no removal of ours.
     * Returns the exile and the [CreateDelayedTriggerEffect], both members of [leaves].
     */
    fun delayedBlinks(leaves: List<Effect>): List<Effect> =
        leaves.filterIsInstance<CreateDelayedTriggerEffect>().flatMap { delayed ->
            // Only a return timed to a step: one waiting on an event may never come.
            if (delayed.trigger != null || delayed.step == null) return@flatMap emptyList()
            val returns = delayed.effect as? MoveToZoneEffect ?: return@flatMap emptyList()
            val exile = leaves.firstOrNull { it is MoveToZoneEffect && isBlinkPair(it, returns) }
                ?: return@flatMap emptyList()
            listOf(exile, delayed)
        }

    /** The actual move instances belonging to an immediate blink, preserving branch boundaries. */
    fun blinkMoves(effect: Effect): List<MoveToZoneEffect> = fold(effect, object : Fold<List<MoveToZoneEffect>> {
        override fun leaf(effect: Effect) = emptyList<MoveToZoneEffect>()
        override fun blink(exile: MoveToZoneEffect, returns: MoveToZoneEffect) = listOf(exile, returns)
        override fun composite(parts: List<List<MoveToZoneEffect>>) = parts.flatten()
        override fun conditional(thenValue: List<MoveToZoneEffect>, elseValue: List<MoveToZoneEffect>?) =
            thenValue + elseValue.orEmpty()
        override fun may(thenValue: List<MoveToZoneEffect>) = thenValue
    })

    /**
     * Where in a card's script an effect lives, and how much a scorer should discount it for that.
     *
     * The discounts are the rater's, kept verbatim: a triggered ability is conditional on an event
     * happening, and an activated one is repeatable but costs resources every time.
     */
    enum class Origin(val discount: Double) {
        /** The spell's own effect — an instant or sorcery resolving. */
        SPELL(1.0),

        /** A triggered ability's effect. */
        TRIGGERED(0.8),

        /** A non-mana activated ability's effect. */
        ACTIVATED(0.6),
    }

    /**
     * One effect slot on a card: the root of an effect tree, where it was found, and the target
     * requirements declared beside it (what [RemovalBreadth] reads to tell Murder from Execute).
     */
    data class Slot(
        val effect: Effect,
        val origin: Origin,
        val targets: List<TargetRequirement> = emptyList(),
        val activationManaValue: Int = 0,
        /** A trigger that fires at the start of its controller's turn — see [firesWithItsTurnAhead]. */
        val turnAhead: Boolean = false,
        /** A trigger whose triggering entity is always an opponent's creature — see [triggersOnOpposingCreature]. */
        val opposingTriggeringEntity: Boolean = false,
    )

    /**
     * A trigger that resolves on its controller's own turn with a main phase of that turn still
     * ahead — or the main phase it fires in still open. What it grants "this turn" (Vance's
     * Blasting Cannons' exiled card, Fireglass Mentor's pick) can be spent as freely as a card
     * drawn that turn, sorcery-speed cards included.
     *
     *  - "At the beginning of your upkeep / draw step / main phase / combat / second main phase":
     *    every step of our own turn before the end step. One that fires at the second main phase
     *    resolves in it, and the stack empties there before the phase ends.
     *  - "Whenever this creature / a creature you control attacks", "whenever you attack": attacks
     *    are declared on their controller's turn, with the second main phase still to come. A
     *    filtered [EventPattern.AttackEvent] watches any player's creatures, so it is left out.
     *  - "Whenever this creature deals combat damage to a player": a creature hits a player in
     *    combat only as an attacker (CR 510.1), so on our turn, before the second main phase.
     *
     * A trigger on a spell cast, a creature becoming a target, or an end step is not: it can fire on
     * an opponent's turn or after the last main phase, and what it grants "this turn" may have no
     * window left to be spent in.
     */
    fun firesWithItsTurnAhead(trigger: TriggeredAbility): Boolean = when (val pattern = trigger.trigger) {
        is EventPattern.StepEvent -> pattern.player == Player.You && pattern.step in STEPS_BEFORE_OUR_LAST_MAIN
        is EventPattern.AttackEvent -> pattern.filter == null
        is EventPattern.YouAttackEvent -> pattern.player == Player.You
        is EventPattern.DealsDamageEvent -> trigger.binding == TriggerBinding.SELF && pattern.sourceFilter == null &&
            pattern.damageType == DamageType.Combat && pattern.recipient is Recipient.Player
        else -> false
    }

    private val STEPS_BEFORE_OUR_LAST_MAIN = Step.entries.takeWhile { it != Step.END }.toSet() - Step.UNTAP

    /**
     * Every effect slot on [script] that the walk knows how to read: the spell effect, each
     * triggered ability, each "as this enters" [OnEnterRun] replacement, each Saga chapter, and each
     * non-mana activated ability.
     *
     * A chapter ability is a triggered ability (CR 714.2b), so it is a [Origin.TRIGGERED] slot. It
     * triggers as the Saga enters or as its controller's precombat main phase begins (CR 714.3),
     * with a main phase still ahead, so it is [Slot.turnAhead] — the reading the engine's own
     * chapter trigger (a precombat-main step trigger) gets from [firesWithItsTurnAhead].
     *
     * Two omissions, both to keep the rater's numbers exactly what they were:
     * `stateTriggeredAbilities` (the rater never read them — [CardIntentAnalyzer] adds them on top
     * of this list itself) and mana abilities, which are the card's cost side rather than its
     * payoff and which the analyzer reads separately to recognize a mana rock.
     */
    fun slots(script: CardScript): List<Slot> = buildList {
        script.spellEffect?.let { add(Slot(it, Origin.SPELL, script.targetRequirements)) }
        HostCounterFade.without(script).triggeredAbilities.forEach {
            add(Slot(readableEffect(it), Origin.TRIGGERED, listOfNotNull(it.targetRequirement) + it.additionalTargetRequirements, turnAhead = firesWithItsTurnAhead(it), opposingTriggeringEntity = triggersOnOpposingCreature(it)))
        }
        // "As this permanent enters, …" ([OnEnterRun], Ixidron turning every other creature face
        // down) is a replacement, not a trigger, but it does what an enters trigger does — once, as
        // the permanent arrives — so it is read and discounted as one.
        script.replacementEffects.filterIsInstance<OnEnterRun>().forEach {
            add(Slot(it.effect, Origin.TRIGGERED))
        }
        script.sagaChapters.sortedBy { it.chapter }.forEach {
            add(Slot(it.effect, Origin.TRIGGERED, chapterTargets(it), turnAhead = true))
        }
        script.activatedAbilities
            .filterNot { it.isManaAbility }
            .forEach { add(Slot(it.effect, Origin.ACTIVATED, it.targetRequirements, activationManaValue(it.cost))) }
    }

    /**
     * The spell's alternate effect for a cast that paid its optional additional cost — kicker or
     * bargain's [CardScript.kickerSpellEffect], which replaces [CardScript.spellEffect] wholesale
     * ("if this spell was kicked, it deals 5 damage to target player or planeswalker", Unstable
     * Footing) — with the targets that cast declares. Kept out of [slots]: the rater sums those, and
     * the two branches are alternatives, never both. A reader asking "does this card do X
     * anywhere?" ([CardIntentAnalyzer]) adds it on top.
     */
    fun kickerSlot(script: CardScript): Slot? = script.kickerSpellEffect?.let {
        Slot(it, Origin.SPELL, script.kickerTargetRequirements.ifEmpty { script.targetRequirements })
    }

    /**
     * Whether [trigger]'s triggering entity is always a creature an opponent controls: "whenever a
     * creature attacks you or a planeswalker you control" (Lost in the Woods) — only an opponent's
     * creature can attack us — or an attack or block trigger filtered to an opponent's creatures.
     * An effect aimed at "that creature" then lands on the opponent's side, as one aimed at a
     * target creature an opponent controls would.
     */
    fun triggersOnOpposingCreature(trigger: TriggeredAbility): Boolean {
        if (trigger.binding != TriggerBinding.ANY && trigger.binding != TriggerBinding.OTHER) return false
        val filter = when (val pattern = trigger.trigger) {
            is EventPattern.AttackEvent -> pattern.filter
            is EventPattern.BlockEvent -> pattern.filter.takeUnless { pattern.batch }
            else -> null
        } ?: return false
        return CardIntentAnalyzer.someoneElses(filter.controllerPredicate) ||
            (trigger.trigger is EventPattern.AttackEvent &&
                StatePredicate.IsAttackingYouOrYourPlaneswalkers in filter.statePredicates)
    }

    /**
     * [trigger]'s effect as its readers should see it: when the payoff draws from the trigger's
     * captured collection ([IterationSpace.TRIGGER_CAPTURED_COLLECTION]) and the trigger's event
     * says what that collection holds, the effect with a stand-in gather of those objects in front.
     *
     * The captured set is filled by the engine when the trigger fires, so the effect alone names no
     * source — "you may exile one of those creatures" reads as an exile of nothing in particular,
     * `Pipeline(?→exile)`, with no intent and no rating. The event knows: a once-per-combat
     * "blocks or becomes blocked by one or more creatures" (Godsend) captures its combat partners,
     * and a creature only ever blocks, or is blocked by, an opposing player's creature. Spelled as
     * the battlefield gather of opposing creatures it stands for, every pipeline reader already
     * knows the rest — exiling one of them is spot removal, the reading an "exile target creature
     * an opponent controls" gets.
     *
     * Events whose captured set the stand-in can't name are left as they were.
     */
    fun readableEffect(trigger: TriggeredAbility): Effect {
        diedObjectReturn(trigger)?.let { return it }
        combatPairRemoval(trigger)?.let { return it }
        val standIn = capturedStandIn(trigger.trigger) ?: return trigger.effect
        if (leaves(trigger.effect).none(::readsCaptured)) return trigger.effect
        return CompositeEffect(
            listOf(GatherCardsEffect(standIn, IterationSpace.TRIGGER_CAPTURED_COLLECTION), trigger.effect),
            // The stand-in is the readers' spelling, not the card's: describe what the card says.
            descriptionOverride = trigger.effect.description,
        )
    }

    /** Haunt exiles the triggering card and records a host on its new exile object. */
    fun hauntHost(effect: Effect): EffectTarget? {
        val steps = (effect as? CompositeEffect)?.effects ?: return null
        if (steps.size != 4) return null
        val record = steps[3] as? RecordSourceObjectsEffect ?: return null
        if (record.key != HAUNTED_CREATURE) return null
        val source = steps[0] as? GatherCardsEffect ?: return null
        val exile = steps[1] as? MoveCollectionEffect ?: return null
        val host = steps[2] as? GatherCardsEffect ?: return null
        if ((source.source as? CardSource.Entity)?.entity != EffectTarget.TriggeringEntity ||
            exile.from != source.storeAs || (exile.destination as? CardDestination.ToZone)?.zone != Zone.EXILE ||
            exile.storeMovedAs == null || (record.on as? EffectTarget.PipelineTarget)?.collectionName != exile.storeMovedAs ||
            record.from != host.storeAs
        ) return null
        return (host.source as? CardSource.Entity)?.entity
    }

    /**
     * "When enchanted land dies, return that card to its owner's hand" (the Zendikons), "when this
     * creature dies, return it to its owner's hand": a dies trigger's triggering object is already a
     * card in the graveyard when the move resolves, so the move is a regrowth of it, not a bounce of
     * a permanent. Spelled with its graveyard origin, the readers see [IntentTag.RECURSION] where
     * the bare move ([MoveToZoneEffect] of [EffectTarget.TriggeringEntity]) read as removal.
     */
    private fun diedObjectReturn(trigger: TriggeredAbility): Effect? {
        val dies = trigger.trigger as? EventPattern.ZoneChangeEvent ?: return null
        if (dies.from != Zone.BATTLEFIELD || dies.to != Zone.GRAVEYARD) return null
        // When the recorded object dies, exiling that dead card is cleanup. Only its
        // source returning to hand is a payoff. No permanent was removed by this trigger.
        if (dies.recordedAs != null) {
            val pair = (trigger.effect as? CompositeEffect)?.effects
            if (pair?.size == 2) {
                val exile = pair.first() as? MoveToZoneEffect
                val rebuy = pair.last() as? MoveToZoneEffect
                if (exile?.target == EffectTarget.TriggeringEntity && exile.destination == Zone.EXILE &&
                    rebuy?.target == EffectTarget.Self && rebuy.destination == Zone.HAND) return rebuy
            }
        }
        val move = trigger.effect as? MoveToZoneEffect ?: return null
        if (move.target != EffectTarget.TriggeringEntity || move.fromZone != null) return null
        return move.copy(fromZone = Zone.GRAVEYARD)
    }

    /**
     * "Whenever equipped creature blocks or becomes blocked by a creature, destroy both creatures"
     * (Dead-Iron Sledge): a per-partner trigger captures its own creature and the partner, so moving
     * that pair off the battlefield removes the partner, with our creature as the price. Read as the
     * removal of the [EffectTarget.TriggeringEntity] it amounts to.
     */
    private fun combatPairRemoval(trigger: TriggeredAbility): Effect? {
        val pattern = trigger.trigger as? EventPattern.BlocksOrBecomesBlockedByEvent ?: return null
        if (pattern.oncePerCombat) return null
        val move = leaves(trigger.effect).singleOrNull() as? MoveCollectionEffect ?: return null
        val zone = (move.destination as? CardDestination.ToZone)?.zone ?: return null
        if (!readsCaptured(move)) return null
        return MoveToZoneEffect(
            target = EffectTarget.TriggeringEntity,
            destination = zone,
            byDestruction = move.moveType == MoveType.Destroy,
            fromZone = Zone.BATTLEFIELD,
        )
    }

    /** What [pattern]'s captured collection holds, as a gather source; null when it can't say. */
    private fun capturedStandIn(pattern: EventPattern): CardSource? = when (pattern) {
        is EventPattern.BlocksOrBecomesBlockedByEvent -> if (!pattern.oncePerCombat) null else
            CardSource.BattlefieldMatching((pattern.partnerFilter ?: GameObjectFilter.Creature).opponentControls())
        else -> null
    }

    private fun readsCaptured(leaf: Effect): Boolean = IterationSpace.TRIGGER_CAPTURED_COLLECTION == when (leaf) {
        is FilterCollectionEffect -> leaf.from
        is SelectFromCollectionEffect -> leaf.from
        is MoveCollectionEffect -> leaf.from
        else -> null
    }

    /** The target requirements a Saga chapter declares, in slot order. */
    fun chapterTargets(chapter: SagaChapterAbility): List<TargetRequirement> =
        listOfNotNull(chapter.targetRequirement) + chapter.additionalTargetRequirements

    private fun activationManaValue(cost: com.wingedsheep.sdk.scripting.AbilityCost): Int = when (cost) {
        is com.wingedsheep.sdk.scripting.AbilityCost.Atom ->
            (cost.atom as? com.wingedsheep.sdk.scripting.costs.CostAtom.Mana)?.cost?.cmc ?: 0
        is com.wingedsheep.sdk.scripting.AbilityCost.Composite -> cost.costs.sumOf(::activationManaValue)
        else -> 0
    }

    /**
     * "Gains 'This creature can't block'" (Incite Hysteria) read as the "can't block" it amounts to:
     * the creature having the ability matters to the rules, not to what the effect is for. "Can't
     * attack or block unless its controller pays …" (Whipgrass Entangler) benches the creature the
     * same way whenever its controller doesn't pay, so it is aimed and timed as the plain lock is;
     * simulation prices the tax itself.
     */
    private fun asStated(effect: Effect): List<Effect> = when {
        effect is GrantStaticAbilityEffect && (effect.ability as? CantBlock)?.filter?.scope == Scope.Self ->
            listOf(CantBlockEffect(effect.target, effect.duration))
        effect is GrantAttackBlockTaxPerCreatureTypeEffect ->
            listOf(CantAttackEffect(effect.target, effect.duration), CantBlockEffect(effect.target, effect.duration))
        else -> listOf(effect)
    }

    /**
     * Flatten [effect] to its leaves. Gate and composite structure is discarded, so this is the
     * right reader for a consumer that only asks "does this card do X anywhere?" — which is exactly
     * what an intent tag is.
     */
    fun leaves(effect: Effect): List<Effect> = fold(effect, LeafCollector)

    /** Preserve the group id across untap and stat changes that apply to each target (Hope and Glory). */
    fun targetGroupMember(leaf: Effect): Effect {
        val loop = leaf as? ForEachEffect ?: return leaf
        val space = loop.space as? IterationSpace.TargetsOf ?: return leaf
        val group = EffectTarget.BoundVariable(space.group)
        return when (val body = loop.body) {
            is ModifyStatsEffect -> if (body.target == EffectTarget.IterationEntity) body.copy(target = group) else leaf
            is TapUntapEffect -> if (body.target == EffectTarget.IterationEntity) body.copy(target = group) else leaf
            else -> leaf
        }
    }

    /**
     * [leaves], with every gate the walk stops at opened onto its payoff: the `then` and
     * `otherwise` of "you may pay {E}. If you do, …" ([com.wingedsheep.sdk.scripting.effects.Gate.MayPay]),
     * "you may discard a card. If you do, …" ([com.wingedsheep.sdk.scripting.effects.Gate.DoAction]),
     * a pay-X or pay-life gate, and a "you may …, otherwise …" choice. A pipeline's "if those cards
     * include …" branch ([ConditionalOnCollectionEffect]) opens the same way, both sides: whether it
     * fires depends on what the earlier steps gathered, but what it does is the card's payoff.
     *
     * The gate's own cost or action is left out on purpose: discarding or sacrificing to pay for
     * the payoff is the price, not what the ability is for, and reading it would call Pia's
     * "you may discard a card" a discard spell. An exchange of control is the exception ([exchangeInGate]). A gate someone else decides ([GatedEffect.decisionMaker],
     * the punisher shape — "its owner may put it on top of their library") stays a leaf: which branch
     * happens is the opponent's call, so each reader opens it its own way — the intent reader as
     * either branch (`CardIntentAnalyzer.punisherBranchLeaves`), the rater at its weaker one.
     *
     * "Proliferate X times" ([RepeatDynamicTimesEffect], Tam, the Possibility) opens onto its body:
     * doing a thing N times is for what the thing is for, and N is only how much. So does a
     * do-while ([RepeatWhileEffect], Ad Nauseam's "you may repeat this process"): whether it goes
     * round again is the loop's condition, what each round does is the card's payoff.
     * A coin flip ([FlipCoinEffect], Volatile Rig, Skittish Valesk) opens onto both its won and
     * lost branches the same way: the coin only picks which one happens. So does a secret number
     * choice read in its own context ([SecretChoice.Number]'s matched and unmatched branches,
     * Expert-Level Safe).
     *
     * Showing a card is free, so a reveal is for what it decides: "behold a Dragon. If you do, …"
     * ([BeholdEffect], Sarkhan, Dragon Ascendant's Treasure) opens onto its beheld and unbeheld
     * branches, and "you may reveal a Goblin card from your hand. If you don't, this land enters
     * tapped" ([MayRevealCardFromHandEffect], Auntie's Hovel) onto what declining costs.
     *
     * The static readers that ask what a card is *for* ([CardIntentAnalyzer], [TargetPolarityAnalyzer])
     * read this walk. [leaves] keeps stopping at the gate, because widening it would move the rater's
     * numbers — the same reason it stops at modes and `ForEach` bodies. One rater input reads this
     * walk on purpose: `LimitedCardRater.pipelineScore`'s reanimation check
     * (`CardIntentAnalyzer.putsChosenTargetsOntoOurBattlefield`), because a return behind a price we
     * choose to pay (Alesha, Who Smiles at Death) is still the card's recursion payoff.
     */
    fun payoffLeaves(effect: Effect): List<Effect> = leaves(effect).flatMap { leaf ->
        when {
            leaf is ConditionalOnCollectionEffect ->
                listOfNotNull(leaf.ifNotEmpty, leaf.ifEmpty).flatMap { payoffLeaves(it) }
            // "… unless you [cost]. If you do, [onPaid]": the punisher stays a leaf for the readers that
            // open its suffer, and the paid branch is read beside it.
            leaf is PayOrSufferEffect -> listOf(leaf) + leaf.onPaid?.let { payoffLeaves(it) }.orEmpty()
            leaf is RepeatDynamicTimesEffect -> payoffLeaves(leaf.body)
            leaf is RepeatWhileEffect -> payoffLeaves(leaf.body) + unionSteps(leaf)
            leaf is BeholdEffect -> listOfNotNull(leaf.ifBeheld, leaf.otherwise).flatMap { payoffLeaves(it) }
            leaf is MayRevealCardFromHandEffect -> leaf.otherwise?.let { payoffLeaves(it) }.orEmpty()
            leaf is FlipCoinEffect -> listOfNotNull(leaf.wonEffect, leaf.lostEffect).flatMap { payoffLeaves(it) }
            leaf is SecretChoiceEffect && secretBranches(leaf).isNotEmpty() ->
                secretBranches(leaf).flatMap { payoffLeaves(it) }
            leaf is ChooseActionEffect && choosesOwnBranch(leaf) ->
                leaf.choices.flatMap { payoffLeaves(it.effect) }
            leaf !is GatedEffect || leaf.decisionMaker != null -> listOf(leaf)
            else -> exchangeInGate(leaf) + listOfNotNull(leaf.then, leaf.otherwise).flatMap { payoffLeaves(it) }
        }
    }

    /**
     * "Exchange control of … If you don't or can't make an exchange, sacrifice this creature" (Gilded
     * Drake, Volatile Stormdrake): the one gate action that is what the card is for, not its price.
     */
    internal fun exchangeInGate(gated: GatedEffect): List<Effect> =
        (gated.gate as? Gate.DoAction)?.let { gate -> leaves(gate.action).filterIsInstance<ExchangeControlEffect>() }.orEmpty()

    /**
     * What a do-while hands on once it stops, spelled as the pipeline steps it amounts to: each union
     * it collected is the same cards its body stored. Without them a move after the loop acts on a
     * collection no step made, and "put the last chosen card into your hand" (Shrouded Lore) doesn't
     * read as a return from the graveyard the body chose it in.
     */
    private fun unionSteps(loop: RepeatWhileEffect): List<Effect> =
        loop.collectCollections.map { (pass, union) -> GatherCardsEffect(CardSource.FromVariable(pass), storeAs = union) }

    /** The branches a secret number choice runs once for its controller, and what follows them. */
    private fun secretBranches(choice: SecretChoiceEffect): List<Effect> =
        (choice.choice as? SecretChoice.Number)?.let {
            if (it.eachEffect != null || it.highestEffect != null || it.lowestEffect != null || it.tiedEffect != null) return emptyList()
            listOfNotNull(it.matchedEffect, it.unmatchedEffect)
        }.orEmpty().let { branches -> if (branches.isEmpty()) branches else branches + listOfNotNull(choice.then) }

    /**
     * [leaves] plus what every delayed trigger among them does when it fires, recursively — for a
     * reader that follows a collection the scheduling ability gathers into the delayed trigger
     * that moves it (`carryCollections`): "return that card … at the beginning of your next
     * upkeep" (Rescue from the Underworld) is still a return of the gathered card.
     */
    fun leavesThroughDelayed(effect: Effect, walk: (Effect) -> List<Effect> = ::leaves): List<Effect> =
        walk(effect).flatMap { leaf ->
            if (leaf is CreateDelayedTriggerEffect) listOf(leaf) + leavesThroughDelayed(leaf.effect, walk) else listOf(leaf)
        }

    /**
     * Whether the card's controller picks a [ChooseActionEffect]'s branch. Then every branch is
     * something the card can do, as a mode is: "add {R} or {G}", "protection from artifacts or from
     * the color of your choice". A branch someone else picks is the punisher shape — "that player
     * chooses …" — and, unlike a gate someone else decides, no reader opens it yet.
     */
    fun choosesOwnBranch(effect: ChooseActionEffect): Boolean =
        effect.player == EffectTarget.Controller || effect.player == EffectTarget.PlayerRef(Player.You)

    /**
     * What a delayed trigger does when it fires, as the payoff walk reads it: [payoffLeaves] of its
     * effect, minus the steps that only take back what the scheduling ability itself handled.
     *
     * "Put a creature card from your hand onto the battlefield; sacrifice it at the beginning of the
     * next end step" (Through the Breach), "return it to its owner's hand at end of turn" (Ilharg),
     * "exile it at the beginning of the next end step" after reanimating a target (Coalstoke
     * Gearhulk): the delayed step aims at "it" — a creature a pipeline of the ability moved, the
     * entity a `ForEach` around it is iterating, a permanent tapped to pay its cost, or anything
     * [siblings] (the other payoff steps of the scheduling ability) put onto the battlefield — and
     * is the price of the ability, not an answer. A "you sacrifice it" can only ever take our own
     * permanent, and a move off the battlefield that the same delayed effect moves back is a blink
     * (Long River Lurker). What remains is the delayed payoff: the draw at the next upkeep, the
     * blocker destroyed at end of combat.
     */
    fun firedLeaves(delayed: CreateDelayedTriggerEffect, siblings: List<Effect> = emptyList()): List<Effect> {
        val fired = payoffLeaves(delayed.effect)
        val putOntoBattlefield = (siblings + fired)
            .filter { it is MoveToZoneEffect && it.destination == Zone.BATTLEFIELD }
            .mapTo(HashSet()) { (it as MoveToZoneEffect).target }
        return fired.filterNot { takesBackItsOwn(it, putOntoBattlefield, delayed.carryCollections) }
    }

    /**
     * A `ForEach` over a collection the scheduling ability carried into the delayed trigger
     * ("exile those tokens", Tilonalli's Summoner) takes back its own when every step of its body
     * does — the iterated entity is one of "those", already handled by the scheduling ability.
     */
    private fun takesBackItsOwn(
        leaf: Effect,
        putOntoBattlefield: Set<EffectTarget>,
        carried: List<String>,
    ): Boolean = when (leaf) {
        is SacrificeTargetEffect -> !leaf.sacrificedByItsController || isIt(leaf.target) || leaf.target in putOntoBattlefield
        is MoveToZoneEffect -> leaf.destination != Zone.BATTLEFIELD && (isIt(leaf.target) || leaf.target in putOntoBattlefield)
        is ForEachEffect -> (leaf.space as? IterationSpace.Collection)?.collection in carried &&
            payoffLeaves(leaf.body).let { body ->
                body.isNotEmpty() && body.all { takesBackItsOwn(it, putOntoBattlefield, carried) }
            }
        else -> false
    }

    /** "It": an object the scheduling ability already handled, bound before the delayed trigger fires. */
    private fun isIt(target: EffectTarget): Boolean =
        target is EffectTarget.PipelineTarget || target is EffectTarget.TappedAsCost ||
            target == EffectTarget.IterationEntity

    private object LeafCollector : Fold<List<Effect>> {
        override fun leaf(effect: Effect): List<Effect> = asStated(effect)
        override fun composite(parts: List<List<Effect>>): List<Effect> = parts.flatten()
        override fun conditional(thenValue: List<Effect>, elseValue: List<Effect>?): List<Effect> =
            thenValue + elseValue.orEmpty()

        override fun may(thenValue: List<Effect>): List<Effect> = thenValue
    }
}
