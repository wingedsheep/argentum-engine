package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.ai.engine.evaluation.SynergyPresence
import com.wingedsheep.ai.engine.evaluation.EvaluationWeights
import com.wingedsheep.engine.mechanics.AbsorbInstances
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.composite.asConditional
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * "Is this the window for this card?" — the timing half of Phase 6.
 *
 * A one-ply evaluator has no notion of a window. It scores the board right after the spell
 * resolves, and a combat trick cast in your own main phase scores exactly as well there as one cast
 * after blockers, because `ThreatAssessment` reads the pumped power either way. The result is an AI
 * that dumps its instants at the first opportunity.
 *
 * Before Phase 6 the only correction was one hardcoded line in `Strategist`: `passScore - 1.5` on
 * the opponent's end step, applied to *every* candidate. That is both too blunt — it *encourages*
 * dumping a pump that is about to wear off in cleanup, exactly as much as it encourages a removal
 * spell that would otherwise rot in hand — and too narrow, since it says nothing about our own main
 * phase, which is where the mistake actually happens. This replaces it with a per-card verdict
 * driven by [CardIntent].
 *
 * A [TimingVerdict.Adjust] is in the board score's own units, so a point here is a point of board
 * value. A [TimingVerdict.NoWindow] is a different kind of claim; see there.
 */
class HoldPolicy(
    private val intents: IntentCatalog,
    /**
     * [AiProfile.combatTricksWaitForBlocks][com.wingedsheep.ai.engine.AiProfile.combatTricksWaitForBlocks]
     * — narrow the combat window to the steps where blocks are already in.
     */
    private val tricksWaitForBlocks: Boolean = false,
    /**
     * [AiProfile.holdRemovalForBetterTargets][com.wingedsheep.ai.engine.AiProfile.holdRemovalForBetterTargets]
     * — charge a removal spell for pointing at a target below a fair trade. See [RemovalPatience],
     * which is where the whole idea lives.
     */
    private val holdRemovalForBetterTargets: Boolean = false,
    /**
     * [com.wingedsheep.ai.engine.AiProfile.payoffsReadTheirFuel]: under [holdRemovalForBetterTargets],
     * a payoff's fuel counts toward whether it is worth the removal spell.
     */
    private val payoffsReadTheirFuel: Boolean = false,
    /**
     * Under [holdRemovalForBetterTargets], a creature's recurring growth and repeatable production
     * ([com.wingedsheep.ai.engine.evaluation.GrowthPotential]) count toward whether it is worth the
     * removal spell — Kiora of Fire and Ashes on nine lands is not a 2/2.
     */
    private val removalWorthReadsGrowth: Boolean = false,
    /**
     * [AiProfile.holdCountersForBetterSpells][com.wingedsheep.ai.engine.AiProfile.holdCountersForBetterSpells]
     * — charge a counterspell for answering a spell smaller than what the caster can still deploy.
     * See [CounterPatience].
     */
    private val holdCountersForBetterSpells: Boolean = false,
    /**
     * [AiProfile.cashCantripsInTheEndStep][com.wingedsheep.ai.engine.AiProfile.cashCantripsInTheEndStep]
     * — hand an instant-speed draw spell the end-step window this policy already hands removal.
     */
    private val cashCantripsInTheEndStep: Boolean = false,
    /**
     * [AiProfile.holdFlashPermanentsForAmbush][com.wingedsheep.ai.engine.AiProfile.holdFlashPermanentsForAmbush]
     * — stop deploying a flash creature on our own turn when the ambush window is still ahead. See
     * [AmbushWindow], which is where the whole idea lives.
     */
    private val holdFlashPermanentsForAmbush: Boolean = false,
    /**
     * [AiProfile.holdExpiringGrantsForCombat][com.wingedsheep.ai.engine.AiProfile.holdExpiringGrantsForCombat]
     * — stop paying for an activated ability whose whole payoff expires at cleanup, in a window
     * where nothing can spend it. See [ExpiringGrantWindow], which is where the whole idea lives.
     */
    private val holdExpiringGrantsForCombat: Boolean = false,
    /**
     * [AiProfile.refuseUnspendableGrants][com.wingedsheep.ai.engine.AiProfile.refuseUnspendableGrants]
     * — refuse an until-end-of-turn payoff that nothing left this turn can spend: an activation
     * ([ExpiringGrantWindow]) or a combat trick aimed at a creature sitting the fight out
     * ([trickTargetSitsOutTheFight]).
     */
    private val refuseUnspendableGrants: Boolean = false,
    /**
     * [AiProfile.refuseDeadSearches][com.wingedsheep.ai.engine.AiProfile.refuseDeadSearches]
     * — refuse an activation whose whole payoff is a library search our library cannot satisfy.
     * See [DeadSearch], which is where the whole idea lives.
     */
    private val refuseDeadSearches: Boolean = false,
    /**
     * [AiProfile.refuseEmptyPayoffs][com.wingedsheep.ai.engine.AiProfile.refuseEmptyPayoffs]
     * — refuse an activation whose whole payoff lands on nothing: a group effect over an empty
     * group, an attach to the current host, another Equipment move after combat, or a move before
     * combat onto no better an attacker. See
     * [EmptyPayoff], which is where the whole idea lives.
     */
    private val refuseEmptyPayoffs: Boolean = false,
    /**
     * [AiProfile.holdUnusablePumps][com.wingedsheep.ai.engine.AiProfile.holdUnusablePumps] — read
     * an untargeted team pump ([CardIntent.expiringGroupPump]) as a combat trick, refuse it once the
     * fight has left every creature of ours out, and defer any trick out of our own
     * beginning-of-combat step to the declare-attackers window.
     */
    private val holdUnusablePumps: Boolean = false,
    /**
     * [AiProfile.drawWithIdleMana][com.wingedsheep.ai.engine.AiProfile.drawWithIdleMana] — spend
     * the last main phase's idle mana on a sorcery-speed draw spell ([idleDrawWindow]), and keep an
     * instant-speed draw activation for the opponent's end step ([drawActivationVerdict]).
     */
    private val drawWithIdleMana: Boolean = false,
    /**
     * [AiProfile.holdInstantSpeedDeploys][com.wingedsheep.ai.engine.AiProfile.holdInstantSpeedDeploys]
     * — read a flash permanent's payoffs by what it can cash in on arrival, and give an instant
     * that only deploys ([AmbushWindow.holdsInstantDeploy]) the same hold.
     */
    private val holdInstantSpeedDeploys: Boolean = false,
    /**
     * [AiProfile.taxCountersReadTheirMana][com.wingedsheep.ai.engine.AiProfile.taxCountersReadTheirMana]
     * — read a "counter unless they pay {N}" against the mana its target's caster has left. See
     * [CounterTax], which is where the whole idea lives.
     */
    private val taxCountersReadTheirMana: Boolean = false,
    /**
     * [AiProfile.refuseWastedPayoffs][com.wingedsheep.ai.engine.AiProfile.refuseWastedPayoffs] —
     * refuse a permanent whose entry trigger has nothing to target ([TargetlessEntry]), an
     * end-of-turn shrink on a creature with no fight left ([ExpiringGrantWindow]), an end-of-combat
     * sweep keyed on blocks its creature will never make ([IdleBlockWatcher]) and a spells-only
     * mana grant nothing castable would spend ([UnspendableManaGrant]).
     */
    private val refuseWastedPayoffs: Boolean = false,
    /**
     * [AiProfile.lifelinkWaitsForBlocks][com.wingedsheep.ai.engine.AiProfile.lifelinkWaitsForBlocks]
     * — [ExpiringGrantWindow]'s deferral holds a lifelink-only grant until blockers are declared.
     */
    private val lifelinkWaitsForBlocks: Boolean = false,
    /**
     * [AiProfile.tapToGrowAtTheirEndStep][com.wingedsheep.ai.engine.AiProfile.tapToGrowAtTheirEndStep]
     * — hold a creature's "{T}: put counters on this creature" for the window where the tap costs
     * no attack and no block. See [SelfTapGrowthWindow], which is where the whole idea lives.
     */
    private val tapToGrowAtTheirEndStep: Boolean = false,
    /**
     * [AiProfile.tapToPingAtTheirEndStep][com.wingedsheep.ai.engine.AiProfile.tapToPingAtTheirEndStep]
     * — hold a creature's "{T}: deal damage to each opponent" for the window where the tap costs
     * no attack and no block. See [SelfTapPingWindow].
     */
    private val tapToPingAtTheirEndStep: Boolean = false,
    /**
     * [AiProfile.vigilantTapRemovalAttacksFirst][com.wingedsheep.ai.engine.AiProfile.vigilantTapRemovalAttacksFirst]
     * — hold a vigilant creature's "{T}: destroy target creature" until it has attacked. See
     * [VigilantTapWindow].
     */
    private val vigilantTapRemovalAttacksFirst: Boolean = false,
    /**
     * [AiProfile.borrowedCreaturesGoHome][com.wingedsheep.ai.engine.AiProfile.borrowedCreaturesGoHome]
     * — refuse an until-end-of-turn steal once the turn has no fight left for the borrowed creature
     * ([ExpiringGrantWindow], `PayoffKind.BORROW`).
     */
    private val borrowedCreaturesGoHome: Boolean = false,
    /**
     * [AiProfile.castBansDenyTheirTurn][com.wingedsheep.ai.engine.AiProfile.castBansDenyTheirTurn]
     * — reward a cast ban where it denies an opponent a whole turn of casting ([CastBanWindow]).
     */
    private val castBansDenyTheirTurn: Boolean = false,
    /**
     * [AiProfile.forcedAttacksOnTheirTurn][com.wingedsheep.ai.engine.AiProfile.forcedAttacksOnTheirTurn]
     * — reward a forced attack where it makes an opponent attack this turn ([ForcedAttackWindow]).
     */
    private val forcedAttacksOnTheirTurn: Boolean = false,
    /**
     * The profile's `EvaluationWeights.boardPresence`, so [RemovalPatience] can quote its discount
     * in the same currency as the board value it compares against. The default is the compiled
     * fallback's, which is what every profile that does not opt in would have used anyway.
     */
    private val boardPresenceWeight: Double = EvaluationWeights.DEFAULT.boardPresence,
    /**
     * The engine's legal actions for a player in a position — what [UnspendableManaGrant] asks of
     * the leaf a mana grant resolves to. Null where no engine is wired, and that reader then
     * declines.
     */
    private val legalActions: ((GameState, EntityId) -> List<LegalAction>)? = null,
    /**
     * [AiProfile.holdRemovalForUnseenThreats][com.wingedsheep.ai.engine.AiProfile.holdRemovalForUnseenThreats]
     * — the opponents' decklists, so [RemovalPatience] can raise its bar for the creatures they
     * have not drawn yet ([UnseenThreats]). Null reads the board alone.
     */
    private val opponentKnowledge: com.wingedsheep.ai.engine.hidden.OpponentKnowledge? = null,
) {
    private val synergy = SynergyPresence(intents)
    private val unseenThreats = opponentKnowledge?.let { UnseenThreats(it, intents) }

    /** Whether this policy can say anything. False when the agent has no card knowledge. */
    val isEnabled: Boolean get() = intents.isEnabled

    /**
     * The policy's reading of casting [cardName] here — the window it is in, plus what it is being
     * pointed at.
     *
     * The two halves are deliberately asymmetric about speed. **Windows** only judge instant-speed
     * cards: a sorcery has no window to wait for, and penalizing one would just make the AI pass
     * with a full hand. **[RemovalPatience]** judges any removal at all, because "is this creature
     * worth a card?" is the same question for a Pacifism as for a Doom Blade — and the Aura is the
     * case that motivated it.
     *
     * @param cast the materialized spell, when this action is one. Null for an activated ability,
     *   which spends no card and so is never charged for patience.
     * @param activation the materialized activation, when this action is one. The window half below
     *   reads the *card*, which for an activation is its source permanent — a different and much
     *   broader question than what the ability does, and the reason [activationVerdictFor] exists.
     */
    fun verdictFor(
        state: GameState,
        playerId: EntityId,
        cardName: String,
        cast: CastSpell? = null,
        activation: ActivateAbility? = null,
        /**
         * The position the action resolves to, for the readings a card cannot answer — what a
         * token it makes can do ([AmbushWindow.holdsInstantDeploy]). Null where there is none.
         */
        leaf: GameState? = null,
    ): TimingVerdict {
        // Asked first. It returns [TimingVerdict.Neutral] with every flag off and on any action
        // that is not an activation, so everything below is reached exactly as it was.
        activationVerdictFor(state, playerId, cardName, activation)
            .takeIf { it !is TimingVerdict.Neutral }
            ?.let { return it }

        // The ability of a spell already on the stack: the card's own window is behind it.
        if (activation != null && activation.sourceId in state.stack) return TimingVerdict.Neutral

        // A modal cast is read off the modes it chose, not the union the card carries in hand.
        val intent = (if (cast != null) intents.forCast(cardName, cast) else intents.forName(cardName))
            ?: return TimingVerdict.Neutral

        // A spell that, once resolved, loses us the game at a later step (Glorious End) is only a
        // play for a player who can win before that step comes — a plan two turns deep that the
        // simulation never sees: it scores the countered spell and not the loss. No window, ever.
        if (cast != null && intents.definition(cardName)?.let(CardIntentAnalyzer::spellCostsItsControllerTheGame) == true) {
            return TimingVerdict.NoWindow
        }

        // A permanent whose entry has nothing to point at — or an Aura whose entry is gated on a
        // creature it is not being cast onto — does nothing in any window. Nor does a sweep over
        // what a creature blocked when it can block nothing more, or borrowed spell mana with no
        // spell to spend it on.
        if (refuseWastedPayoffs && cast != null) {
            val definition = intents.definition(cardName)
            val predicates = intents.predicates
            if (definition != null && predicates != null &&
                (TargetlessEntry.holds(state, playerId, definition, cast.cardId, predicates) ||
                    UnmetAuraEntry.holds(state, playerId, definition, cast.cardId, cast.targets, predicates) ||
                    IdleBlockWatcher.holds(state, definition, cast.targets) ||
                    UnspendableManaGrant.holds(state, playerId, definition, leaf, legalActions))
            ) {
                return TimingVerdict.NoWindow
            }
            // A permanent flashed in outside a sorcery's window is sacrificed at the next cleanup
            // (Parapet, Mystic Veil): only a fight, or an answer to something on the stack, repays the
            // card. Any other time, waiting for our main phase keeps the permanent.
            if (cast.useFlashSacrifice == true && state.stack.isEmpty() &&
                state.step != Step.DECLARE_ATTACKERS && state.step != Step.DECLARE_BLOCKERS
            ) {
                return TimingVerdict.NoWindow
            }
            // An end-of-turn shrink with no fight left to shrink — the spell twin of the
            // activation reading in [activationVerdictFor].
            val resolves = definition?.let { castEffects(it, cast) }
            // Vote control must resolve before the first ballot. A cantrip can still
            // be cashed in on the last end step if no vote came along.
            if (resolves != null && resolves.any { effect ->
                    EffectWalker.payoffLeaves(effect).any(ExpiringGrantWindow::controlsVotes)
                } && !isOpponentEndStep(state, playerId) && !votePending(state)
            ) return TimingVerdict.NoWindow
            // So does a keyword granted until end of turn (Jump's flying) with no fight left to
            // spend it in. A combat trick keeps its own reading in [windowVerdictFor].
            if (resolves != null && ExpiringGrantWindow.castBuysNothing(
                    state, playerId, resolves, cast.targets + cast.modeTargetsOrdered.flatten(), intents,
                    readKeywordGrants = refuseUnspendableGrants && IntentTag.COMBAT_TRICK !in intent.tags,
                    fightMustBeOn = intent.speed == Speed.INSTANT && state.stack.isEmpty(),
                    canWaitForATarget = intent.speed == Speed.INSTANT,
                    xValue = cast.xValue,
                )
            ) {
                return TimingVerdict.NoWindow
            }
            // "Other creatures can't attack this turn" (Intimidation Bolt) cast on our own turn before
            // we attack keeps our own attackers home: the board score sees the removal, not the
            // attack it costs. After our attack is declared, or on their turn, the rider is free.
            if (resolves != null && resolves.any { ForcedAttackWindow.benchesOwnAttackNow(state, playerId, it) }) {
                return TimingVerdict.NoWindow
            }
            // A cantrip's combat lever where it buys nothing (Stun at their end step): the draw
            // comes just the same when the instant is cast in the lever's window. Patience's
            // releases still let it go as a plain cantrip.
            if (resolves != null && intent.speed == Speed.INSTANT &&
                ExpiringGrantWindow.cantripLeverBuysNothing(
                    state, playerId, resolves, cast.targets + cast.modeTargetsOrdered.flatten(), intents,
                    fightMustBeOn = state.stack.isEmpty(),
                ) &&
                !Patience.releasedOutright(state, state.projectedState, playerId)
            ) {
                return TimingVerdict.NoWindow
            }
        }
        // A creature borrowed until end of turn after the turn's last fight goes home unused.
        if (borrowedCreaturesGoHome && cast != null) {
            val resolves = intents.definition(cardName)?.let { castEffects(it, cast) }
            if (resolves != null && ExpiringGrantWindow.castBuysNothing(
                    state, playerId, resolves, cast.targets + cast.modeTargetsOrdered.flatten(), intents,
                    readBorrows = true, readShrinks = refuseWastedPayoffs, xValue = cast.xValue,
                )
            ) {
                return TimingVerdict.NoWindow
            }
        }

        // A ban on an opponent's spells, where it covers their whole turn: the board score sees only
        // the card spent, so name the window. An instant (Silence in their upkeep) is cast there
        // outright; a sorcery (Sphinx's Decree) only with mana nothing else wants this turn.
        if (castBansDenyTheirTurn && cast != null && IntentTag.CAST_BAN in intent.tags) {
            val definition = intents.definition(cardName)
            if (definition != null && CastBanWindow.deniesATurn(state, playerId, definition)) {
                return TimingVerdict.Adjust(
                    CAST_BAN_WINDOW, reason = "ban denies their turn", onlyWhenIdle = intent.speed != Speed.INSTANT,
                )
            }
        }

        // "Creatures target opponent controls attack this turn if able", on their turn before they
        // attack: the only window "this turn" holds an attack of theirs at all.
        if (forcedAttacksOnTheirTurn && cast != null && IntentTag.FORCED_ATTACK in intent.tags) {
            val definition = intents.definition(cardName)
            if (definition != null && ForcedAttackWindow.forcesAnAttack(state, playerId, definition, cast.targets.mapNotNull { (it as? ChosenTarget.Player)?.playerId })) {
                return TimingVerdict.Adjust(
                    FORCED_ATTACK_WINDOW, reason = "forces their attack", onlyWhenIdle = intent.speed != Speed.INSTANT,
                )
            }
        }

        val window = windowVerdictFor(state, playerId, castSpeedIntent(state, playerId, intent, cast), cast, leaf, cardName)
        // A card that accomplishes nothing here is already floored below passing; there is no
        // target trade left to price on top of that.
        if (window is TimingVerdict.NoWindow) return window

        // A tax counter is read against the mana they have left: futile, or the first of a stack.
        val stackCredit = if (taxCountersReadTheirMana && cast != null) {
            when (val reading = CounterTax.read(state, playerId, intent, cast, intents)) {
                CounterTax.Reading.Futile -> return TimingVerdict.NoWindow
                is CounterTax.Reading.FirstOfAStack -> boardPresenceWeight * reading.spellWorth
                CounterTax.Reading.Silent -> 0.0
            }
        } else {
            0.0
        }

        val patience = patienceFor(state, playerId, intent, cast)
        if (patience <= 0.0 && stackCredit == 0.0) return window

        val windowDelta = (window as? TimingVerdict.Adjust)?.delta ?: 0.0
        return TimingVerdict.Adjust(
            windowDelta + stackCredit - patience.coerceAtLeast(0.0),
            reason = if (stackCredit > 0.0) "first of stacked tax counters" else "patience",
        )
    }

    /**
     * What [cast] resolves: the spell's effect, or for a modal spell the modes it chose — of the
     * half it casts, for one half of a split or aftermath card (CR 709.3). Null for a shape this
     * does not read — a fused cast, a card with faces cast whole (an Adventure's creature, a modal
     * DFC's front), or a modal spell cast without its modes named.
     */
    private fun castEffects(definition: CardDefinition, cast: CastSpell): List<Effect>? {
        if (cast.castFused) return null
        val script = when (val index = cast.faceIndex) {
            null -> definition.script.takeIf { definition.cardFaces.isEmpty() }
            else -> definition.cardFaces.getOrNull(index)?.script
        } ?: return null
        val effect = script.spellEffect ?: return null
        if (effect !is ModalEffect) return listOf(effect)
        if (cast.chosenModes.isEmpty()) return null
        return cast.chosenModes.map { effect.modes.getOrNull(it)?.effect ?: return null }
    }

    /**
     * The patience discount for [cast], or `0.0` when the flags are off or the shape doesn't fit.
     *
     * The two bars are summed rather than chosen between, which costs nothing: each declines on the
     * other's shape — [RemovalPatience] wants a single opposing *permanent* target and
     * [CounterPatience] a single opposing *spell* — so at most one of them is ever non-zero.
     */
    private fun patienceFor(
        state: GameState,
        playerId: EntityId,
        intent: CardIntent,
        cast: CastSpell?,
    ): Double {
        if (cast == null) return 0.0
        val card = state.getEntity(cast.cardId)?.get<CardComponent>()?.let { intents.asCast(it, cast) } ?: return 0.0

        val removal = if (holdRemovalForBetterTargets) {
            RemovalPatience.discount(
                state, playerId, intent, card, cast.targets, boardPresenceWeight,
                synergy = if (payoffsReadTheirFuel) synergy else null,
                growth = if (removalWorthReadsGrowth) intents.growth else null,
                unseenThreats = unseenThreats,
            )
        } else {
            0.0
        }
        val counter = if (holdCountersForBetterSpells) {
            CounterPatience.discount(state, playerId, intent, cast.targets, intents, boardPresenceWeight)
        } else {
            0.0
        }
        return removal + counter
    }

    /**
     * The window half for an **activated ability**, which the card-driven one below cannot ask.
     *
     * Kept as its own entry point rather than as a branch in [windowVerdictFor] because the two
     * read different objects. That one reads the card, and for an activation the card is the source
     * permanent — [CardIntentAnalyzer] types anything with a non-mana activated ability as
     * [Speed.ACTIVATED], which the window half declines outright, so no branch there has ever seen
     * an activation. This reads the *ability*: what it does, how long it lasts, and whether it can
     * be paid for again later.
     *
     * A null lookup — the flag off, no card knowledge, or an ability granted by something other
     * than the card itself — is "no information" and returns [TimingVerdict.Neutral], leaving the
     * leaf score in charge exactly as before.
     */
    private fun activationVerdictFor(
        state: GameState,
        playerId: EntityId,
        cardName: String,
        activation: ActivateAbility?,
    ): TimingVerdict {
        if (activation == null) return TimingVerdict.Neutral
        // A vigilant creature attacks first and is tapped for its removal after.
        if (vigilantTapRemovalAttacksFirst && VigilantTapWindow.holds(state, playerId, activation, intents, legalActions)) {
            return TimingVerdict.NoWindow
        }
        if (!(holdExpiringGrantsForCombat || refuseUnspendableGrants || refuseDeadSearches ||
                refuseEmptyPayoffs || drawWithIdleMana || refuseWastedPayoffs || tapToGrowAtTheirEndStep ||
                tapToPingAtTheirEndStep || forcedAttacksOnTheirTurn)
        ) {
            return TimingVerdict.Neutral
        }
        val ability = intents.activatedAbility(cardName, activation.abilityId)
            ?: return TimingVerdict.Neutral
        // "{T}: Each creature attacks this turn if able" (Goblin Diplomats): on the opponent's turn
        // before they attack it forces their attack — the activation twin of the spell reading in
        // [verdictFor]. On our own turn the same requirement binds only our creatures: a price. Only
        // rewarded while another untapped creature of ours is left to block the attack it forces.
        if (forcedAttacksOnTheirTurn) {
            if (ForcedAttackWindow.bindsOwnAttackNow(state, playerId, ability.effect)) return TimingVerdict.NoWindow
            if (ForcedAttackWindow.forcesAnAttack(
                    state, playerId, ability.effect, activation.targets.mapNotNull { (it as? ChosenTarget.Player)?.playerId },
                ) && ForcedAttackWindow.keepsABlocker(state, playerId, activation.sourceId)
            ) {
                return TimingVerdict.Adjust(FORCED_ATTACK_WINDOW, reason = "forces their attack")
            }
        }
        // A search that can find nothing is a lost permanent and a shuffle, in every window.
        if (refuseDeadSearches) {
            val predicates = intents.predicates
            if (predicates != null && DeadSearch.holds(state, playerId, ability, activation, predicates)) {
                return TimingVerdict.NoWindow
            }
        }
        // "Target spell can't be countered" (Vexing Shusher): the one-spell counter shield, spent
        // only on a counterspell aimed at the spell it protects — the activation twin of
        // [castShieldsOurSpells]. Anywhere else the mana buys nothing.
        if (refuseUnspendableGrants &&
            EffectWalker.payoffLeaves(ability.effect).any { it is com.wingedsheep.sdk.scripting.effects.MakeSpellUncounterableEffect }
        ) {
            // A spell that is already uncounterable gains nothing from a second shield.
            val shielded = activation.targets.mapNotNull { (it as? ChosenTarget.Spell)?.spellEntityId }
                .filterTo(mutableSetOf()) { id ->
                    val spell = state.getEntity(id)
                    spell != null && !spell.has<com.wingedsheep.engine.state.components.identity.CantBeCounteredComponent>() &&
                        spell.get<SpellOnStackComponent>()?.grantedCantBeCountered != true
                }
            return if (counterAimedAt(state) { it in shielded }) TimingVerdict.Neutral else TimingVerdict.NoWindow
        }
        // An activation that changes nothing is a waste of its cost, in every window.
        if (refuseEmptyPayoffs && EmptyPayoff.holds(state, playerId, ability, activation, intents.predicates)) {
            return TimingVerdict.NoWindow
        }
        if (drawWithIdleMana) drawActivationVerdict(state, playerId, ability)?.let { return it }
        // An impulse activation off our turn (Scion of Opulence's "exile the top card … you may play
        // that card this turn" at their end step): the card evaporates before our main phase comes.
        if (drawWithIdleMana && !ability.isManaAbility && !state.isActiveTurnFor(playerId) && state.stack.isEmpty() &&
            isImpulseOnly(CardIntentAnalyzer.analyzeEffect(ability.effect, ability.targetRequirements).tags)
        ) {
            return TimingVerdict.NoWindow
        }
        // A tap that costs an attack or a block, for counters the opponent's end step buys for free.
        if (tapToGrowAtTheirEndStep && SelfTapGrowthWindow.holds(state, playerId, ability, activation)) {
            return TimingVerdict.NoWindow
        }
        // The same for damage to each opponent, unless that damage ends the game now.
        if (tapToPingAtTheirEndStep && SelfTapPingWindow.holds(state, playerId, ability, activation)) {
            return TimingVerdict.NoWindow
        }
        if (!(holdExpiringGrantsForCombat || refuseUnspendableGrants || refuseWastedPayoffs || borrowedCreaturesGoHome)) {
            return TimingVerdict.Neutral
        }
        val holds = ExpiringGrantWindow.holds(
            state, playerId, ability, intents,
            activation = activation,
            deferToLaterWindow = holdExpiringGrantsForCombat,
            refuseUnspendable = refuseUnspendableGrants,
            readShrinks = refuseWastedPayoffs,
            readRestrictions = refuseWastedPayoffs,
            lifelinkWaitsForBlocks = lifelinkWaitsForBlocks,
            readBorrows = borrowedCreaturesGoHome,
        )
        return if (holds) TimingVerdict.NoWindow else TimingVerdict.Neutral
    }

    /**
     * An instant-speed activation that only draws, scries or surveils ([ACTIVATION_FLOW_TAGS]), judged under
     * [drawWithIdleMana]: cashed at the opponent's end step, held everywhere before it while an
     * instant-speed card in hand wants the mana. Null when the ability is not that shape or the hold does not apply.
     *
     * The misplay (2026-10-11 logs, game 2 turn 11): Omashu City's "{4}, {T}, Sacrifice this land:
     * Draw a card" activated in our precombat main, tapping five of six lands while Pillar Launch
     * and Cunning Maneuver sat in hand — and a creature the trick could have saved traded on the
     * opponent's turn. The leaf prices a card drawn now exactly as one drawn at their end step, so
     * nothing told the AI the mana had a better use in between.
     *
     * The hold is a floor, like [ExpiringGrantWindow]'s, on the same argument: an ability cannot be
     * stripped from hand, so it is still there at the opponent's end step at the same cost, and the
     * mana it would have spent covered every trick until then. What casting it now buys that the end
     * step cannot — playing a land or a sorcery it draws — is real but small, and only argued for
     * when there is no instant-speed card holding the mana up; without one the leaf decides as
     * before. A spell on the stack, or one of [Patience.releasedOutright]'s releases, hands the
     * decision back too.
     */
    private fun drawActivationVerdict(
        state: GameState,
        playerId: EntityId,
        ability: ActivatedAbility,
    ): TimingVerdict? {
        if (ability.isManaAbility || ability.timing != TimingRule.InstantSpeed) return null
        if (createsTemporaryTrigger(ability.effect)) return null
        val tags = CardIntentAnalyzer.analyzeEffect(ability.effect).tags
        if (tags.isEmpty() || !tags.all { it in ACTIVATION_FLOW_TAGS }) return null
        // A copy-and-cast (Isochron Scepter) also reads as DRAW, but the copy is a spell that wants
        // its own window — an imprinted Fog in the opponent's combat — not the end step.
        if (EffectWalker.payoffLeaves(ability.effect).any {
                it is com.wingedsheep.sdk.scripting.effects.CopyCardIntoCollectionEffect ||
                    it is com.wingedsheep.sdk.scripting.effects.CopyCollectionIntoCollectionEffect
            }
        ) return null
        // A look at the top is worth about nothing on the board, so the window's bonus would decide
        // alone: it may only spend what empties at cleanup anyway, never life or a permanent
        // (Doom Whisperer's 2 life, Zahur's sacrifice). A draw is a card, worth its own price.
        if (IntentTag.DRAW !in tags && !costsOnlyUntilCleanup(ability.cost)) return null
        if (isOpponentEndStep(state, playerId)) {
            return TimingVerdict.Adjust(END_STEP_WINDOW, reason = "card flow at their end step")
        }
        if (state.stack.isNotEmpty()) return null
        if (!holdsInstantSpeedCard(state, playerId)) return null
        if (Patience.releasedOutright(state, state.projectedState, playerId)) return null
        return TimingVerdict.NoWindow
    }

    /**
     * Whether the payoff waits on a trigger's event rather than landing on resolution: a temporary
     * global trigger, or a triggered ability granted to a permanent (Ascendant Spirit's "whenever this
     * deals combat damage to a player, draw a card" upgrade wants this turn's attack, not their end step).
     */
    private fun createsTemporaryTrigger(effect: com.wingedsheep.sdk.scripting.effects.Effect): Boolean =
        EffectWalker.payoffLeaves(effect).any {
            (it is com.wingedsheep.sdk.scripting.effects.CreateGlobalTriggeredAbilityEffect &&
                it.duration != com.wingedsheep.sdk.scripting.Duration.Permanent) ||
                it is com.wingedsheep.sdk.scripting.effects.GrantTriggeredAbilityEffect
        }

    /** The permanents [cast] targets — the ones its protection can land on. */
    private fun castPermanentTargets(cast: CastSpell?): Set<EntityId> =
        cast?.targets.orEmpty().mapNotNull { (it as? ChosenTarget.Permanent)?.entityId }.toSet()

    /**
     * Whether [cast] resolves a protection spent only if its permanent would leave before cleanup:
     * a death-return grant ([ExpiringGrantWindow.returnsFromDeathThisTurn]) or indestructible
     * until end of turn ([ExpiringGrantWindow.shieldsFromDestructionThisTurn], Renegade's Getaway).
     */
    private fun castProtectsUntilCleanup(state: GameState, cast: CastSpell?): Boolean {
        if (cast == null) return false
        val name = state.getEntity(cast.cardId)?.get<CardComponent>()?.name ?: return false
        val definition = intents.definition(name) ?: return false
        return castEffects(definition, cast)?.any { effect ->
            EffectWalker.payoffLeaves(effect).any {
                ExpiringGrantWindow.returnsFromDeathThisTurn(it) || ExpiringGrantWindow.shieldsFromDestructionThisTurn(it) ||
                    ExpiringGrantWindow.shieldsFromSpellsThisTurn(it)
            }
        } == true
    }

    /** The groups of ours [cast] shields from destruction, when it surely does nothing else ([ExpiringGrantWindow.groupShields]). */
    private fun castGroupShields(state: GameState, cast: CastSpell?): List<GroupFilter> {
        if (cast == null) return emptyList()
        val name = state.getEntity(cast.cardId)?.get<CardComponent>()?.name ?: return emptyList()
        val definition = intents.definition(name) ?: return emptyList()
        // Every mode chosen has to be a shield: one that isn't may be what the spell is cast for.
        val shields = castEffects(definition, cast).orEmpty().map(ExpiringGrantWindow::groupShields)
        return if (shields.any { it.isEmpty() }) emptyList() else shields.flatten()
    }

    /**
     * When a spell that only shields a group of ours is worth its card: one of them is threatened on
     * the stack or in a fight, or its conditional extra is live. Otherwise the shield expires unused.
     */
    private fun groupShieldVerdict(
        state: GameState,
        playerId: EntityId,
        intent: CardIntent,
        cast: CastSpell,
        shields: List<GroupFilter>,
    ): TimingVerdict {
        if (conditionalExtraIsLive(state, playerId, cast)) return TimingVerdict.Neutral
        val covered = ExpiringGrantWindow.coveredBy(state, playerId, shields, intents)
        return when {
            state.stack.isNotEmpty() -> responseWindowFor(state, playerId, intent, castTargets = covered)
            covered.any { ExpiringGrantWindow.inFightNow(state, it) } -> TimingVerdict.Neutral
            Patience.releasedOutright(state, state.projectedState, playerId) -> TimingVerdict.Neutral
            else -> TimingVerdict.NoWindow
        }
    }

    /**
     * Whether a conditional extra of [cast] would happen if it were cast now — Unbreakable Formation's
     * addendum, "if you cast this spell during your main phase, put a +1/+1 counter on each of those
     * creatures". Holding the spell for its shield would give that up, so the leaf decides instead.
     */
    private fun conditionalExtraIsLive(state: GameState, playerId: EntityId, cast: CastSpell): Boolean {
        val conditions = intents.predicates?.conditions ?: return false
        val name = state.getEntity(cast.cardId)?.get<CardComponent>()?.name ?: return false
        val definition = intents.definition(name) ?: return false
        val context = EffectContext(
            sourceId = cast.cardId, controllerId = playerId, targets = cast.targets, xValue = cast.xValue,
            // Asked as the spell it would be: "if you cast this spell" is true of it.
            castFromZone = state.zones.entries.firstOrNull { cast.cardId in it.value }?.key?.zoneType,
        )
        fun live(effect: Effect): Boolean = when (effect) {
            is CompositeEffect -> effect.effects.any(::live)
            // An unreadable condition earns nothing: the shield keeps its hold.
            else -> effect.asConditional()?.let { branch ->
                runCatching { conditions.evaluate(state, branch.condition, context) }.getOrDefault(false)
            } == true
        }
        return castEffects(definition, cast).orEmpty().any(::live)
    }

    /** Whether casting [cast] makes our spells uncounterable this turn (Autumn's Veil, Veil of Summer). */
    private fun castShieldsOurSpells(state: GameState, cast: CastSpell?): Boolean {
        if (cast == null) return false
        val name = state.getEntity(cast.cardId)?.get<CardComponent>()?.name ?: return false
        val definition = intents.definition(name) ?: return false
        return castEffects(definition, cast)?.any { effect ->
            EffectWalker.payoffLeaves(effect).any(ExpiringGrantWindow::shieldsFromCountersThisTurn)
        } == true
    }

    /**
     * Whether a counterspell on the stack is aimed at a spell of [playerId]'s — the window a
     * "spells you control can't be countered this turn" shield answers. Whether this shield stops
     * *that* counter (Autumn's Veil only stops blue and black ones) is the simulation's call.
     */
    private fun counterAimedAtOurSpell(state: GameState, playerId: EntityId): Boolean =
        counterAimedAt(state) { spellId -> state.getEntity(spellId)?.get<SpellOnStackComponent>()?.casterId == playerId }

    /** Whether a counterspell on the stack targets a spell [aimedAt] accepts. */
    private fun counterAimedAt(state: GameState, aimedAt: (EntityId) -> Boolean): Boolean = state.stack.any { stackId ->
        val container = state.getEntity(stackId) ?: return@any false
        IntentTag.COUNTERSPELL in (intents.forStackObject(container)?.tags ?: emptySet()) &&
            container.get<TargetsComponent>()?.targets.orEmpty().any { target ->
                val spellId = (target as? ChosenTarget.Spell)?.spellEntityId ?: return@any false
                aimedAt(spellId)
            }
    }

    private fun castCreatesTemporaryTrigger(state: GameState, cast: CastSpell?): Boolean {
        if (cast == null) return false
        val name = state.getEntity(cast.cardId)?.get<CardComponent>()?.name ?: return false
        val definition = intents.definition(name) ?: return false
        return castEffects(definition, cast)?.any(::createsTemporaryTrigger) == true
    }

    /** Whether [cost] spends only mana and untapped permanents — what the turn's cleanup takes back anyway. */
    private fun costsOnlyUntilCleanup(cost: AbilityCost): Boolean = when (cost) {
        AbilityCost.Free, AbilityCost.Tap -> true
        is AbilityCost.Atom -> cost.atom is CostAtom.Mana || cost.atom is CostAtom.TapPermanents
        is AbilityCost.Composite -> cost.costs.all(::costsOnlyUntilCleanup)
        else -> false
    }

    /**
     * Whether casting [cast] — a sorcery-speed draw or card-selection spell — spends mana nothing
     * else will: our postcombat main on an empty stack, with no instant-speed card in hand that the
     * mana could still be held up for. Under [drawWithIdleMana].
     *
     * The misplay (2026-10-11 logs, game 3 turns 1–13): Sleight of Hand held for seven turns, on
     * turn 11 with five untapped lands and nothing else to do. Its own board value is about zero —
     * a card found against a card spent — so on a tie the AI passes, and [cashCantripsInTheEndStep]'s
     * window is one a sorcery can never reach. Our last main phase is that window's sorcery-speed
     * twin: the mana empties at the end of the turn whatever we do.
     *
     * "Nothing else will" has a second half this cannot see, which is the rest of the candidates:
     * the bonus is [TimingVerdict.Adjust.onlyWhenIdle], so `Strategist` drops it whenever another
     * action beats passing on its own — a threat, or a land drop, goes first.
     */
    private fun idleDrawWindow(
        state: GameState,
        playerId: EntityId,
        intent: CardIntent,
        cast: CastSpell?,
    ): Boolean {
        if (cast == null) return false
        if (!intent.tags.all { it in CARD_FLOW_TAGS }) return false
        // A scry beside an unread payoff (a bounce, a discard) is a rider, not the spell's purpose.
        if ((intent.tags - IntentTag.CARD_SELECTION).isEmpty() && !intent.selectsIntoHand) return false
        val card = state.getEntity(cast.cardId)?.get<CardComponent>() ?: return false
        if (card.typeLine.isPermanent) return false
        if (intents.definition(card.name)?.script?.spellEffect?.let(::createsTemporaryTrigger) == true) return false
        if (intent.wishFilters.isNotEmpty() && !holdsWishableCard(state, playerId, intent)) return false
        if (failsItsOwnCondition(state, playerId, cast.cardId, cast)) return false
        return state.isActiveTurnFor(playerId) && state.step == Step.POSTCOMBAT_MAIN &&
            state.stack.isEmpty() && !holdsInstantSpeedCard(state, playerId)
    }

    /**
     * Whether [cycle] trades a land we no longer need and a spell that would do nothing for a fresh
     * card — Edge of Autumn's "Cycling—Sacrifice a land" on seven or more lands, where its spell half is
     * already switched off ([failsItsOwnCondition]). The leaf prices the dead spell as a live card and the
     * spare land as a permanent lost, so it passes forever with the dead card in hand; our last main
     * phase is the window, as in [idleDrawWindow]. Under [drawWithIdleMana].
     */
    fun cycleVerdict(state: GameState, playerId: EntityId, cycle: CycleCard): TimingVerdict {
        val sacrificed = cycle.costPayment?.sacrificedPermanents.orEmpty()
        val projected = state.projectedState
        if (!drawWithIdleMana || sacrificed.isEmpty()) return TimingVerdict.Neutral
        if (!state.isActiveTurnFor(playerId) || state.step != Step.POSTCOMBAT_MAIN || state.stack.isNotEmpty()) {
            return TimingVerdict.Neutral
        }
        val lands = projected.getBattlefieldControlledBy(playerId).filter { projected.hasType(it, "LAND") }
        if (!lands.containsAll(sacrificed) || lands.size - sacrificed.size < LANDS_ENOUGH) return TimingVerdict.Neutral
        if (!failsItsOwnCondition(state, playerId, cycle.cardId)) return TimingVerdict.Neutral
        return TimingVerdict.Adjust(SPARE_LAND_WINDOW, reason = "cycle a dead card for a spare land", onlyWhenIdle = true)
    }

    /**
     * Whether the whole effect of spell card [cardId] hangs on a condition that is false right now —
     * Edge of Autumn's "if you control four or fewer lands, search your library …" on eight lands. The cast would do
     * nothing, which the leaf prices as the tie [idleDrawWindow]'s nudge is there to break.
     */
    private fun failsItsOwnCondition(state: GameState, playerId: EntityId, cardId: EntityId, cast: CastSpell? = null): Boolean {
        val cardName = state.getEntity(cardId)?.get<CardComponent>()?.name ?: return false
        val gated = intents.definition(cardName)?.script?.spellEffect as? GatedEffect ?: return false
        val gate = gated.gate as? Gate.WhenCondition ?: return false
        val conditions = intents.predicates?.conditions ?: return false
        if (gated.otherwise != null) return false
        val context = EffectContext(
            sourceId = cardId, controllerId = playerId, targets = cast?.targets.orEmpty(), xValue = cast?.xValue
        )
        // An unreadable condition is "it might hold", as in [DeadSearch].
        return !runCatching { conditions.evaluate(state, gate.condition, context) }.getOrDefault(true)
    }

    /**
     * Whether casting [cast] — a spell whose whole payoff is a this-turn impulse ([IntentTag.IMPULSE]:
     * "exile the top three cards of your library. Until end of turn, you may play those cards") —
     * comes in a main phase of ours with mana left over to play what it exiles. Under [drawWithIdleMana].
     *
     * The impulse's own board value is about nothing — a card spent, cards in exile the evaluator
     * does not count as held, since they evaporate at cleanup — so on a tie the AI passed with Act on
     * Impulse and six lands untapped. The cards are only worth what the turn's mana can still play
     * of them, so the window wants mana beyond the impulse's own cost, and no instant-speed card in
     * hand that mana could be held up for. Its bonus ([IDLE_IMPULSE_WINDOW]) repays the card the
     * evaluator sees spent as well as tipping the tie, and is [TimingVerdict.Adjust.onlyWhenIdle]
     * like [idleDrawWindow]'s, so it only ever decides between the impulse and passing: a threat or
     * a land drop still goes first. Unlike a draw it earns no
     * end-step window: cast into an opponent's end step, the cards are gone before we can use them.
     */
    private fun idleImpulseWindow(
        state: GameState,
        playerId: EntityId,
        intent: CardIntent,
        cast: CastSpell?,
    ): Boolean {
        if (cast == null || !isImpulseOnly(intent.tags)) return false
        if (!state.isActiveTurnFor(playerId) || state.step !in MAIN_STEPS || state.stack.isNotEmpty()) return false
        if (holdsInstantSpeedCard(state, playerId, except = cast.cardId)) return false
        val card = state.getEntity(cast.cardId)?.get<CardComponent>() ?: return false
        if (card.typeLine.isPermanent) return false
        val mana = intents.availableMana(state, playerId) ?: return false
        return mana > intents.asCast(card, cast).manaValue
    }

    /** Whether [tags] say the whole payoff is a this-turn impulse — a scry beside it is a rider. */
    private fun isImpulseOnly(tags: Set<IntentTag>): Boolean =
        IntentTag.IMPULSE in tags && tags.all { it == IntentTag.IMPULSE || it == IntentTag.CARD_SELECTION }

    /**
     * Whether a wish has anything to take: our sideboard holds a card one of its gathers matches.
     *
     * The leaf prices a wish as a card spent and a card gained — the same tie as a cantrip, which is
     * why it earns [idleDrawWindow]'s nudge at all (2026-10-14, Reality Fracture draft: Extrapolate
     * the Impossible held all game with two Vraskas, a Jace and an Edgar outside the game). A wish
     * into a sideboard with nothing it can take is a card thrown away, and the nudge must not
     * outvote that. Reading the sideboard is honest: it is our own, and we know what is in it. An
     * unreadable filter is "it might match", as in [DeadSearch].
     */
    private fun holdsWishableCard(state: GameState, playerId: EntityId, intent: CardIntent): Boolean {
        val sideboard = state.getZone(playerId, Zone.SIDEBOARD)
        if (sideboard.isEmpty()) return false
        val predicates = intents.predicates ?: return true
        val context = PredicateContext(controllerId = playerId)
        val projected = state.projectedState
        return intent.wishFilters.any { filter ->
            sideboard.any { cardId ->
                runCatching { predicates.matches(state, projected, cardId, filter, context) }.getOrDefault(true)
            }
        }
    }

    /**
     * Whether [cardName] only ends the turn (Time Stop, Discontinuity) and an opponent's creatures
     * are attacking us right now, blockers in and no damage dealt yet: ending the turn takes them out
     * of combat, a fog with nothing on the stack. The counterspell's empty-stack refusal stops short
     * of this one window; what the fog is worth is the simulation's call.
     */
    private fun endsAnAttackOnUs(state: GameState, playerId: EntityId, cardName: String?): Boolean {
        if (cardName == null) return false
        if (state.isActiveTurnFor(playerId)) return false
        if (state.step != Step.DECLARE_ATTACKERS && state.step != Step.DECLARE_BLOCKERS) return false
        val definition = intents.definition(cardName) ?: return false
        if (!CardIntentAnalyzer.spellOnlyEndsTheTurn(definition)) return false
        return state.projectedState.getBattlefieldControlledBy(state.activePlayerId ?: return false)
            .any { state.getEntity(it)?.has<AttackingComponent>() == true }
    }

    /** Whether our hand holds an instant-speed card — something mana left untapped can still buy. */
    private fun holdsInstantSpeedCard(state: GameState, playerId: EntityId, except: EntityId? = null): Boolean =
        state.getZone(playerId, Zone.HAND).any { id ->
            if (id == except) return@any false
            val name = state.getEntity(id)?.get<CardComponent>()?.name ?: return@any false
            intents.forName(name)?.speed == Speed.INSTANT
        }

    /** The window half — "is this the moment?", which only an instant-speed card can get wrong. */
    private fun windowVerdictFor(
        state: GameState,
        playerId: EntityId,
        intent: CardIntent,
        cast: CastSpell?,
        leaf: GameState? = null,
        cardName: String? = null,
    ): TimingVerdict {
        // The one sorcery-speed exception: a draw spell in our last main phase, where the mana is
        // otherwise about to empty unused. See [idleDrawWindow].
        if (drawWithIdleMana && intent.speed == Speed.SORCERY && idleDrawWindow(state, playerId, intent, cast)) {
            return TimingVerdict.Adjust(END_STEP_WINDOW, reason = "draw with idle mana", onlyWhenIdle = true)
        }
        if (drawWithIdleMana && idleImpulseWindow(state, playerId, intent, cast)) {
            return TimingVerdict.Adjust(IDLE_IMPULSE_WINDOW, reason = "impulse with mana to play off it", onlyWhenIdle = true)
        }
        if (intent.speed != Speed.INSTANT) return TimingVerdict.Neutral
        // An instant-speed impulse off our turn exiles cards that must be played before cleanup,
        // with our sorcery-speed cards and land drop out of reach until then: cards thrown away.
        if (drawWithIdleMana && isImpulseOnly(intent.tags) && !state.isActiveTurnFor(playerId) && state.stack.isEmpty()) {
            return TimingVerdict.NoWindow
        }

        val stackHasSomething = state.stack.isNotEmpty()
        val groupShields = if (refuseUnspendableGrants && IntentTag.PROTECTION in intent.tags) {
            castGroupShields(state, cast)
        } else {
            emptyList()
        }
        // What the shield would save, whatever its type: Heroic Intervention answers a planeswalker's removal.
        val covered = if (stackHasSomething && groupShields.isNotEmpty()) {
            ExpiringGrantWindow.coveredBy(state, playerId, groupShields, intents)
        } else {
            emptySet()
        }

        return when {
            // A pure player shield (Gilded Light) is spent only on something targeting us.
            // Creature removal and combat alone give it no work to do.
            refuseUnspendableGrants && cast != null && IntentTag.PROTECTION in intent.tags &&
                cardName?.let { intents.definition(it)?.script?.spellEffect }
                    ?.let(ExpiringGrantWindow::shieldsPlayerThisTurn) == true -> {
                val targeted = state.stack.any { id ->
                    state.getEntity(id)?.get<TargetsComponent>()?.targets.orEmpty()
                        .any { it is ChosenTarget.Player && it.playerId == playerId }
                }
                if (targeted) TimingVerdict.Neutral else TimingVerdict.NoWindow
            }

            // A counterspell with nothing to counter is not a play, it is a discard.
            IntentTag.COUNTERSPELL in intent.tags && !stackHasSomething &&
                !endsAnAttackOnUs(state, playerId, cardName) -> TimingVerdict.NoWindow

            // A pump wears off at cleanup, so it is worth casting only when something will use it
            // before then: a fight in combat, or a spell on the stack it can save the creature
            // from — which is [responseWindowFor]'s question, not "is the stack non-empty".
            // Anywhere else — our own main phase, and specifically the opponent's end step, where
            // the old blanket `passScore - 1.5` discount actively *encouraged* dumping it — it buys
            // nothing at all.
            //
            // "Something will use it" is about the *target*, not the step. Once the fight is set, a
            // pump on a creature that is not in it has no combat to spend the stats in, whatever
            // step it is cast in — Acrobatic Leap on a Market Gnome in our own declare-blockers
            // step, with only the Guardian attacking. So that shape gets the same reading as any
            // window outside combat: only a spell on the stack can still make it worth a card.
            //
            // [holdUnusablePumps] widens the branch to an untargeted team pump (Rabbit Response),
            // whose whole team sits the fight out when no creature of ours is in it. It also moves
            // a trick out of our own beginning-of-combat step: we get priority again once attackers
            // are declared, and a pump spent before then is one the attack may not use at all.
            IntentTag.COMBAT_TRICK in intent.tags || (holdUnusablePumps && intent.expiringGroupPump) -> when {
                (refuseUnspendableGrants || holdUnusablePumps) && cast != null &&
                    trickTargetSitsOutTheFight(state, playerId, cast, intent) ->
                    responseWindowFor(state, playerId, intent, castTargets = covered)
                holdUnusablePumps && state.isActiveTurnFor(playerId) && state.step == Step.BEGIN_COMBAT ->
                    responseWindowFor(state, playerId, intent, castTargets = covered)
                state.step in combatWindow -> TimingVerdict.Adjust(COMBAT_WINDOW)
                else -> responseWindowFor(state, playerId, intent, castTargets = covered)
            }

            // "Until end of turn, target creature gains 'when this creature dies, return it to its
            // owner's hand'" (Verdant Rebirth, Feign Death): protection spent only if the creature
            // dies this turn. On an empty stack outside a fight nothing can kill it before cleanup,
            // so the grant is thrown away — and a cantrip's draw would otherwise pay for casting it
            // there. Held for the removal it answers ([responseWindowFor]) or the fight its target
            // is in; Patience's releases still let it go as a plain cantrip in a long game.
            // Indestructible until end of turn is the same protection (Renegade's Getaway, whose
            // Servo is the rider the cantrip's draw is here).
            refuseUnspendableGrants && IntentTag.PROTECTION in intent.tags && castProtectsUntilCleanup(state, cast) -> when {
                // "Spells you control can't be countered this turn" cast into a counterspell aimed at
                // ours: the simulation sees our spell resolve where it would have been countered.
                stackHasSomething && castShieldsOurSpells(state, cast) && counterAimedAtOurSpell(state, playerId) ->
                    TimingVerdict.Neutral
                stackHasSomething -> responseWindowFor(state, playerId, intent, castTargets = castPermanentTargets(cast))
                cast!!.targets.any { (it as? ChosenTarget.Permanent)?.entityId?.let { id -> ExpiringGrantWindow.inFightNow(state, id) } == true } ->
                    TimingVerdict.Neutral
                Patience.releasedOutright(state, state.projectedState, playerId) -> TimingVerdict.Neutral
                else -> TimingVerdict.NoWindow
            }

            // "Creatures you control gain indestructible until end of turn" (Unbreakable Formation): the
            // same protection over a group, held for a threat to any of them.
            groupShields.isNotEmpty() -> groupShieldVerdict(state, playerId, intent, cast!!, groupShields)

            // A permanent with flash, deployed where the ambush window is still ahead of us.
            //
            // This is the one branch that returns a verdict on the *wrong* window rather than a
            // bonus on the right one, and [AmbushWindow] carries the argument for why the removal
            // branch below does not transfer: a bonus three steps later cannot correct a decision
            // made now, and unlike "hold the removal" the claim here is provable.
            //
            // It sits **above** the removal branch on purpose, and the reason is a bug it has to
            // route around. `hitsAnotherPermanent` reads "does this take someone else's permanent
            // off the battlefield" off the effect target alone, which for a bound target carries no
            // filter and falls through to true — so Restoration Angel, whose ETB blinks a creature
            // *we control*, is tagged `REMOVAL, EXILE_REMOVAL`. Below the removal branch this
            // branch would be unreachable for the exact card it was written for.
            //
            // Ceding to it costs nothing, because [AmbushWindow]'s own guard is strictly the more
            // precise of the two: it asks the same question *and* which side of the table the
            // targeting points at. A flash creature that really does answer their board fails that
            // guard, this branch's condition goes false, and the removal branch below picks it up
            // unchanged. Nothing without flash reaches here at all.
            holdFlashPermanentsForAmbush && AmbushWindow.holds(
                state, playerId, intent,
                readArrival = holdInstantSpeedDeploys,
                cast = cast,
                intents = intents,
            ) -> TimingVerdict.NoWindow

            // The same hold for an instant whose whole payoff is the body or walker it leaves
            // behind. Its own guard declines anything that draws, removes, pumps or counters, so it
            // takes nothing from the branches below.
            holdInstantSpeedDeploys && cast != null &&
                AmbushWindow.holdsInstantDeploy(state, leaf, playerId, intent, cast, intents) ->
                TimingVerdict.NoWindow

            // Instant-speed removal: reward the windows that are strictly better than now, and
            // charge nothing for casting it early.
            //
            // The symmetric *window* penalty — "hold it, our own main phase is the wrong time" — is
            // what the plan proposed, and it was built, measured and removed. Holding removal is a
            // preference between two futures, not a provable loss, and a constant cannot price one:
            // the one large enough to change behaviour was large enough to veto casting the removal
            // at all, which is the exact blindness this phase exists to fix.
            //
            // What survives that verdict is [RemovalPatience], and the difference is what it
            // charges *for*. Not the window — the **target**, by how far it falls short of a fair
            // trade, so a 1/1 is charged and the artifact the Disenchant is aimed at is not charged
            // at all. It is applied outside this `when`, to sorcery-speed removal too.
            intent.tags.any { it in REMOVAL_TAGS } -> when {
                stackHasSomething -> TimingVerdict.Adjust(RESPONSE_WINDOW)
                isOpponentEndStep(state, playerId) -> TimingVerdict.Adjust(END_STEP_WINDOW)

                else -> TimingVerdict.Neutral
            }

            // The same end-step window, for the other card that is strictly better cast there.
            //
            // A cantrip's own board value is about zero — a card drawn against a card spent — so on
            // a tie the AI passes, and it passed *every* window, right through to cleanup, where the
            // mana it was saving evaporates. Casting at the opponent's end step costs nothing this
            // spell was going to use and buys a turn of extra information about what to keep.
            //
            // Phase 6 used to get this for free from `Strategist`'s blanket `passScore - 1.5` at the
            // end step, and correctly switched it off for every agent with card knowledge: the same
            // constant also paid for dumping a pump that expires in cleanup. That is `instants-06`,
            // and it stays answered — an expiring pump is [IntentTag.COMBAT_TRICK] and is caught by
            // the branch above this one, whatever else it draws. What is restored here is only the
            // half of the old constant that was right, which is why this is a window on a tag rather
            // than a discount on a step.
            //
            // No symmetric penalty for casting a cantrip in our own main phase, for the reason the
            // removal branch gives at length: rewarding the better window is a comparison, and
            // charging the worse one is a preference a constant cannot price.
            cashCantripsInTheEndStep && IntentTag.DRAW in intent.tags &&
                !castCreatesTemporaryTrigger(state, cast) &&
                isOpponentEndStep(state, playerId) -> TimingVerdict.Adjust(END_STEP_WINDOW)

            else -> TimingVerdict.Neutral
        }
    }

    /**
     * Whether [cast] pumps only creatures of ours that the fight has already left out — the
     * combat-trick half of [AiProfile.refuseUnspendableGrants][com.wingedsheep.ai.engine.AiProfile.refuseUnspendableGrants].
     *
     * "Already left out" is read off the declarations, so it is only ever true once they are in:
     * on our turn once attackers are declared (we only get priority in that step afterwards), on
     * theirs once blockers are. Before that a creature not yet in combat can still be put in it,
     * and the window is the ordinary one. From the combat damage step on, the damage is dealt
     * before anyone gets priority (CR 510.2–510.3), so no creature is still in a fight a pump can
     * change.
     *
     * Every target must be one of ours, untapped and out of combat. An opposing target, a tapped
     * one (an "untap it" rider is a lasting payoff), or a target that is attacking or blocking
     * keeps the ordinary window — this only fires where the trick provably buys nothing.
     *
     * An untargeted team pump ([CardIntent.expiringGroupPump], under [holdUnusablePumps]) names no
     * targets; it sits the fight out when none of our creatures is attacking or blocking — Rabbit
     * Response cast in our declare-attackers step after we declared no attack (2026-10-10 logs,
     * game 1 turn 13).
     */
    private fun trickTargetSitsOutTheFight(
        state: GameState,
        playerId: EntityId,
        cast: CastSpell,
        intent: CardIntent,
    ): Boolean {
        val fightSet = if (state.isActiveTurnFor(playerId)) {
            state.step in ATTACKERS_DECLARED_STEPS
        } else {
            state.step in BLOCKERS_DECLARED_STEPS
        }
        if (!fightSet) return false
        val damageDealt = state.step == Step.COMBAT_DAMAGE || state.step == Step.END_COMBAT

        val projected = state.projectedState
        if (cast.targets.isEmpty() && holdUnusablePumps && intent.expiringGroupPump) {
            return damageDealt || projected.getBattlefieldControlledBy(playerId).none { id ->
                val entity = state.getEntity(id)
                projected.isCreature(id) && entity != null &&
                    (entity.has<AttackingComponent>() || entity.has<BlockingComponent>())
            }
        }
        if (!refuseUnspendableGrants) return false
        val targets = cast.targets.map { (it as? ChosenTarget.Permanent)?.entityId ?: return false }
        if (targets.isEmpty()) return false
        return targets.all { id ->
            val entity = state.getEntity(id) ?: return false
            projected.getController(id) == playerId &&
                !entity.has<TappedComponent>() &&
                (damageDealt || (!entity.has<AttackingComponent>() && !entity.has<BlockingComponent>()))
        }
    }

    /**
     * [intent] as fast as the cast in hand actually is. A sorcery-speed card offered outside our own
     * main phase on an empty stack can only be there through a flash grant — "you may cast spells
     * this turn as though they had flash" (Borne Upon a Wind), "the next sorcery spell you cast this
     * turn can be cast as though it had flash" (Quicken) — and is then timed as the instant it is
     * being cast as: a Divination flashed in at the opponent's end step earns the cantrip's end-step
     * window rather than tying with passing.
     */
    private fun castSpeedIntent(state: GameState, playerId: EntityId, intent: CardIntent, cast: CastSpell?): CardIntent {
        if (cast == null || intent.speed != Speed.SORCERY) return intent
        val sorceryTiming = state.activePlayerId == playerId && state.stack.isEmpty() &&
            (state.step == Step.PRECOMBAT_MAIN || state.step == Step.POSTCOMBAT_MAIN)
        return if (sorceryTiming) intent else intent.copy(speed = Speed.INSTANT)
    }

    private fun votePending(state: GameState): Boolean = state.stack.any { id ->
        val obj = state.getEntity(id) ?: return@any false
        val effect = obj.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>()?.effect
            ?: obj.get<com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent>()?.effect
            ?: obj.get<com.wingedsheep.engine.state.components.stack.AbilityOnStackComponent>()?.effect
            ?: obj.get<CardComponent>()?.name?.let(intents::definition)?.script?.spellEffect
            ?: return@any false
        EffectWalker.payoffLeaves(effect).any { it is com.wingedsheep.sdk.scripting.effects.VoteEffect }
    }

    /** The last window before our own turn — the deadline every "hold it" argument runs out at. */
    private fun isOpponentEndStep(state: GameState, playerId: EntityId): Boolean =
        state.activePlayerId != playerId && state.step == Step.END

    /**
     * What a spell already on the stack is worth to a pump — the "last chance" window.
     *
     * A stack object is not by itself a reason to cast a trick. The bonus was flat for any
     * non-empty stack, which paid the AI to answer a Murder with Giant Growth (a 5/5 is destroyed
     * exactly as fast as a 2/2) and to pump a 6/4 that was already walking off a Bolt. Both are
     * `lastchance` puzzles, and both are the *same* mistake: reading "there is a deadline" as "this
     * card meets it".
     *
     * So the window has to be earned. It is real when something on the stack would kill a creature
     * we control **by size** — damage, or -N/-N — and the extra toughness carries it out of range.
     * That is one comparison, and it separates the three positions the suite pairs: Bolt on a 2/2
     * (dying, +3/+3 saves it → window), Bolt on a 6/4 (not dying → nothing to buy), Murder on
     * anything (no reach, so no amount of toughness answers it).
     *
     * **Silence is not a veto.** [TimingVerdict.NoWindow] floors the candidate below passing, which
     * is only honest where "does nothing" is structurally certain, so a stack object this policy
     * cannot read — an unknown card, or a fight, whose reach is the other creature's power and not
     * a property of the card — keeps the old bonus rather than earning a veto. Which makes it
     * load-bearing that [IntentCatalog.forStackObject] reads *abilities* too, since a trigger on the
     * stack is the commonest stack object there is.
     */
    private fun responseWindowFor(
        state: GameState,
        playerId: EntityId,
        pump: CardIntent,
        castTargets: Set<EntityId> = emptySet(),
    ): TimingVerdict {
        val projected = state.projectedState
        var unreadable = false
        // A trick that also protects (hexproof, indestructible, regeneration, a dies-and-returns
        // grant) can answer removal toughness is no defence against. Whether it answers *this* one
        // (indestructible doesn't stop exile) is the simulation's call: no bonus, but no veto.
        var protectable = false

        for (stackId in state.stack) {
            val container = state.getEntity(stackId) ?: continue
            val threat = intents.forStackObject(container)
            if (threat == null || IntentTag.FIGHT in threat.tags) {
                unreadable = true
                continue
            }

            // A sweeper names no targets; everything we control is under it.
            val victims = if (IntentTag.SWEEPER in threat.tags) {
                projected.getBattlefieldControlledBy(playerId)
            } else {
                container.get<TargetsComponent>()?.targets.orEmpty()
                    .mapNotNull { (it as? ChosenTarget.Permanent)?.entityId }
                    .filter { projected.getController(it) == playerId }
            }

            // Null reach on a card we *did* read is destruction, exile or bounce — toughness is no
            // defence against any of them — or a dynamic amount (X burn, a -X/-X) whose size the
            // static reading cannot bound; see [CardIntent.removalReach]. No pump is priced against
            // either — but a trick that also protects may still answer one ([protectable]).
            val reach = threat.removalReach
            val protects = IntentTag.PROTECTION in pump.tags && threat.tags.any { it in REMOVAL_TAGS }
            if (reach == null) {
                // A creature of ours — or, when the cast names its permanent, that permanent whatever
                // its type: indestructible on an artifact (Renegade's Getaway) answers a Shatter on
                // it, while a creature-only trick still has nothing to save there.
                if (protects && victims.any { projected.isCreature(it) || it in castTargets }) protectable = true
                continue
            }
            if (victims.any { savedByPump(state, projected, it, reach, threat.removalReachIsDamage, pump) }) {
                return TimingVerdict.Adjust(RESPONSE_WINDOW)
            }
            // Burn that kills a creature its pump can't lift out of range (or a pump-less
            // protection grant, Withstand Death against a Shock) may still be answered by the grant.
            if (protects && victims.any { dyingTo(state, projected, it, reach, threat.removalReachIsDamage) }) protectable = true
        }

        return when {
            unreadable -> TimingVerdict.Adjust(RESPONSE_WINDOW)
            protectable -> TimingVerdict.Neutral
            else -> TimingVerdict.NoWindow
        }
    }

    /**
     * Whether [creature] is dying to [reach] damage (or -N/-N, when not [reachIsDamage]) and [pump] is enough to change that.
     *
     * Both halves are load-bearing: a creature already out of range buys nothing (there is nothing
     * to save), and neither does one the pump cannot lift out of range (a +1/+0 trick against three
     * damage). Damage already marked counts, because that is what the state-based action will
     * compare against (CR 704.5g).
     */
    private fun savedByPump(
        state: GameState,
        projected: ProjectedState,
        creature: EntityId,
        reach: Int,
        reachIsDamage: Boolean,
        pump: CardIntent,
    ): Boolean {
        val remaining = remainingToughness(state, projected, creature, reachIsDamage) ?: return false
        // A base P/T change replaces the creature's base toughness and keeps its counters and
        // modifiers (Perfected Theory's 4/5 on a 2/2 is three more toughness, on a 6/6 one less).
        val reset = pump.setToughness?.let { set -> projected.getBaseToughness(creature)?.let { remaining - it + set } }
        return remaining <= reach && maxOf(remaining + pump.pumpToughness, reset ?: Int.MIN_VALUE) > reach
    }

    /** Whether [creature] dies to [reach] damage or -N/-N — damage already marked counts (CR 704.5g). */
    private fun dyingTo(state: GameState, projected: ProjectedState, creature: EntityId, reach: Int, reachIsDamage: Boolean): Boolean =
        remainingToughness(state, projected, creature, reachIsDamage)?.let { it <= reach } == true

    private fun remainingToughness(
        state: GameState,
        projected: ProjectedState,
        creature: EntityId,
        againstDamage: Boolean,
    ): Int? {
        if (!projected.isCreature(creature)) return null
        val toughness = projected.getToughness(creature) ?: return null
        // Absorb takes its points off the hit, so dying takes that much more damage; -N/-N ignores it.
        val absorbed = if (againstDamage) AbsorbInstances.total(state, projected, creature) else 0
        return toughness - (state.getEntity(creature)?.get<DamageComponent>()?.amount ?: 0) + absorbed
    }

    /**
     * The steps where a combat trick is worth its bonus.
     *
     * [COMBAT_STEPS] is the historical answer and it is one window too wide: it pays the trick in
     * `BEGIN_COMBAT` and `DECLARE_ATTACKERS`, both of which are *before* blocks. Spending a trick
     * there is worse than spending it late for a reason no board evaluation can see — it hands the
     * defender the information. A 2/2 that would have gone unblocked gets chump-blocked once it is
     * visibly a 5/5, and the pump that was exactly lethal buys nothing.
     *
     * [BLOCKS_IN_STEPS] is the constant matching [COMBAT_WINDOW]'s own comment. Every step in it is
     * one where blocks are already declared, whichever side we are on: on our turn we only receive
     * priority in `DECLARE_BLOCKERS` after the defender has declared, and on theirs we are the one
     * who just declared. Before that a trick falls through to [responseWindowFor], which pays it
     * only for something on the stack it can actually answer — so "hold it until blocks are in"
     * costs the AI no legitimate response.
     */
    private val combatWindow: Set<Step> get() = if (tricksWaitForBlocks) BLOCKS_IN_STEPS else COMBAT_STEPS

    private companion object {
        /** Blockers are in; a trick decides the fight. */
        const val COMBAT_WINDOW = 1.0

        /** Something on the stack this card can actually answer — see [responseWindowFor]. */
        const val RESPONSE_WINDOW = 1.0

        /**
         * Their end step: the last moment holding it is still free. Replaces the blanket
         * `passScore - 1.5`, but only for the cards that actually want the window.
         */
        const val END_STEP_WINDOW = 1.5

        /**
         * [idleImpulseWindow]'s bonus: the card the evaluator sees an impulse spend (its exiled cards
         * are not counted as held, since they evaporate at cleanup — about 1.5 on its scale, measured
         * on `ThisTurnImpulseReadingAiTest`'s position) plus [END_STEP_WINDOW]'s tie-break. Idle-only,
         * so it never outbids another play.
         */
        const val IDLE_IMPULSE_WINDOW = 3.0

        /**
         * What cycling a dead card for a spare land is worth past the leaf ([cycleVerdict]): it repays the
         * land the board count loses (about 2.3 with eight lands) and tips the tie.
         */
        const val SPARE_LAND_WINDOW = 3.0

        /** Lands past which another one is nearly worthless — where the evaluator's land curve flattens. */
        const val LANDS_ENOUGH = 6

        /**
         * The reward for an [IntentTag.CAST_BAN] cast where it denies an opponent a whole turn
         * ([CastBanWindow]). Sized like [END_STEP_WINDOW]: both name the window a card is strictly
         * better spent in, which the board score is blind to.
         */
        const val CAST_BAN_WINDOW = 1.5

        /**
         * The reward for an [IntentTag.FORCED_ATTACK] cast on the opponent's turn before they attack
         * ([ForcedAttackWindow]) — sized like [CAST_BAN_WINDOW], for the same reason.
         */
        const val FORCED_ATTACK_WINDOW = 1.5

        val COMBAT_STEPS = setOf(
            Step.BEGIN_COMBAT, Step.DECLARE_ATTACKERS, Step.DECLARE_BLOCKERS,
            Step.FIRST_STRIKE_COMBAT_DAMAGE, Step.COMBAT_DAMAGE,
        )

        /** [COMBAT_STEPS] minus the two windows that come before blocks are declared. */
        val BLOCKS_IN_STEPS = setOf(
            Step.DECLARE_BLOCKERS, Step.FIRST_STRIKE_COMBAT_DAMAGE, Step.COMBAT_DAMAGE,
        )

        val REMOVAL_TAGS = setOf(IntentTag.REMOVAL, IntentTag.EXILE_REMOVAL, IntentTag.SWEEPER)

        /** Tags of a spell whose whole payoff is card flow — cards into hand, or a scry — see [idleDrawWindow]. */
        val CARD_FLOW_TAGS = setOf(IntentTag.DRAW, IntentTag.TUTOR, IntentTag.CARD_SELECTION)

        /** Our two main phases — where a this-turn impulse's cards can still be played, lands and all. */
        val MAIN_STEPS = setOf(Step.PRECOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

        /** What [drawActivationVerdict] cashes at the opponent's end step: a draw, or a look at the top (scry, surveil). */
        val ACTIVATION_FLOW_TAGS = setOf(IntentTag.DRAW, IntentTag.CARD_SELECTION)

        /** Our turn, attackers already declared — see [trickTargetSitsOutTheFight]. */
        val ATTACKERS_DECLARED_STEPS = setOf(
            Step.DECLARE_ATTACKERS, Step.DECLARE_BLOCKERS, Step.FIRST_STRIKE_COMBAT_DAMAGE,
            Step.COMBAT_DAMAGE, Step.END_COMBAT,
        )

        /** Their turn, blockers already declared — see [trickTargetSitsOutTheFight]. */
        val BLOCKERS_DECLARED_STEPS = setOf(
            Step.DECLARE_BLOCKERS, Step.FIRST_STRIKE_COMBAT_DAMAGE, Step.COMBAT_DAMAGE, Step.END_COMBAT,
        )
    }
}

/** What [HoldPolicy] makes of casting a particular card in a particular window. */
sealed interface TimingVerdict {
    /** Timing says nothing here; the board score stands as it is. */
    data object Neutral : TimingVerdict

    /**
     * A nudge in the board score's own units.
     *
     * [reason] is for the local testing mode's decision panel and nothing else: a candidate the AI
     * passed over despite a strong board score is only explicable if the panel can name which half
     * of the policy moved it. Null means the window half, which is what an `Adjust` used to be.
     */
    data class Adjust(
        val delta: Double,
        val reason: String? = null,
        /**
         * The nudge is for spending mana that would otherwise go unused, so `Strategist` counts it
         * only when no other candidate beats passing without one. See `HoldPolicy.idleDrawWindow`.
         */
        val onlyWhenIdle: Boolean = false,
    ) : TimingVerdict

    /**
     * The card **cannot accomplish anything** in this window — a counterspell with an empty stack,
     * a pump that will wear off before any combat.
     *
     * This is a floor, not a penalty, and the difference matters. A penalty is a constant racing an
     * unbounded number, and it loses: `ThreatAssessment` reads a Giant Growth's +3/+3 as a
     * permanently faster clock and pays about 10 points for it, so no defensible literal could
     * outvote it. A verdict says the thing worth saying instead — *whatever the simulation reports,
     * this is not better than passing* — and the Strategist scores it just below the pass score.
     * Reserved for cases where "does nothing" is structurally certain, never for a preference.
     */
    data object NoWindow : TimingVerdict
}
