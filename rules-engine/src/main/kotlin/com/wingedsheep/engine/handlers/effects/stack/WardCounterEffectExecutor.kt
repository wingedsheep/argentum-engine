package com.wingedsheep.engine.handlers.effects.stack

import com.wingedsheep.engine.mechanics.mana.pickOptions
import com.wingedsheep.engine.state.LifePaymentPurpose

import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.CounterUnlessCollectEvidenceContinuation
import com.wingedsheep.engine.core.CounterUnlessDiscardContinuation
import com.wingedsheep.engine.core.CounterUnlessPaysLifeContinuation
import com.wingedsheep.engine.core.CounterUnlessPaysManaSelectionContinuation
import com.wingedsheep.engine.core.CounterUnlessPlayerCountersContinuation
import com.wingedsheep.engine.core.CounterUnlessSacrificeContinuation
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.WardCostChoiceContinuation
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.WaterbendPermanentChoice
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.costs.CollectEvidenceResolver
import com.wingedsheep.engine.handlers.effects.BattlefieldFilterUtils
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.CompelledActionImmunity
import com.wingedsheep.sdk.scripting.CompelledAction
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.mana.sourcesForPicking
import com.wingedsheep.engine.legalactions.TapForGenericPermanentData
import com.wingedsheep.engine.mechanics.mana.TapForGeneric
import com.wingedsheep.engine.legalactions.utils.CostEnumerationUtils
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.engine.mechanics.stack.SpellCounterer
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.effects.WardCounterEffect
import kotlin.reflect.KClass

/**
 * Executor for WardCounterEffect.
 *
 * When a ward trigger resolves:
 * 1. Find the spell/ability that targeted the warded permanent (via targetingSourceEntityId).
 * 2. If it has already left the stack, do nothing.
 * 3. Branch on the ward cost:
 *    - WardCost.Mana → SelectManaSourcesDecision (canDecline=true)
 *    - WardCost.Life → YesNoDecision ("Pay N life?")
 *    - WardCost.Discard → YesNoDecision ("Discard N card(s)?"); on Yes, runs the
 *      standard discard pipeline (random or player's choice).
 *    - WardCost.Sacrifice → SelectCardsDecision over the controller's matching permanents
 *      (min 0, max N); selecting N pays and the spell resolves, declining counters it.
 *    - WardCost.CollectEvidence → SelectCardsDecision over the controller's graveyard with a
 *      `minTotalManaValue` floor (CR 701.59's sum gate); an empty selection declines.
 *    - WardCost.PlayerCounters → YesNoDecision ("Get five poison counters?"); on Yes, places the
 *      counters on the paying player (CR 122.1). Countered without a prompt when the payer
 *      can't get counters (a `LockPlayerCountersEffect` lock).
 *    - WardCost.Composite → pay each component cost in order (CR 702.21a; "Ward—{2}, Pay 2
 *      life"). Each component reuses the per-component flow above and carries the remaining
 *      components so the resumer charges the next one after a successful payment. Declining or
 *      being unable to pay any component counters the spell/ability immediately.
 *    - WardCost.Choice → ChooseOptionDecision over the options the payer can actually pay, plus a
 *      trailing "Counter spell" decline. The chosen option is then charged through the branch above
 *      for its own shape, so the disjunction adds a picker and nothing else.
 *    If the controller can't possibly pay, counter immediately.
 *
 * The per-component handlers are reusable from
 * [com.wingedsheep.engine.handlers.continuations.ManaPaymentContinuationResumer] (via
 * [chargeWardCost]) so a composite cost can resume into its next component after each payment
 * without re-deriving the ward source/controller context.
 */
class WardCounterEffectExecutor(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry,
    private val counterer: SpellCounterer
) : EffectExecutor<WardCounterEffect> {
    private val predicateEvaluator = zones.predicateEvaluator
    override val effectType: KClass<WardCounterEffect> = WardCounterEffect::class

    override fun execute(
        state: GameState,
        effect: WardCounterEffect,
        context: EffectContext
    ): EffectResult {
        val spellEntityId = context.triggerContext?.targetingSourceEntityId
            ?: return EffectResult.success(state)

        if (!state.stack.contains(spellEntityId)) {
            return EffectResult.success(state)
        }

        val container = state.getEntity(spellEntityId)
            ?: return EffectResult.success(state)

        val payingPlayerId = TargetResolutionUtils.stackObjectController(state, spellEntityId)
            ?: return EffectResult.success(state)

        // Resolve any DynamicLife component to a fixed Life amount at ward-resolution time
        // (CR 702.21b): "Ward—Pay life equal to ~" reads the live value now — e.g. Raubahn's
        // power, using last-known information if Raubahn has left the battlefield (handled by
        // EffectTarget.Self's LkiPolicy). All downstream payment / continuation machinery
        // then operates on a plain WardCost.Life, so no other branch needs to change.
        val resolvedCost = resolveDynamicLife(state, effect.cost, context)

        return chargeWardCost(
            state = state,
            zones = zones,
            counterer = counterer,
            cost = resolvedCost,
            remainingParts = emptyList(),
            spellEntityId = spellEntityId,
            container = container,
            payingPlayerId = payingPlayerId,
            wardSourceId = context.sourceId,
            controllerId = context.controllerId
        )
    }

    /**
     * Replace every [WardCost.DynamicLife] (including those nested in a [WardCost.Composite] or a
     * [WardCost.Choice]) with a fixed [WardCost.Life] by evaluating its
     * [com.wingedsheep.sdk.scripting.values.DynamicAmount] against the current state, clamped to
     * >= 0 (CR 702.21b — the amount is read when the ward ability *resolves*, which is now). Doing
     * it here rather than at payment time also keeps the value stable across a disjunction's picker
     * prompt. Other cost shapes pass through unchanged.
     */
    private fun resolveDynamicLife(
        state: GameState,
        cost: WardCost,
        context: EffectContext
    ): WardCost = when (cost) {
        is WardCost.DynamicLife ->
            WardCost.Life(zones.predicateEvaluator.amounts.evaluate(state, cost.amount, context).coerceAtLeast(0))
        is WardCost.Composite ->
            WardCost.Composite(cost.parts.map { resolveDynamicLife(state, it, context) })
        is WardCost.Choice ->
            WardCost.Choice(cost.options.map { resolveDynamicLife(state, it, context) })
        else -> cost
    }

    companion object {
        /** "your spell" or "your ability" — ward and Valkmira counter both (CR 702.21a). */
        private fun countered(state: GameState, spellEntityId: EntityId): String =
            if (state.getEntity(spellEntityId)?.has<SpellOnStackComponent>() == true) "your spell" else "your ability"

        /**
         * The label on the payment prompt. The ward keyword's own trigger reads "Ward"; the same
         * counter-unless-pays printed as an ability ("counter that spell or ability unless its
         * controller pays {1}" — Valkmira, Protector's Shield) is labelled by its source card, so
         * the payer isn't told about a ward the permanent doesn't have.
         */
        private fun promptSourceName(state: GameState, wardSourceId: EntityId?): String {
            if (wardSourceId == null || state.projectedState.hasKeyword(wardSourceId, Keyword.WARD)) return "Ward"
            return state.getEntity(wardSourceId)?.get<CardComponent>()?.name ?: "Ward"
        }

        /**
         * Charge a single ward [cost] against [payingPlayerId], carrying [remainingParts] (the
         * not-yet-paid components of an enclosing [WardCost.Composite]) so the continuation
         * resumer can charge the next component once this one is paid. Pass `emptyList()` for an
         * atomic (non-composite) ward cost.
         *
         * A [WardCost.Composite] unrolls into "charge `parts.first()` with `remainingParts =
         * parts.drop(1)`". The components themselves must be atomic ward costs (the SDK forbids
         * nesting another Composite).
         */
        fun chargeWardCost(
            state: GameState,
            zones: ZoneTransitionService,
            counterer: SpellCounterer,
            cost: WardCost,
            remainingParts: List<WardCost>,
            spellEntityId: EntityId,
            container: ComponentContainer,
            payingPlayerId: EntityId,
            wardSourceId: EntityId?,
            controllerId: EntityId?
        ): EffectResult {
            return when (cost) {
                is WardCost.Mana -> handleManaCost(
                    state, zones, counterer, spellEntityId, container, payingPlayerId,
                    cost.manaCost, cost.waterbend, remainingParts, wardSourceId, controllerId
                )
                is WardCost.Life -> handleLifeCost(
                    state, zones, counterer, spellEntityId, container, payingPlayerId,
                    cost.amount, remainingParts, wardSourceId, controllerId
                )
                is WardCost.Discard -> handleDiscardCost(
                    state, zones, counterer, spellEntityId, container, payingPlayerId,
                    cost.count, cost.random, cost.filter, remainingParts, wardSourceId, controllerId
                )
                is WardCost.Sacrifice, is WardCost.Blight -> handlePermanentCost(
                    state, zones, counterer, spellEntityId, payingPlayerId,
                    cost, remainingParts, wardSourceId, controllerId
                )
                is WardCost.CollectEvidence -> handleCollectEvidenceCost(
                    state, zones, counterer, spellEntityId, payingPlayerId,
                    cost.amount, remainingParts, wardSourceId, controllerId
                )
                is WardCost.PlayerCounters -> handlePlayerCountersCost(
                    state, counterer, spellEntityId, payingPlayerId,
                    cost.counterType, cost.amount, remainingParts, wardSourceId, controllerId
                )
                is WardCost.Choice -> handleChoiceCost(
                    state, zones, counterer, spellEntityId, payingPlayerId,
                    cost.options, remainingParts, wardSourceId, controllerId
                )
                is WardCost.Composite -> {
                    require(cost.parts.isNotEmpty()) { "WardCost.Composite must have at least one part" }
                    chargeWardCost(
                        state, zones, counterer, cost.parts.first(), cost.parts.drop(1) + remainingParts,
                        spellEntityId, container, payingPlayerId, wardSourceId, controllerId
                    )
                }
                // The dynamic life amount is resolved to a fixed WardCost.Life by execute()'s
                // resolveDynamicLife before any cost reaches here (including inside a Composite),
                // so this branch is unreachable; charge a 0-life cost defensively if it ever isn't.
                is WardCost.DynamicLife -> handleLifeCost(
                    state, zones, counterer, spellEntityId, container, payingPlayerId,
                    0, remainingParts, wardSourceId, controllerId
                )
            }
        }

        /**
         * Can [payingPlayerId] pay [cost] right now?
         *
         * The single source of truth for "unpayable ward cost → counter without a prompt"
         * (CR 702.21a). Each per-cost handler consults it before prompting, and
         * [WardCost.Choice] uses it to offer only the options the payer can actually take, so a
         * disjunction can never advertise a leg the payer would then fail to pay.
         *
         * [WardCost.PlayerCounters] is payable unless the payer can't get counters, and a
         * [WardCost.Composite] is payable only if *every* part is, mirroring its AND semantics.
         * The composite check is a snapshot: paying an earlier part can in principle make a later
         * one unpayable, and the per-part handler still counters at that point.
         */
        private fun canPayWardCost(
            state: GameState,
            zones: ZoneTransitionService,
            cost: WardCost,
            payingPlayerId: EntityId,
            controllerId: EntityId?
        ): Boolean = when (cost) {
            is WardCost.Mana -> canAffordManaCost(
                state, zones, payingPlayerId, ManaCost.parse(cost.manaCost), cost.waterbend
            )
            // CR 119.4 — a player can pay only life they have.
            is WardCost.Life -> state.canPayLife(payingPlayerId, cost.amount, LifePaymentPurpose.OTHER)
            // Resolved to a fixed Life before it ever reaches here; treat as free defensively.
            is WardCost.DynamicLife -> true
            is WardCost.Discard ->
                !CompelledActionImmunity.appliesTo(state, payingPlayerId, controllerId, CompelledAction.DISCARD, predicateEvaluator = zones.predicateEvaluator) &&
                    eligibleDiscardCount(state, zones, payingPlayerId, cost.filter) >= cost.count
            is WardCost.Blight -> blightCandidates(state, zones, payingPlayerId).isNotEmpty()
            is WardCost.Sacrifice ->
                !CompelledActionImmunity.appliesTo(state, payingPlayerId, controllerId, CompelledAction.SACRIFICE, predicateEvaluator = zones.predicateEvaluator) &&
                    sacrificeCandidates(state, zones, payingPlayerId, cost.filter).size >= cost.count
            // CR 701.59b fails closed — a graveyard that can't reach the total means the payer
            // can't choose to collect evidence at all. Same resolver gate [handleCollectEvidenceCost]
            // applies, so the two can't drift.
            is WardCost.CollectEvidence ->
                CollectEvidenceResolver.candidates(state, payingPlayerId, predicateEvaluator = zones.predicateEvaluator).canReach(cost.amount)
            // A player who can't get counters can't pay a cost that gives them some (Suncleanser's
            // 2018-07-13 ruling: "that cost can't be paid").
            is WardCost.PlayerCounters ->
                state.projectedState.canReceiveCounters(payingPlayerId, cost.counterType)
            is WardCost.Composite ->
                cost.parts.all { canPayWardCost(state, zones, it, payingPlayerId, controllerId) }
            is WardCost.Choice ->
                cost.options.any { canPayWardCost(state, zones, it, payingPlayerId, controllerId) }
        }

        /**
         * Ward—Get N [counterType] counters (e.g. The Serpent Society's "Ward—Get five poison
         * counters", CR 122.1 — a counter is a marker placed on an object *or player*).
         *
         * Countered without a prompt when the payer can't get counters ([canPayWardCost]);
         * otherwise a plain yes/no. On Yes the counters are
         * placed through the ordinary `AddCountersEffect` executor targeting the payer, so counter
         * replacement effects and `CountersAddedEvent` behave exactly as for any other source of
         * player counters (and the poison state-based action, CR 122.1f, follows from that).
         */
        private fun handlePlayerCountersCost(
            state: GameState,
            counterer: SpellCounterer,
            spellEntityId: EntityId,
            payingPlayerId: EntityId,
            counterType: CounterType,
            amount: Int,
            remainingParts: List<WardCost>,
            wardSourceId: EntityId?,
            controllerId: EntityId?
        ): EffectResult {
            if (!state.projectedState.canReceiveCounters(payingPlayerId, counterType)) {
                return counterSpellOrAbility(state, counterer, spellEntityId, controllerId)
            }
            val label = WardCost.PlayerCounters(counterType, amount).clause
                .replaceFirstChar { it.uppercase() }

            val decision = { decisionId: String -> YesNoDecision(
                id = decisionId,
                playerId = payingPlayerId,
                prompt = "$label or ${countered(state, spellEntityId)} will be countered",
                context = DecisionContext(
                    sourceId = wardSourceId,
                    sourceName = promptSourceName(state, wardSourceId),
                    phase = DecisionPhase.RESOLUTION
                ),
                yesText = label,
                noText = "Counter spell"
            ) }

            val continuation = CounterUnlessPlayerCountersContinuation(
                payingPlayerId = payingPlayerId,
                spellEntityId = spellEntityId,
                counterType = counterType,
                amount = amount,
                controllerId = controllerId,
                remainingWardParts = remainingParts,
                wardSourceId = wardSourceId
            )

            return EffectResult.from(state.suspendForDecision(decision, continuation))
        }

        /**
         * Ward—[option] or [option] (e.g. Titania, Rugged Rumbler's "Ward—Discard a card or pay
         * {2}") — the disjunction. Only the options [canPayWardCost] says the payer can take are
         * offered, plus a trailing "Counter spell" decline; if none is payable the spell is countered without
         * a prompt. Picking one charges it through its own ordinary handler, so this branch adds a
         * picker and no payment logic of its own.
         *
         * The shape mirrors `CostPaymentService.choicePrompt` (the same "payable options plus a
         * trailing decline, with the reduced list stored on the continuation" pattern), with one
         * deliberate difference: the decline is labelled "Counter spell" rather than "Don't pay",
         * because declining a ward cost has a consequence worth naming — and it matches the
         * `noText` the existing yes/no ward prompts already use.
         */
        private fun handleChoiceCost(
            state: GameState,
            zones: ZoneTransitionService,
            counterer: SpellCounterer,
            spellEntityId: EntityId,
            payingPlayerId: EntityId,
            options: List<WardCost>,
            remainingParts: List<WardCost>,
            wardSourceId: EntityId?,
            controllerId: EntityId?
        ): EffectResult {
            require(options.isNotEmpty()) { "WardCost.Choice must have at least one option" }

            // Counter without a question only when every player can see that no option can be
            // paid. When only hidden cards rule the options out, "Counter spell" is the one answer
            // offered, a forced pick answered without a prompt (#3340).
            if (options.all { publiclyUnpayable(state, zones, it, payingPlayerId, controllerId) }) {
                return counterSpellOrAbility(state, counterer, spellEntityId, controllerId)
            }
            val payable = options.filter {
                canPayWardCost(state, zones, it, payingPlayerId, controllerId)
            }

            val labels = payable.map { it.clause.replaceFirstChar { ch -> ch.uppercase() } } +
                "Counter spell"

            val decision = { decisionId: String -> ChooseOptionDecision(
                id = decisionId,
                playerId = payingPlayerId,
                prompt = if (promptSourceName(state, wardSourceId) == "Ward") "Choose one to pay for ward, or ${countered(state, spellEntityId)} will be countered"
                    else "Choose one to pay, or ${countered(state, spellEntityId)} will be countered",
                context = DecisionContext(
                    sourceId = wardSourceId,
                    sourceName = promptSourceName(state, wardSourceId),
                    phase = DecisionPhase.RESOLUTION
                ),
                options = labels
            ) }

            val continuation = WardCostChoiceContinuation(
                payingPlayerId = payingPlayerId,
                spellEntityId = spellEntityId,
                options = payable,
                controllerId = controllerId,
                remainingWardParts = remainingParts,
                wardSourceId = wardSourceId
            )

            return EffectResult.from(state.suspendForDecision(decision, continuation))
        }

        private fun blightCandidates(state: GameState, zones: ZoneTransitionService, payer: EntityId) =
            sacrificeCandidates(state, zones, payer, GameObjectFilter.Creature).filter {
                state.projectedState.canReceiveCounters(it, CounterType.MINUS_ONE_MINUS_ONE)
            }

        /**
         * Permanents [payingPlayerId] controls that can pay a Ward—Sacrifice cost. Computed
         * against **projected** state so subtypes granted by continuous effects (Ygra, Eater of
         * All making every other creature a Food) count.
         */
        private fun sacrificeCandidates(
            state: GameState,
            zones: ZoneTransitionService,
            payingPlayerId: EntityId,
            filter: GameObjectFilter
        ): List<EntityId> = BattlefieldFilterUtils.findMatchingOnBattlefield(
            state, filter.youControl(), PredicateContext(controllerId = payingPlayerId),
            predicateEvaluator = zones.predicateEvaluator
        )

        /**
         * Cards in [payingPlayerId]'s hand that could pay a Ward—Discard cost. When the ward names
         * a card type (Saruman of Many Colors' "Discard an enchantment, instant, or sorcery
         * card"), only matching cards count. The caster spends the spell as part of casting, so
         * the spell itself is not in hand here.
         */
        private fun eligibleDiscardCount(
            state: GameState,
            zones: ZoneTransitionService,
            payingPlayerId: EntityId,
            filter: GameObjectFilter?
        ): Int {
            if (filter == null) return state.getHand(payingPlayerId).size
            val predicateContext = PredicateContext(controllerId = payingPlayerId)
            val predicateEvaluator = zones.predicateEvaluator
            return state.getHand(payingPlayerId).count { cardId ->
                predicateEvaluator.matches(state, state.projectedState, cardId, filter, predicateContext)
            }
        }

        /**
         * Whether [payingPlayerId] can produce [manaCost]. With [waterbend] (Avatar: The Last
         * Airbender) they may also tap untapped artifacts and creatures, each paying {1} — the
         * same eligibility discovery and affordability check the activated-ability / spell
         * waterbend surfaces use.
         *
         * [manaSolver] and [waterbendPermanents] are passed in by callers that already built them
         * (the ward—mana handler needs both anyway to render its decision), so the affordability
         * check costs no extra solve or battlefield scan; callers that only ask the question build
         * them on demand.
         */
        private fun canAffordManaCost(
            state: GameState,
            zones: ZoneTransitionService,
            payingPlayerId: EntityId,
            manaCost: ManaCost,
            waterbend: Boolean,
            manaSolver: ManaSolver = ManaSolver(zones.cardRegistry, zones.predicateEvaluator),
            waterbendPermanents: List<TapForGenericPermanentData>? = null,
            /** Judge by public information only ([ManaSolver.couldPossiblyPay]), as [publiclyUnpayable] does. */
            publicOnly: Boolean = false
        ): Boolean {
            val spending = SpellPaymentContext.forResolutionCost(manaCost)
            if (publicOnly && manaSolver.couldPossiblyPay(state, payingPlayerId, manaCost, spellContext = spending)) return true
            if (!publicOnly && manaSolver.canPay(state, payingPlayerId, manaCost, spellContext = spending)) return true
            if (!waterbend) return false
            val costUtils = costEnumerationUtils(zones)
            val permanents = waterbendPermanents
                ?: costUtils.findTapForGenericPermanents(state, payingPlayerId, TapForGeneric.WATERBEND)
            return costUtils.canAffordWithTapForGeneric(state, payingPlayerId, manaCost, permanents)
        }

        /**
         * Ward—Sacrifice [filter] (e.g. "Sacrifice a Food").
         *
         * Valid sacrifice fodder is computed against projected state via
         * [BattlefieldFilterUtils.findMatchingOnBattlefield], so subtypes granted by continuous
         * effects (Ygra, Eater of All making every other creature a Food) count. If the paying
         * player controls no qualifying permanent they cannot pay, so the spell is countered
         * immediately. Otherwise they pick which permanent(s) to sacrifice (declining → counter).
         */
        private fun handlePermanentCost(
            state: GameState,
            zones: ZoneTransitionService,
            counterer: SpellCounterer,
            spellEntityId: EntityId,
            payingPlayerId: EntityId,
            cost: WardCost,
            remainingParts: List<WardCost>,
            wardSourceId: EntityId?,
            controllerId: EntityId?
        ): EffectResult {
            // Can't possibly pay → counter immediately. This also covers Sigarda, Host of Herons:
            // the ward trigger is an ability the warded permanent's controller controls, so a
            // protected caster can't choose to pay a sacrifice cost it imposes.
            if (!canPayWardCost(state, zones, cost, payingPlayerId, controllerId)) {
                return counterSpellOrAbility(state, counterer, spellEntityId, controllerId)
            }

            val filter = (cost as? WardCost.Sacrifice)?.filter ?: GameObjectFilter.Creature
            val count = (cost as? WardCost.Sacrifice)?.count ?: 1
            val validPermanents = if (cost is WardCost.Blight) blightCandidates(state, zones, payingPlayerId)
                else sacrificeCandidates(state, zones, payingPlayerId, filter)

            val fodderLabel = filter.description
            val prompt = if (cost is WardCost.Blight) {
                "Blight ${cost.amount} or ${countered(state, spellEntityId)} will be countered"
            } else if (count == 1) {
                "Sacrifice a $fodderLabel or ${countered(state, spellEntityId)} will be countered"
            } else {
                "Sacrifice $count ${fodderLabel}s or ${countered(state, spellEntityId)} will be countered"
            }

            val continuation = CounterUnlessSacrificeContinuation(
                blightAmount = (cost as? WardCost.Blight)?.amount,
                payingPlayerId = payingPlayerId,
                spellEntityId = spellEntityId,
                filter = filter,
                count = count,
                controllerId = controllerId,
                remainingWardParts = remainingParts,
                wardSourceId = wardSourceId
            )

            val decisionResult = DecisionHandler().createCardSelectionDecision(
                state = state,
                playerId = payingPlayerId,
                sourceId = wardSourceId,
                sourceName = promptSourceName(state, wardSourceId),
                prompt = prompt,
                options = validPermanents,
                minSelections = 0,
                maxSelections = count,
                ordered = false,
                phase = DecisionPhase.RESOLUTION,
                useTargetingUI = true,
                answer = continuation
            )

            return EffectResult.propagatePause(
                decisionResult.state,
                decisionResult.events
            )
        }

        /**
         * Ward—Collect evidence N (CR 701.59 — Axebane Ferox's "Ward—Collect evidence 4").
         *
         * Two things separate this from every other ward cost:
         *
         * 1. **The constraint is a sum, not a count.** The player exiles *any number* of cards from
         *    their graveyard whose mana values total at least [amount], and over-paying is legal, so
         *    the prompt is a variable-size selection (min 0 — declining — up to the whole graveyard)
         *    carrying `minTotalManaValue`. `DecisionValidators` enforces that floor on any non-empty
         *    submission, so the resumer only ever sees a decline or a legal collection.
         * 2. **CR 701.59b fails closed.** A graveyard that can't reach [amount] means the controller
         *    *can't choose to collect evidence* at all, so the spell is countered with no prompt
         *    rather than offering a payment they would have to refuse.
         *    [CollectEvidenceResolver.canCollect] is that gate, shared with every other context.
         *
         * When the graveyard totals exactly [amount] there is nothing to choose (every card must go),
         * but the *decision* still matters — declining is a real option for a ward cost, unlike the
         * mandatory [com.wingedsheep.engine.handlers.effects.player.CollectEvidenceExecutor] — so the
         * prompt is raised regardless.
         */
        private fun handleCollectEvidenceCost(
            state: GameState,
            zones: ZoneTransitionService,
            counterer: SpellCounterer,
            spellEntityId: EntityId,
            payingPlayerId: EntityId,
            amount: Int,
            remainingParts: List<WardCost>,
            wardSourceId: EntityId?,
            controllerId: EntityId?
        ): EffectResult {
            val candidates = CollectEvidenceResolver.candidates(state, payingPlayerId, predicateEvaluator = zones.predicateEvaluator)
            if (!candidates.canReach(amount)) {
                return counterSpellOrAbility(state, counterer, spellEntityId, controllerId)
            }

            val continuation = CounterUnlessCollectEvidenceContinuation(
                payingPlayerId = payingPlayerId,
                spellEntityId = spellEntityId,
                amount = amount,
                controllerId = controllerId,
                remainingWardParts = remainingParts,
                wardSourceId = wardSourceId
            )

            val decisionResult = DecisionHandler().createCardSelectionDecision(
                state = state,
                playerId = payingPlayerId,
                sourceId = wardSourceId,
                sourceName = promptSourceName(state, wardSourceId),
                prompt = "Collect evidence $amount (exile cards with total mana value $amount or " +
                    "greater from your graveyard) or ${countered(state, spellEntityId)} will be countered",
                options = candidates.cards,
                minSelections = 0,
                maxSelections = candidates.cards.size,
                ordered = false,
                phase = DecisionPhase.RESOLUTION,
                minTotalManaValue = amount,
                answer = continuation
            )

            return EffectResult.propagatePause(
                decisionResult.state,
                decisionResult.events
            )
        }

        private fun handleDiscardCost(
            state: GameState,
            zones: ZoneTransitionService,
            counterer: SpellCounterer,
            spellEntityId: EntityId,
            container: ComponentContainer,
            payingPlayerId: EntityId,
            count: Int,
            random: Boolean,
            filter: GameObjectFilter?,
            remainingParts: List<WardCost>,
            wardSourceId: EntityId?,
            controllerId: EntityId?
        ): EffectResult {
            // Too few cards in hand → counter immediately. That's public. Which cards match a
            // filter isn't, so a hand without enough matches is still asked, and "counter" is
            // its only answer (#3340).
            val cost = WardCost.Discard(count, random, filter)
            if (publiclyUnpayable(state, zones, cost, payingPlayerId, controllerId)) {
                return counterSpellOrAbility(state, counterer, spellEntityId, controllerId)
            }
            val payable = canPayWardCost(state, zones, cost, payingPlayerId, controllerId)

            val cardsLabel = if (filter != null) {
                if (count == 1) "a ${filter.description}" else "$count ${filter.description} cards"
            } else {
                if (count == 1) "a card" else "$count cards"
            }
            val randomSuffix = if (random) " at random" else ""

            val continuation = CounterUnlessDiscardContinuation(
                payingPlayerId = payingPlayerId,
                spellEntityId = spellEntityId,
                count = count,
                random = random,
                filter = filter,
                controllerId = controllerId,
                remainingWardParts = remainingParts,
                wardSourceId = wardSourceId
            )

            // A chosen discard of filtered cards is one question: pick the cards, or pick nothing
            // and let the spell be countered. With no match there is nothing to pick, which is
            // forced and answered without a prompt.
            if (filter != null && !random) {
                val options = if (payable) eligibleDiscards(state, zones, payingPlayerId, filter) else emptyList()
                val selection = { decisionId: String -> SelectCardsDecision(
                    id = decisionId,
                    playerId = payingPlayerId,
                    prompt = "Discard $cardsLabel or ${countered(state, spellEntityId)} will be countered",
                    context = DecisionContext(
                        sourceId = wardSourceId,
                        sourceName = promptSourceName(state, wardSourceId),
                        phase = DecisionPhase.RESOLUTION
                    ),
                    options = options,
                    minSelections = 0,
                    maxSelections = count,
                    selectedLabel = "Discard",
                ) }
                return EffectResult.from(state.suspendForDecision(selection, continuation))
            }

            val decision = { decisionId: String -> YesNoDecision(
                id = decisionId,
                playerId = payingPlayerId,
                prompt = "Discard $cardsLabel$randomSuffix or ${countered(state, spellEntityId)} will be countered",
                context = DecisionContext(
                    sourceId = wardSourceId,
                    sourceName = promptSourceName(state, wardSourceId),
                    phase = DecisionPhase.RESOLUTION
                ),
                yesText = "Discard $cardsLabel$randomSuffix",
                noText = "Counter spell",
                yesAvailable = payable
            ) }

            return EffectResult.from(state.suspendForDecision(decision, continuation))
        }

        /** The cards in [payingPlayerId]'s hand that can pay a Ward—Discard [filter] cost. */
        private fun eligibleDiscards(
            state: GameState,
            zones: ZoneTransitionService,
            payingPlayerId: EntityId,
            filter: GameObjectFilter
        ): List<EntityId> {
            val predicateContext = PredicateContext(controllerId = payingPlayerId)
            return state.getHand(payingPlayerId).filter { cardId ->
                zones.predicateEvaluator.matches(state, state.projectedState, cardId, filter, predicateContext)
            }
        }

        /**
         * Whether every player can see that [payingPlayerId] can't pay [cost]. Only this may
         * counter without a question (#3340). A discard of filtered cards can be ruled out publicly
         * only by the hand's size, since which cards match is hidden. Everything else is read as
         * [canPayWardCost] reads it, except mana: a hand that could hold a Spirit Guide keeps a
         * mana cost possible ([ManaSolver.couldPossiblyPay]).
         */
        fun publiclyUnpayable(
            state: GameState,
            zones: ZoneTransitionService,
            cost: WardCost,
            payingPlayerId: EntityId,
            controllerId: EntityId?
        ): Boolean = when (cost) {
            // A discard immunity is on the battlefield, so it is as public as the hand size.
            is WardCost.Discard -> state.getHand(payingPlayerId).size < cost.count ||
                CompelledActionImmunity.appliesTo(state, payingPlayerId, controllerId, CompelledAction.DISCARD, predicateEvaluator = zones.predicateEvaluator)
            is WardCost.Mana -> !canAffordManaCost(
                state, zones, payingPlayerId, ManaCost.parse(cost.manaCost), cost.waterbend, publicOnly = true
            )
            is WardCost.Composite -> cost.parts.any { publiclyUnpayable(state, zones, it, payingPlayerId, controllerId) }
            is WardCost.Choice -> cost.options.all { publiclyUnpayable(state, zones, it, payingPlayerId, controllerId) }
            else -> !canPayWardCost(state, zones, cost, payingPlayerId, controllerId)
        }

        private fun handleManaCost(
            state: GameState,
            zones: ZoneTransitionService,
            counterer: SpellCounterer,
            spellEntityId: EntityId,
            container: ComponentContainer,
            payingPlayerId: EntityId,
            manaCostString: String,
            waterbend: Boolean,
            remainingParts: List<WardCost>,
            wardSourceId: EntityId?,
            controllerId: EntityId?
        ): EffectResult {
            val manaCost = ManaCost.parse(manaCostString)

            val manaSolver = ManaSolver(zones.cardRegistry, zones.predicateEvaluator)

            // Ward—Waterbend (Avatar: The Last Airbender): the controller may tap their untapped
            // artifacts and creatures to help pay the generic, each paying {1}. Reuse the same
            // eligibility discovery as the activated-ability/spell waterbend surfaces so the rule
            // stays single-sourced. Found once and shared with the affordability check below.
            val waterbendPermanents = if (waterbend) {
                costEnumerationUtils(zones)
                    .findTapForGenericPermanents(state, payingPlayerId, TapForGeneric.WATERBEND)
            } else {
                emptyList()
            }

            // Counter without asking only when everyone can see the cost can't be paid (#3340). A
            // payer who can't actually pay is asked with "decline" as the only answer, which
            // auto-answers; the question's kind and source are the same either way.
            if (!canAffordManaCost(
                    state, zones, payingPlayerId, manaCost, waterbend,
                    manaSolver, waterbendPermanents, publicOnly = true
                )
            ) {
                return counterSpellOrAbility(state, counterer, spellEntityId, controllerId)
            }
            val payable = canAffordManaCost(
                state, zones, payingPlayerId, manaCost, waterbend, manaSolver, waterbendPermanents
            )

            val paymentContext = SpellPaymentContext.forResolutionCost(manaCost)
            val sources = if (payable) manaSolver.sourcesForPicking(state, payingPlayerId, paymentContext) else emptyList()
            val sourceOptions = sources.pickOptions()

            val solution = if (payable) manaSolver.solve(state, payingPlayerId, manaCost, spellContext = paymentContext) else null
            val autoPaySuggestion = solution?.sources?.map { it.entityId } ?: emptyList()

            val waterbendOptions = if (!payable) emptyList() else waterbendPermanents.map {
                WaterbendPermanentChoice(it.entityId, it.name, it.isCreature)
            }

            // "for ward" only when it is ward; a printed counter-unless-pays (Valkmira) just asks.
            val forWard = if (promptSourceName(state, wardSourceId) == "Ward") " for ward" else ""
            val payPrompt = if (waterbend) {
                "Pay $manaCost$forWard (tap artifacts/creatures to help) or ${countered(state, spellEntityId)} will be countered"
            } else {
                "Pay $manaCost$forWard or ${countered(state, spellEntityId)} will be countered"
            }

            val decision = { decisionId: String -> SelectManaSourcesDecision(
                id = decisionId,
                playerId = payingPlayerId,
                prompt = payPrompt,
                context = DecisionContext(
                    sourceId = wardSourceId,
                    sourceName = promptSourceName(state, wardSourceId),
                    phase = DecisionPhase.RESOLUTION
                ),
                availableSources = sourceOptions,
                requiredCost = manaCost.toString(),
                autoPaySuggestion = autoPaySuggestion,
                canDecline = true,
                waterbendPermanents = waterbendOptions,
                payAvailable = payable
            ) }

            val continuation = CounterUnlessPaysManaSelectionContinuation(
                payingPlayerId = payingPlayerId,
                spellEntityId = spellEntityId,
                manaCost = manaCost,
                availableSources = sourceOptions,
                autoPaySuggestion = autoPaySuggestion,
                controllerId = controllerId,
                remainingWardParts = remainingParts,
                wardSourceId = wardSourceId,
                waterbend = waterbend
            )

            return EffectResult.from(state.suspendForDecision(decision, continuation))
        }

        private fun handleLifeCost(
            state: GameState,
            zones: ZoneTransitionService,
            counterer: SpellCounterer,
            spellEntityId: EntityId,
            container: ComponentContainer,
            payingPlayerId: EntityId,
            lifeCost: Int,
            remainingParts: List<WardCost>,
            wardSourceId: EntityId?,
            controllerId: EntityId?
        ): EffectResult {
            // CR 810.9a — life paid as a cost comes out of the team's shared total; the can-pay
            // check reads it through canPayWardCost.
            if (!canPayWardCost(
                    state, zones, WardCost.Life(lifeCost), payingPlayerId, controllerId
                )
            ) {
                return counterSpellOrAbility(state, counterer, spellEntityId, controllerId)
            }

            val decision = { decisionId: String -> YesNoDecision(
                id = decisionId,
                playerId = payingPlayerId,
                prompt = "Pay $lifeCost life or ${countered(state, spellEntityId)} will be countered",
                context = DecisionContext(
                    sourceId = wardSourceId,
                    sourceName = promptSourceName(state, wardSourceId),
                    phase = DecisionPhase.RESOLUTION
                ),
                yesText = "Pay $lifeCost life",
                noText = "Counter spell"
            ) }

            val continuation = CounterUnlessPaysLifeContinuation(
                payingPlayerId = payingPlayerId,
                spellEntityId = spellEntityId,
                lifeCost = lifeCost,
                controllerId = controllerId,
                remainingWardParts = remainingParts,
                wardSourceId = wardSourceId
            )

            return EffectResult.from(state.suspendForDecision(decision, continuation))
        }

        /**
         * Build a [CostEnumerationUtils] from a [CardRegistry] — used to reuse the shared
         * waterbend eligibility discovery / affordability check (the same surface activated-ability
         * and spell waterbend use) when a Ward—Waterbend cost is being paid.
         */
        private fun costEnumerationUtils(zones: ZoneTransitionService) =
            CostEnumerationUtils(
                ManaSolver(zones.cardRegistry, zones.predicateEvaluator),
                CostCalculator(zones.cardRegistry, zones.predicateEvaluator),
                zones.predicateEvaluator,
                zones.cardRegistry
            )

        private fun counterSpellOrAbility(
            state: GameState,
            counterer: SpellCounterer,
            entityId: EntityId,
            countererId: EntityId?
        ): EffectResult = EffectResult.from(
            counterer.counterSpellOrAbility(state, entityId, countererId)
        )
    }
}
