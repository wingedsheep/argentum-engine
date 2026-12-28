package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.engine.handlers.effects.composite.asConditional
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.AttackTax
import com.wingedsheep.sdk.scripting.BlockTax
import com.wingedsheep.sdk.scripting.GraveyardPlayRule
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.RemoveKeywordStatic
import com.wingedsheep.sdk.scripting.effects.GiveControlToTargetPlayerEffect
import com.wingedsheep.sdk.scripting.effects.GrantPlayerProtectionEffect
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.effects.GrantFlashbackEffect
import com.wingedsheep.sdk.scripting.effects.GrantSpellsCantBeCounteredEffect
import com.wingedsheep.ai.engine.CombatMath
import com.wingedsheep.ai.engine.evaluation.CardAdvantage
import com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.SummoningSicknessRules
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockedComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.CreaturesDamagedBySourceAreDoomed
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.effects.AnimateLandEffect
import com.wingedsheep.sdk.scripting.effects.CantBeRegeneratedEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.BecomeCreatureEffect
import com.wingedsheep.sdk.scripting.effects.CantAttackEffect
import com.wingedsheep.sdk.scripting.effects.CantBlockEffect
import com.wingedsheep.sdk.scripting.effects.CantAttackGroupEffect
import com.wingedsheep.sdk.scripting.effects.CantCastSpellsEffect
import com.wingedsheep.sdk.scripting.effects.MarkMustAttackEffect
import com.wingedsheep.sdk.scripting.effects.MarkMustBlockEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.MarkExileOnDeathEffect
import com.wingedsheep.sdk.scripting.effects.RollDiceEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect
import com.wingedsheep.sdk.scripting.effects.MustAttackWindow
import com.wingedsheep.sdk.scripting.effects.CantBeBlockedGroupEffect
import com.wingedsheep.sdk.scripting.effects.CantBlockGroupEffect
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.CombatDeclaration
import com.wingedsheep.sdk.scripting.effects.ControlCombatDeclarationsEffect
import com.wingedsheep.sdk.scripting.effects.MustBlockGroupEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.LearnEffect
import com.wingedsheep.sdk.scripting.effects.ChangeColorEffect
import com.wingedsheep.sdk.scripting.effects.ChangeGroupColorEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.effects.ChooseOptionEffect
import com.wingedsheep.sdk.scripting.effects.EachPermanentBecomesCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.CreateGlobalTriggeredAbilityEffect
import com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.GainControlEffect
import com.wingedsheep.sdk.scripting.effects.FightEffect
import com.wingedsheep.sdk.scripting.effects.GrantActivatedAbilityEffect
import com.wingedsheep.sdk.scripting.effects.GrantActivatedAbilityToGroupEffect
import com.wingedsheep.sdk.scripting.effects.GrantCantBeBlockedExceptByEffect
import com.wingedsheep.sdk.scripting.effects.GrantCantBeBlockedByChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.GrantEvasionKeywordEffect
import com.wingedsheep.sdk.scripting.effects.GrantHexproofFromChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect
import com.wingedsheep.sdk.scripting.effects.GrantProtectionFromChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.GrantProtectionFromColorlessOrChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.GrantReplacementEffectEffect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.effects.MustBeBlockedEffect
import com.wingedsheep.sdk.scripting.effects.RemoveAllAbilitiesEffect
import com.wingedsheep.sdk.scripting.effects.RemoveKeywordEffect
import com.wingedsheep.sdk.scripting.effects.GrantTriggeredAbilityEffect
import com.wingedsheep.sdk.scripting.effects.MassAnimateEffect
import com.wingedsheep.sdk.scripting.effects.GrantStaticAbilityEffect
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.effects.PreventDamageEffect
import com.wingedsheep.sdk.scripting.effects.RedirectDamageFromChosenSourceEffect
import com.wingedsheep.sdk.scripting.effects.RedirectNextDamageEffect
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.effects.AddCreatureTypeEffect
import com.wingedsheep.sdk.scripting.effects.SetBaseStatsEffect
import com.wingedsheep.sdk.scripting.effects.BecomeCreatureTypeEffect
import com.wingedsheep.sdk.scripting.effects.SetCreatureSubtypesEffect
import com.wingedsheep.sdk.scripting.effects.SetLandTypeEffect
import com.wingedsheep.sdk.scripting.effects.SwitchPowerToughnessEffect
import com.wingedsheep.sdk.scripting.effects.TapUntapEffect
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.engine.mechanics.targeting.HexproofSuppression
import com.wingedsheep.sdk.scripting.SuppressTargetingKeywordForGroup
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * "Why are you paying for that now?" — the **activated ability** half of [HoldPolicy].
 *
 * [AmbushWindow] is the same argument about a card in hand, and everything below is the shape it
 * established applied one zone over. The mistake it answers is a real one, off a live game: turn 4,
 * the *opponent's* precombat main, an Olivia's Dragoon (`Discard a card: This creature gains flying
 * until end of turn`) freshly deployed and summoning sick, and the AI discards a Battleground Geist
 * to give it flying. There is no combat this turn it can use, the opponent controls no flier for it
 * to block, and the keyword is gone at cleanup. A card for nothing.
 *
 * ## Why the existing window machinery never sees it
 *
 * [HoldPolicy.verdictFor] resolves an activation to its *source permanent's* name, and
 * [CardIntentAnalyzer] types any permanent carrying a non-mana activated ability as
 * [Speed.ACTIVATED]. `windowVerdictFor` opens by declining everything that is not [Speed.INSTANT],
 * so the [IntentTag.COMBAT_TRICK] branch — whose whole subject is "a pump wears off at cleanup, so
 * it is worth casting only when something will use it before then" — is unreachable for an ability.
 * The identical mistake, printed on a creature instead of on an instant, was unmeasured.
 *
 * ## Why this is a floor and not a discount
 *
 * The same two reasons [AmbushWindow] gives, and the second is stronger here:
 *
 *  1. **A bonus on the good window cannot fix this.** The comparison being corrected happens in the
 *     wrong window, where a reward three steps later is invisible.
 *  2. **The claim is provable.** Activating now is dominated by activating the identical ability at
 *     the next window *unless something happens in between that needs it* — and unlike a card in
 *     hand there is no "it might get discarded / countered" residue to argue about, because the
 *     ability is not a resource that can be stripped. It is still there at
 *     [Step.DECLARE_ATTACKERS], at the same cost, with strictly more information.
 *
 * What the floor deliberately does **not** claim is that the grant is worthless — that is the
 * evaluator's question, and it keeps it. This says only that *here* is not where it gets asked.
 *
 * ## What "expires with nothing to spend it on" means
 *
 * Three guards, each of which must hold, and any one of which failing hands the decision straight
 * back to the leaf score:
 *
 *  - **Every payoff expires at end of turn** — see [everyPayoffExpiresThisTurn]. One permanent
 *    effect anywhere in the tree (a +1/+1 counter, a card drawn, a token) and the ability is buying
 *    something that survives the turn, so waiting is no longer free.
 *  - **A later activation is available** — [TimingRule.InstantSpeed], and a window still ahead. A
 *    sorcery-speed ability has only our own main phases, and the postcombat one is worse than this,
 *    so there is nothing to hold for. "Still ahead" stops one step earlier on our own turn than on
 *    theirs; [laterWindowIsStillAhead] carries why, and it is the guard that keeps the floor from
 *    talking the AI out of the attack the grant was for.
 *  - **Nothing on the stack threatens our board** — [somethingOnTheStackThreatensUs]. A grant is
 *    often the response (indestructible against a wrath, protection from a burn spell, evasion out
 *    of a "target creature without flying gets -3/-3"), and this policy cannot rank those. It reads
 *    both where a stack object points *and* what it is, because the shape that most needs the
 *    release — a sweeper — names no target at all.
 *
 * Plus [Patience]'s three releases, inherited whole — see [holds]. A lifelink-only grant is the
 * exception: before blockers it has neither those nor the stack release — see
 * [ExpiringGrantWindow.damageOnlyGrantWaitsForBlocks].
 *
 * Carried on [com.wingedsheep.ai.engine.AiProfile.holdExpiringGrantsForCombat].
 */
internal object ExpiringGrantWindow {
    fun controlsVotes(effect: Effect): Boolean =
        effect is GrantStaticAbilityEffect && effect.target == EffectTarget.Controller &&
            effect.duration == Duration.EndOfTurn &&
            (effect.ability as? com.wingedsheep.sdk.scripting.GrantKeyword)?.keyword ==
                com.wingedsheep.sdk.core.AbilityFlag.CONTROL_VOTES.name


    /**
     * Whether activating [ability] **here** is dominated by activating it at a later window this
     * turn — the [TimingVerdict.NoWindow] test.
     *
     * `false` for everything that is not the narrow shape this reasons about, which is the
     * overwhelming majority of abilities and every ability at all on a profile with the flag off.
     */
    fun holds(
        state: GameState,
        playerId: EntityId,
        ability: ActivatedAbility,
        intents: IntentCatalog,
        /**
         * The materialized activation — its source and committed targets, which is what the
         * unspendable floor needs to know *which* creature the grant lands on. Null keeps the
         * deferral path alone, which reads the ability and nothing else.
         */
        activation: ActivateAbility? = null,
        /**
         * [com.wingedsheep.ai.engine.AiProfile.holdExpiringGrantsForCombat]: the deferral floor —
         * a window later this turn is strictly better than this one.
         */
        deferToLaterWindow: Boolean = true,
        /**
         * [com.wingedsheep.ai.engine.AiProfile.refuseUnspendableGrants]: the "nothing can spend
         * it" floor — see [nothingCanSpend] — plus a wider reading of the deferral's shapes and no
         * long-game release on it.
         */
        refuseUnspendable: Boolean = false,
        /**
         * [com.wingedsheep.ai.engine.AiProfile.refuseWastedPayoffs]: read an end-of-turn **shrink**
         * ("target creature gets -3/-1 until end of turn") that kills nothing as a payoff
         * [nothingCanSpend] can judge — see [PayoffKind.SHRINK].
         */
        readShrinks: Boolean = false,
        /**
         * [com.wingedsheep.ai.engine.AiProfile.refuseWastedPayoffs]: read an end-of-turn combat
         * **restriction** ("target creature can't attack this turn") — see [restrictionHasNoWindow].
         */
        readRestrictions: Boolean = false,
        /**
         * [com.wingedsheep.ai.engine.AiProfile.lifelinkWaitsForBlocks]: a grant whose every payoff
         * is lifelink defers through the declare-attackers step too — see [waitsForBlocks].
         */
        lifelinkWaitsForBlocks: Boolean = false,
        /**
         * [com.wingedsheep.ai.engine.AiProfile.borrowedCreaturesGoHome]: read an end-of-turn
         * **control change** ("gain control of target creature until end of turn") as a payoff
         * [nothingCanSpend] can judge — see [PayoffKind.BORROW].
         */
        readBorrows: Boolean = false,
    ): Boolean {
        if (ability.isManaAbility) return false
        if (refuseUnspendable && landManaReplacement(ability.effect) != null) {
            return noLandToChange(ability.effect, state, playerId, intents)
        }
        if (refuseUnspendable) {
            when (groupActivationWindow(ability.effect)) {
                // An attack tax must resolve before anyone declares attackers.
                GroupWindow.ATTACK_TAX -> return state.isActiveTurnFor(playerId) ||
                    state.step != Step.BEGIN_COMBAT
                // Preventing a point from our own source matters while its damage is pending.
                GroupWindow.SELF_SHIELD -> return activation != null && state.stack.none { id ->
                    val trigger = state.getEntity(id)?.get<TriggeredAbilityOnStackComponent>()
                    trigger?.sourceId == activation.sourceId && EffectWalker.leaves(trigger.effect).any { it is DealDamageEffect }
                }
                // An attackers-only pump does nothing before the declaration and would
                // improve the opponent's attack if spent on their turn.
                GroupWindow.ATTACKERS -> return !state.isActiveTurnFor(playerId) ||
                    state.step !in FIGHT_STILL_AHEAD ||
                    state.getBattlefield().none { state.getEntity(it)?.has<AttackingComponent>() == true }
                // The price of a block is paid at declaration. Wait to see the attackers.
                GroupWindow.BLOCK_TAX -> return !state.isActiveTurnFor(playerId) ||
                    state.step != Step.DECLARE_ATTACKERS ||
                    state.getBattlefield().none { state.getEntity(it)?.has<AttackingComponent>() == true }
                GroupWindow.TARGETING -> {
                    val board = state.projectedState
                    return state.getBattlefield().none {
                        board.isCreature(it) && board.getController(it)?.let { id -> state.isOpponentOf(playerId, id) } == true &&
                            (board.hasKeyword(it, Keyword.SHROUD) || board.hasKeyword(it, Keyword.HEXPROOF))
                    }
                }
                // Wait for a threat or combat before spending a one-use protection ability.
                GroupWindow.PROTECTION -> return state.stack.isEmpty() &&
                    state.getBattlefield().none { inFightNow(state, it) }
                GroupWindow.NEXT_ROLL -> {
                    val roller = activation?.targets?.filterIsInstance<ChosenTarget.Player>()?.singleOrNull()?.playerId
                        ?: return false
                    return !rollPending(state, roller, intents)
                }
                GroupWindow.GRAVEYARD -> return !state.isActiveTurnFor(playerId) ||
                    state.step !in MAIN_STEPS || state.stack.isNotEmpty() || state.getGraveyard(playerId).isEmpty()
                null -> Unit
            }
        }

        // Opening a shrouded source for this turn only earns its cost if we can follow up.
        // Never offer it to an opponent or pay again while our permission is still live.
        if (activation != null && permitsTargetingSource(ability.effect)) {
            val beneficiary = (activation.targets.singleOrNull() as? ChosenTarget.Player)?.playerId
            if (beneficiary != playerId ||
                intents.predicates?.let {
                    HexproofSuppression.shroudStops(state, state.projectedState, activation.sourceId, playerId, it)
                } != true
            ) return true
            val projected = state.projectedState
            val context = PredicateContext(controllerId = playerId)
            return state.getHand(playerId).none { id ->
                val spell = state.getEntity(id)?.get<CardComponent>()?.name?.let(intents::definition) ?: return@none false
                val slots = spell.script.targetRequirements.ifEmpty { listOfNotNull(spell.script.auraTarget) }
                val readings = TargetPolarityAnalyzer.forSpell(spell)
                slots.indices.any { i ->
                    val target = slots[i] as? TargetObject
                    target != null && readings.getOrNull(i) == TargetPolarity.BENEFICIAL &&
                        (target.filter.zone == null || target.filter.zone == Zone.BATTLEFIELD) &&
                        intents.predicates?.matches(state, projected, activation.sourceId, target.filter.baseFilter, context) == true
                }
            }
        }

        // A damage-only keyword (lifelink): held before blockers are declared on every board, with
        // none of the releases below ([damageOnlyGrantWaitsForBlocks]), and in any step when it
        // costs a card for a little life we do not need ([cardForLifeWeDoNotNeed]).
        if (deferToLaterWindow && lifelinkWaitsForBlocks &&
            (damageOnlyGrantWaitsForBlocks(state, playerId, ability, activation) ||
                cardForLifeWeDoNotNeed(state, playerId, ability, activation))
        ) {
            return true
        }

        if (readRestrictions && activation != null &&
            restrictionHasNoWindow(state, playerId, ability, activation, intents)
        ) {
            return true
        }

        // A loyalty ability's trigger is not all it buys: the loyalty it adds is permanent value the
        // leaf prices, so Jace, Cunning Castaway's +1 is never "nothing" with no attacker to connect.
        val loyaltyConnect = ability.isPlaneswalkerAbility &&
            expiringPayoffs(ability.effect)?.any { it.kind == PayoffKind.CONNECT } == true
        if ((refuseUnspendable || readShrinks || readBorrows) && activation != null && !loyaltyConnect &&
            nothingCanSpend(
                state, playerId, ability.effect,
                sourceId = activation.sourceId,
                targets = activation.targets,
                sourceTaps = tapsItsSource(ability),
                pendingSelfGrant = selfGrantPending(state, activation.sourceId, ability),
                intents = intents,
                readGrants = refuseUnspendable,
                readShrinks = readShrinks,
                readBorrows = readBorrows,
                xValue = activation.xValue,
                canWaitForATarget = ability.timing == TimingRule.InstantSpeed,
                source = state.getEntity(activation.sourceId)?.get<CardComponent>()?.name?.let(intents::definition),
            )
        ) {
            return true
        }
        if (!deferToLaterWindow) return false

        // A sorcery-speed ability has no later window worth holding for: our own main phases are
        // the only ones it gets, and the postcombat one is strictly worse than this.
        if (ability.timing != TimingRule.InstantSpeed) return false

        val expires = if (refuseUnspendable) {
            // Only creature grants and damage shields defer. A land-type change is bought to deny
            // or fix mana, and mana is spent in the main phase this floor would defer it past.
            // An animation never defers: the attack planner reads the board as it stands, so a
            // manland still a land when attackers are chosen is never in the attack it was for.
            expiringPayoffs(ability.effect)?.all { it.kind in DEFERRABLE && !it.animates } == true
        } else {
            everyPayoffExpiresThisTurn(ability.effect)
        }
        if (!expires) return false
        if (shieldFacesTheStack(state, expiringPayoffs(ability.effect).orEmpty())) return false

        // A silence names its source only as it resolves (Mourner's Shield, Burrenton Forge-Tender:
        // "a source of your choice"), so it is best raised once blocks show which source deals the
        // damage — the same reasoning [waitsForBlocks] gives lifelink, on every profile that reads it.
        // A [PayoffKind.CONNECT] trigger waits for blocks too: it changes no declaration, and only
        // once blockers are declared is it known which of its creatures connect. So do a
        // [PayoffKind.ISOLATE], which takes one creature out of a fight blocks decide, and damage
        // assigned as though unblocked ([Payoff.throughBlocks]), which only a blocked attacker needs.
        val untilBlocks = (lifelinkWaitsForBlocks && waitsForBlocks(ability.effect)) ||
            expiringPayoffs(ability.effect)?.all {
                it.kind == PayoffKind.SILENCE || it.kind == PayoffKind.CONNECT || it.kind == PayoffKind.ISOLATE || it.throughBlocks
            } == true
        if (!laterWindowIsStillAhead(state, playerId, untilBlocks)) return false

        if (somethingOnTheStackThreatensUs(state, playerId, intents)) return false

        // Lethal on board, a hand at maximum size, a game gone long — see [Patience], which owns all
        // three and is shared with the patience bars and [AmbushWindow] so there is one definition
        // of each rather than four that can drift.
        //
        // The hand-size release earns its keep twice over here, because the commonest cost on this
        // ability shape is a discard: at a full hand the card being pitched is the one the cleanup
        // step was going to take anyway, so the activation is free and the floor has no business
        // stopping it.
        //
        // The long-game release is the one that does not transfer, and [refuseUnspendable] drops
        // it. Patience decays because a card held is a bet that a better *target* or *spell* turns
        // up, and that bet worsens every turn. This floor makes no bet: the window it defers to is
        // later this same turn, and the ability is still there at the same cost. Turn 24 is no
        // reason to pay for deathtouch in a main phase — and that release is what let it through.
        val projected = state.projectedState
        return if (refuseUnspendable) {
            !Patience.releasedOutright(state, projected, playerId)
        } else {
            Patience.factorFor(state, projected, playerId) > 0.0
        }
    }

    /**
     * Whether **no** window left this turn can spend what [effect] buys — the floor
     * [com.wingedsheep.ai.engine.AiProfile.refuseUnspendableGrants] adds.
     *
     * The deferral floor in [holds] answers "is a better window still ahead?". This answers the
     * question it leaves open once that window has come and gone: "is there *any* window?". An
     * end-of-turn grant buys something only through a fight it changes, a spell it answers, or mana
     * it denies or fixes. With none of those left, the leaf score is pricing a board cleanup is
     * about to erase. The shapes off the log review all land here:
     *
     *  - **Esquire of the King** pumping the team, and **Poison Dart Frog** granting deathtouch,
     *    with no creature that can still attack or block — once attackers are declared, a creature
     *    that is not attacking has no combat left to spend the stats in.
     *  - **A grant already in force.** Two of the Frog's four activations in one main phase landed
     *    on a Frog that already had deathtouch, or had it waiting on the stack.
     *  - **Dream Thrush** turning an opponent's land into a Plains on our own turn, with no
     *    landwalker of ours to walk through it.
     *
     * What counts as a consumer is deliberately generous, so this only fires where "does nothing"
     * is structurally certain — the [TimingVerdict.NoWindow] standard. Before attackers are
     * declared, any creature that *could* attack or block keeps the grant alive; whether it will is
     * the leaf's call. A stack object that threatens us releases the floor outright, because a
     * grant is often the answer to one.
     *
     * A shape it cannot read — any leaf that is not an end-of-turn grant, a target it cannot
     * resolve — returns false and keeps the leaf in charge.
     */
    private fun nothingCanSpend(
        state: GameState,
        playerId: EntityId,
        effect: Effect,
        /** The permanent the ability is printed on; null for a spell, which has no `Self` to fight. */
        sourceId: EntityId?,
        targets: List<ChosenTarget>,
        /**
         * Whether paying taps the source — as the cost ({T}) or as a rider ("Tap it.") — so it
         * cannot be the creature that attacks or blocks with the grant afterwards.
         */
        sourceTaps: Boolean,
        /** The same self-grant is already on the stack from this source. */
        pendingSelfGrant: Boolean,
        intents: IntentCatalog,
        readGrants: Boolean = true,
        readShrinks: Boolean = false,
        readBorrows: Boolean = false,
        /** A stat change counts only on a creature already in the fight — see [castBuysNothing]. */
        fightMustBeOn: Boolean = false,
        /** The announced X, for a shrink counted by it ("-X/-X", Death Wind). */
        xValue: Int? = null,
        /**
         * The grant can still be bought at instant speed later this turn — an instant-speed
         * ability, or an instant — so one spent only against targeting waits for a spell or
         * ability that targets. See [SPENT_ONLY_AGAINST_TARGETING].
         */
        canWaitForATarget: Boolean = false,
        /** The card the effect is printed on — see [PayoffKind.RETYPE]. Null for a spell. */
        source: CardDefinition? = null,
    ): Boolean {
        val payoffs = expiringPayoffs(effect, readShrinks, readBorrows, source) ?: return false
        // Without [readGrants] only the shrink half is asked about; a grant is left to the leaf —
        // unless it rides on a borrow, where it lands on the creature the borrow is judged by.
        val borrows = payoffs.any { it.kind == PayoffKind.BORROW }
        if (!readGrants && !borrows && payoffs.any { it.kind !in SHRINK_KINDS }) return false
        if (somethingOnTheStackThreatensUs(state, playerId, intents)) return false
        if (shieldFacesTheStack(state, payoffs)) return false

        // A stat loss over a group ("all creatures get -1/-1", Shrivel; "each creature gets -X/-X",
        // Drag to the Bottom) is a sweeper: [affectedBy] reads the iteration entity as our own
        // creatures, which would call a wipe of their board wasted whenever ours is empty. When to
        // sweep is the removal's question, so the leaf keeps it.
        if (payoffs.any {
                it.kind in SHRINK_KINDS && it.kind != PayoffKind.STRIP && it.kind != PayoffKind.LURE &&
                    it.kind != PayoffKind.FORCED_ATTACK && it.kind != PayoffKind.PREVENT_ATTACK &&
                    it.target == EffectTarget.IterationEntity
            }
        ) return false
        val projected = state.projectedState
        val shrinkLoss = shrinkLosses(state, playerId, payoffs, sourceId, targets, xValue, intents) ?: return false
        return payoffs.none { payoff ->
            if (payoff.kind == PayoffKind.SHIELD) {
                // A granted dies trigger is also spent by sacrificing the creature to an outlet of
                // ours, at any time — the same third way [PayoffKind.BORROW] reads.
                if (payoff.diesPayoff && controlsASacrificeOutlet(state, playerId, intents)) return@none true
                return@none shieldCanStillPrevent(state, projected, playerId, payoff.target, sourceId, targets, sourceTaps)
                    ?: return false
            }
            if (payoff.kind == PayoffKind.SILENCE) {
                return@none silenceCanStillPrevent(state, projected, playerId, payoff, sourceId, targets, intents)
                    ?: return false
            }
            if (payoff.kind == PayoffKind.CONNECT) {
                return@none connectorCanStillHit(state, projected, playerId, payoff, sourceId, sourceTaps, intents)
                    ?: return false
            }
            if (payoff.kind == PayoffKind.ENTRY) {
                return@none state.isActiveTurnFor(playerId) && state.step.phase != Phase.ENDING
            }
            if (payoff.kind == PayoffKind.GRAVEYARD_DRAIN || payoff.kind == PayoffKind.LIFE_GAIN_DRAIN) {
                return@none state.step.phase != Phase.ENDING
            }
            if (payoff.kind == PayoffKind.ACTIVATION) {
                val members = (if (payoff.group != null) {
                    groupMembers(state, projected, playerId, payoff.group, sourceId, intents, creaturesOnly = false)
                } else {
                    affectedBy(state, projected, playerId, payoff.target, sourceId, targets)
                }) ?: return false
                return@none members.any { !(sourceTaps && it == sourceId) && canStillTap(state, projected, playerId, it) }
            }
            if (payoff.kind == PayoffKind.MUST_BE_BLOCKED) {
                if (!state.isActiveTurnFor(playerId) || state.step !in BEFORE_BLOCKS) return@none false
                val attackers = affectedBy(state, projected, playerId, payoff.target, sourceId, targets) ?: return false
                return@none attackers.any { attacker ->
                    projected.getController(attacker) == playerId &&
                        canStillFight(state, projected, playerId, attacker, sourceId, sourceTaps) &&
                        couldBeBlocked(state, projected, playerId, attacker)
                }
            }
            if (payoff.kind == PayoffKind.LURE) {
                val lured = affectedBy(state, projected, playerId, payoff.target, sourceId, targets) ?: return false
                return@none state.isActiveTurnFor(playerId) &&
                    lured.any { projected.getController(it) != playerId && opposingCanStillBeBlockedOut(state, it, payoff.untaps) }
            }
            if (payoff.kind == PayoffKind.PREVENT_ATTACK) {
                val active = state.activePlayerId ?: return false
                val affected = affectedBy(state, projected, playerId, payoff.target, sourceId, targets) ?: return false
                return@none active != playerId && state.step in UNTIL_ATTACKERS_DECLARED &&
                    CombatMath.getCreaturesThatCanAttack(state, projected, active).any { it in affected }
            }
            if (payoff.kind == PayoffKind.FORCED_ATTACK) {
                val forced = affectedBy(state, projected, playerId, payoff.target, sourceId, targets) ?: return false
                return@none forced.any { ForcedAttackWindow.canStillBeForcedToAttack(state, projected, playerId, it) }
            }
            if (payoff.kind == PayoffKind.STRIP) {
                val keyword = payoff.keyword ?: return false
                val stripped = (if (payoff.group != null) {
                    groupMembers(state, projected, playerId, payoff.group, sourceId, intents, creaturesOnly = false)
                } else {
                    affectedBy(state, projected, playerId, payoff.target, sourceId, targets)
                }) ?: return false
                return@none stripped.any { projected.hasKeyword(it, keyword) }
            }
            if (payoff.kind == PayoffKind.COLOR) {
                val members = groupMembers(state, projected, playerId, payoff.group ?: return false, sourceId, intents)
                    ?: return false
                return@none members.any { id ->
                    projected.getColors(id) != payoff.colors &&
                        if (projected.getController(id) == playerId) canStillFight(state, projected, playerId, id, sourceId, sourceTaps)
                        else opposingCanStillFight(state, projected, playerId, id)
                }
            }
            if (payoff.kind == PayoffKind.LAND && payoff.group != null) {
                val lands = groupMembers(state, projected, playerId, payoff.group, sourceId, intents, creaturesOnly = false)
                    ?: return false
                return@none lands.any { id ->
                    // A land that has only that type already is not changed. A type chosen on resolution can change any land.
                    val basicTypes = projected.getSubtypes(id).intersect(Subtype.ALL_BASIC_LAND_TYPES)
                    (payoff.landType == null || basicTypes != setOf(payoff.landType)) &&
                        canStillMatter(state, projected, playerId, id)
                }
            }
            val affected = (if (payoff.group != null) {
                groupMembers(state, projected, playerId, payoff.group, sourceId, intents)
            } else {
                affectedBy(state, projected, playerId, payoff.target, sourceId, targets)
            }) ?: return false
            when (payoff.kind) {
                PayoffKind.CREATURE -> {
                    val keyword = payoff.keyword
                    // A landwalk grant can only change block declarations. Once blockers are
                    // known, even an attacker with trample is past its window.
                    if (payoff.beforeBlocks && state.step !in BEFORE_BLOCKS) return@none false
                    // Damage assigned as though unblocked: only our attacker, and only if it is blocked.
                    if (payoff.throughBlocks) return@none state.isActiveTurnFor(playerId) && affected.any {
                        canStillFight(state, projected, playerId, it, sourceId, sourceTaps) &&
                            (state.step in BEFORE_BLOCKS || state.getEntity(it)?.has<BlockedComponent>() == true)
                    }
                    // The regeneration ban reaches creatures damaged earlier this turn too.
                    if (payoff.damagedBySource != null) {
                        val damaged = groupMembers(state, projected, playerId, payoff.damagedBySource, sourceId, intents)
                            ?: return false
                        if (damaged.isNotEmpty()) return@none true
                    }
                    // An animation aimed at an opposing creature (Fractalize, Metamorphic Blast's
                    // rabbit) reshapes their fight, not ours: [canStillFight] asks whether the
                    // creature attacks or blocks for us, which it never does, so leave it to the leaf.
                    if (payoff.animates && affected.any { projected.getController(it) != playerId }) return false
                    // Hexproof and shroud change no fight; only a spell or ability that targets the
                    // creature spends them, and one on the stack has already released this floor.
                    if (canWaitForATarget && keyword in SPENT_ONLY_AGAINST_TARGETING) return@none false
                    // The untap beside the grant (Vault Skyward) does not end at cleanup: on our turn a
                    // tapped creature of ours it untaps stays untapped through the opponent's turn — a
                    // blocker, or a `{T}` ability — whatever window the keyword has left. On their turn
                    // [canStillFight] judges it as the blocker it becomes; after their combat our own
                    // untap step is next, so the untap buys nothing a held card would not.
                    if (payoff.untaps && state.isActiveTurnFor(playerId) && affected.any { id ->
                            projected.getController(id) == playerId && state.getEntity(id)?.has<TappedComponent>() == true
                        }
                    ) return@none true
                    // Haste also frees a fresh creature's `{T}` abilities, before or after combat.
                    if (keyword == HASTE && state.isActiveTurnFor(playerId) && affected.any { id ->
                            projected.getController(id) == playerId && !projected.hasKeyword(id, HASTE) &&
                                state.getEntity(id)?.let { it.has<SummoningSicknessComponent>() && !it.has<TappedComponent>() } == true &&
                                hasAbilities(state, id, intents)
                        }
                    ) return@none true
                    // Already in force, or already on its way: a second grant of the same keyword
                    // adds nothing. Pending is read for a self-grant only, where "the same ability
                    // from the same source" can only mean the same creature.
                    val pendingOnSelf = pendingSelfGrant && payoff.target == EffectTarget.Self
                    val fresh = affected.filterNot { id ->
                        // An untap beside the grant still readies a tapped creature that already has it.
                        val alreadyHas = keyword != null && projected.hasKeyword(id, keyword) &&
                            !(payoff.untaps && state.getEntity(id)?.has<TappedComponent>() == true)
                        // Losing defender on a creature that has none opens nothing.
                        val alreadyFree = payoff.attacks && !projected.hasKeyword(id, Keyword.DEFENDER)
                        alreadyHas || alreadyFree || (pendingOnSelf && (keyword != null || payoff.animates || payoff.attacks))
                    }
                    fresh.any {
                        canStillFight(
                            state, projected, playerId, it, sourceId, sourceTaps, keyword, payoff.animates,
                            connects = payoff.connects, blocks = payoff.blocks, attacks = payoff.attacks,
                            untaps = payoff.untaps,
                        )
                    }
                }
                PayoffKind.LAND, PayoffKind.CREATURE_TYPE -> affected.any { canStillMatter(state, projected, playerId, it) }
                PayoffKind.ISOLATE -> affected.any { id ->
                    if (projected.getController(id) == playerId) canStillFight(state, projected, playerId, id, sourceId, sourceTaps)
                    else opposingCanStillFight(state, projected, playerId, id)
                }
                PayoffKind.SHIELD, PayoffKind.SILENCE, PayoffKind.CONNECT, PayoffKind.STRIP, PayoffKind.ACTIVATION,
                PayoffKind.LURE, PayoffKind.MUST_BE_BLOCKED, PayoffKind.FORCED_ATTACK, PayoffKind.PREVENT_ATTACK, PayoffKind.ENTRY, PayoffKind.GRAVEYARD_DRAIN,
                PayoffKind.LIFE_GAIN_DRAIN, PayoffKind.COLOR -> true // answered above
                PayoffKind.BORROW -> affected.any { projected.isCreature(it) } &&
                    (state.step in UNTIL_ATTACKERS_DECLARED || state.step in FIGHT_STILL_AHEAD ||
                        controlsASacrificeOutlet(state, playerId, intents))
                PayoffKind.SHRINK, PayoffKind.SET_BASE, PayoffKind.RETYPE -> affected.any { id ->
                    // A set replaces the base (layer 7b) only: counters and pumps (7c, 7d) still
                    // apply on top, so the toughness lost is the old base less the new one.
                    val toughnessLoss = payoff.setToughness
                        ?.let { set ->
                            (projected.getBaseToughness(id) ?: projected.getToughness(id) ?: return@any true) - set
                        }
                        ?: shrinkLoss[payoff.target] ?: payoff.toughnessLoss
                    killedBy(state, projected, id, toughnessLoss) ||
                        (payoff.neutralizes && projected.getController(id) != playerId && hasAbilities(state, id, intents)) ||
                        if (fightMustBeOn) {
                            inFightNow(state, id)
                        } else if (projected.getController(id) == playerId) {
                            canStillFight(state, projected, playerId, id, sourceId, sourceTaps)
                        } else {
                            opposingCanStillFight(state, projected, playerId, id)
                        }
                }
            }
        }
    }

    /**
     * Whether a **spell**'s whole payoff is keywords granted until end of turn — "target creature
     * gains flying until end of turn" (Jump, Defy Gravity, Temur Battle Rage). Such a spell buys
     * a keyword for a fight, and [canStillFight] knows when the turn has none left: cast at their
     * end step or in our second main phase, it is a card thrown away (an AI that cast Jump on a
     * Hill Giant at the opponent's end step). [castBuysNothing] reads it under
     * [com.wingedsheep.ai.engine.AiProfile.refuseUnspendableGrants].
     *
     * So does an **animation** until end of turn — "target land you control becomes a 4/4 Elemental
     * creature with haste until end of turn" (Elemental Uprising): a body for this turn's fight,
     * which [canStillFight] judges as the untapped creature it is about to be — before attackers on
     * our turn, with their attack still to block on theirs. Cast in our second main phase or their
     * end step, the land is a creature until cleanup and nothing else.
     *
     * So does a **trigger only a fight fires**, granted for the turn — "up to two target creatures
     * you control each gain 'whenever this creature deals combat damage to a player, draw a card'"
     * (Warriors' Lesson): cast after the last fight it is a card thrown away, and the
     * combat-damage-to-a-player form is spent only by an attacker of ours that gets through.
     *
     * Left out: a stat pump, which is [HoldPolicy]'s combat trick; a keyword-less evasion grant;
     * and haste, whose payoff is lifting the summoning sickness [canStillFight] would count against it.
     *
     * Public for the AI card-reading audit, which asks it of the whole spell.
     */
    fun readsSpellKeywordGrant(effect: Effect): Boolean {
        val payoffs = expiringPayoffs(effect, readShrinks = true) ?: return false
        val grants = payoffs.filter { it.kind == PayoffKind.CREATURE }
        return grants.isNotEmpty() &&
            grants.all { it.animates || it.blocks || it.firesInFight || (it.keyword != null && it.keyword != HASTE) }
    }

    /**
     * Whether a **spell**'s whole payoff is a "when this creature dies, …" trigger granted until end
     * of turn — "until end of turn, creatures you control gain 'When this creature dies, it deals 2
     * damage to target creature an opponent controls'" (Showstopper). Like Whisperwood Elemental's
     * sacrifice, it is a [PayoffKind.SHIELD]: spent only if one of those creatures dies before
     * cleanup, in a fight still ahead or to something on the stack. Cast with neither left — our
     * second main phase, their end step — it is a card thrown away, and [castBuysNothing] reads it
     * beside the keyword grants. A death-return grant (Feign Death) keeps [HoldPolicy]'s
     * protection reading, which also waits for the removal it answers.
     *
     * Public for the AI card-reading audit, which asks it of the whole spell.
     */
    fun readsSpellDeathGrant(effect: Effect): Boolean {
        // A group grant is a `ForEachEffect` over the group ("creatures you control"), whose body
        // holds the grant — [EffectWalker.leaves] stops at the iteration.
        val grants = EffectWalker.leaves(effect)
            .flatMap { if (it is ForEachEffect) EffectWalker.leaves(it.body) else listOf(it) }
            .filterIsInstance<GrantTriggeredAbilityEffect>()
        return grants.isNotEmpty() && grants.all(::paysOffIfItDiesThisTurn) && grants.none(::returnsFromDeathThisTurn) &&
            expiringPayoffs(effect)?.all { it.kind == PayoffKind.SHIELD } == true
    }

    /**
     * Whether a spell's whole payoff is a `{T}` ability granted until end of turn, to a group of ours
     * or to its target ([PayoffKind.ACTIVATION]) — the grant [castBuysNothing] reads beside the
     * keyword grants.
     */
    fun readsSpellActivationGrant(effect: Effect): Boolean =
        expiringPayoffs(effect)?.all { it.kind == PayoffKind.ACTIVATION } == true

    /**
     * Whether a spell's whole payoff is colors and land types rewritten over a group until end of turn
     * — "until end of turn, all creatures become black and all lands become Swamps" (Nightcreep). Cast
     * with no fight left for the colors and no land whose type still matters, it is a card thrown away.
     */
    private fun readsSpellBoardRewrite(effect: Effect): Boolean =
        expiringPayoffs(effect)?.all {
            it.kind == PayoffKind.COLOR || (it.kind == PayoffKind.LAND && it.group != null)
        } == true

    /** See [PayoffKind.ACTIVATION]: a non-mana `{T}` ability granted to a group that isn't only theirs. */
    private fun grantsTapActivationToOurGroup(leaf: Effect): Boolean =
        leaf is GrantActivatedAbilityToGroupEffect && leaf.duration == Duration.EndOfTurn &&
            !leaf.ability.isManaAbility && tapsItsSource(leaf.ability) &&
            !CardIntentAnalyzer.opponentsOnly(leaf.filter.baseFilter.controllerPredicate)

    /**
     * See [PayoffKind.ACTIVATION]: a helpful, non-mana `{T}` ability granted to one permanent until
     * end of turn. A fight grant is the removal's question (CardIntentAnalyzer reads it as one).
     */
    private fun grantsTapActivationToTarget(leaf: Effect): Boolean =
        leaf is GrantActivatedAbilityEffect && leaf.duration == Duration.EndOfTurn &&
            !leaf.ability.isManaAbility && tapsItsSource(leaf.ability) &&
            EffectWalker.leaves(leaf.ability.effect).none { it is FightEffect } &&
            TargetPolarityAnalyzer.grantedActivatedPolarity(leaf.ability) == TargetPolarity.BENEFICIAL

    /** Whether [creature] of ours can still pay a `{T}` cost this turn: untapped, and not summoning sick. */
    private fun canStillTap(state: GameState, projected: ProjectedState, playerId: EntityId, permanent: EntityId): Boolean {
        val entity = state.getEntity(permanent) ?: return false
        return projected.getController(permanent) == playerId && !entity.has<TappedComponent>() &&
            !SummoningSicknessRules.blocksTapOrUntapCost(permanent, entity, projected)
    }

    private val HASTE = Keyword.HASTE.name
    private val TRAMPLE = Keyword.TRAMPLE.name

    /** Whether the same ability from the same source is already on the stack. */
    private fun selfGrantPending(state: GameState, sourceId: EntityId, ability: ActivatedAbility): Boolean =
        state.stack.any { stackId ->
            val onStack = state.getEntity(stackId)?.get<ActivatedAbilityOnStackComponent>()
            onStack != null && onStack.sourceId == sourceId && onStack.effect == ability.effect
        }

    /**
     * [nothingCanSpend]'s shrink reading for a **spell** — the floor
     * [com.wingedsheep.ai.engine.AiProfile.refuseWastedPayoffs] puts under a cast whose every
     * payoff is an end-of-turn stat loss on a creature that kills nothing and has no fight left
     * this turn to lose it in.
     *
     * The activation path has read this since the Proft position; the spell twin went unread
     * because the floor hung off the activation alone. Off a live game (2026-10-29, `aa989771`,
     * turn 17): Icy Reception's "target creature gets -5/-0 until end of turn" cast in our own
     * precombat main on the opponent's *tapped* 5/5 flier — a creature that could neither block
     * our attack nor make its own before cleanup — at 6 life, as the noncreature spell that
     * discounted Traxos. The leaf priced the flier's lost power as if it outlived the turn. Held,
     * the same card shrinks that flier when it attacks.
     *
     * [effects] are what the cast resolves — the chosen modes of a modal spell — and [targets] the
     * permanents it commits to. A spell has no source on the battlefield, so a `Self` leaf declines
     * and the leaf score stays in charge. Grants are not asked about here: a pump spell has its own
     * combat-trick reading in [HoldPolicy].
     */
    fun castBuysNothing(
        state: GameState,
        playerId: EntityId,
        effects: List<Effect>,
        targets: List<ChosenTarget>,
        intents: IntentCatalog,
        /** Read an end-of-turn control change as well — see [PayoffKind.BORROW]. */
        readBorrows: Boolean = false,
        /** Read an end-of-turn shrink — the reading this was added for. */
        readShrinks: Boolean = true,
        /** Read a spell whose payoff is an end-of-turn keyword grant — see [readsSpellKeywordGrant]. */
        readKeywordGrants: Boolean = false,
        /**
         * The spell is an instant cast onto an empty stack: a stat change on a creature buys
         * something only once that creature is attacking or blocking. Before then, the same instant
         * is still castable when the fight is set, with strictly more information — Perfected
         * Theory's 1/1 is a combat trick, and a combat trick waits for blocks. A kill still counts
         * whenever it is cast.
         */
        fightMustBeOn: Boolean = false,
        /** The announced X — see [nothingCanSpend]. */
        xValue: Int? = null,
        /** The spell is an instant: a hexproof grant can wait for a target — see [nothingCanSpend]. */
        canWaitForATarget: Boolean = false,
    ): Boolean = effects.isNotEmpty() && effects.all { effect ->
        if (animatesAllLands(effect)) {
            // Leave room for a response to removal. Otherwise the lands must still be
            // able to join combat as attackers or blockers before the animation expires.
            if (state.stack.isNotEmpty()) return@all false
            val ours = state.isActiveTurnFor(playerId)
            val lastStep = if (ours) Step.BEGIN_COMBAT else Step.DECLARE_ATTACKERS
            if (state.step != lastStep) return@all true
            val board = state.projectedState
            return@all board.getBattlefieldControlledBy(playerId).none {
                board.hasType(it, "LAND") && state.getEntity(it)?.has<TappedComponent>() == false
            }
        }
        if (landManaReplacement(effect) != null) return@all noLandToChange(effect, state, playerId, intents)
        // A one-turn grant is fixed to the permanents present at resolution. A tapped land can
        // still pay a sacrifice cost. A land played afterwards cannot use this grant.
        if (effect is GrantActivatedAbilityToGroupEffect && grantsSacrificeForMana(effect)) {
            val members = groupMembers(state, state.projectedState, playerId, effect.filter, null, intents,
                creaturesOnly = false) ?: return@all false
            return@all members.none { SacrificeCostLegality.canSacrificeForCost(state, it) }
        }
        val denial = blockDenial(effect)
        if (denial != null) {
            if (!state.isActiveTurnFor(playerId) || state.step !in BEFORE_BLOCKS) return@all true
            val board = state.projectedState
            val candidates = groupMembers(state, board, playerId, denial, null, intents) ?: return@all false
            return@all candidates.none {
                board.getController(it) != playerId && opposingCanStillBeBlockedOut(state, it)
            }
        }
        if (effect is ForEachEffect) {
            // A replacement attached to this very damage is spent as the burn resolves.
            if (marksItsOwnDamage(effect)) return@all false
            // An opponent's permanent needs a chance to damage us before the grant expires.
            if (retaliatesAgainstDamage(effect)) {
                return@all state.stack.isEmpty() && state.getBattlefield().none {
                    state.getEntity(it)?.get<AttackingComponent>()?.defenderId == playerId
                }
            }
        }
        if (readBorrows) {
            when (combatTransfer(effect)) {
                // Borrow an army in our first main phase, or in time to declare our blockers.
                Transfer.SWAP -> return@all if (state.isActiveTurnFor(playerId)) {
                    state.step !in BEFORE_THEIR_ATTACK
                } else {
                    state.step != Step.DECLARE_ATTACKERS
                }
                Transfer.FORCE_BLOCKS -> return@all state.step != Step.DECLARE_ATTACKERS ||
                    state.getBattlefield().none { state.getEntity(it)?.has<AttackingComponent>() == true }
                null -> Unit
            }
        }
        // A free redirection granted until cleanup can wait until a fight is underway
        // or there's a spell or ability to answer. The recipient need not be in combat.
        if (readKeywordGrants && grantsDamageRedirection(effect)) {
            return@all state.stack.isEmpty() && state.getBattlefield().none { inFightNow(state, it) }
        }
        nothingCanSpend(
            state, playerId, effect,
            sourceId = null,
            targets = targets,
            sourceTaps = false,
            pendingSelfGrant = false,
            intents = intents,
            readGrants = readKeywordGrants &&
                (readsSpellKeywordGrant(effect) || readsSpellActivationGrant(effect) || readsSpellDeathGrant(effect) ||
                    readsSpellBoardRewrite(effect)),
            readShrinks = readShrinks,
            readBorrows = readBorrows,
            fightMustBeOn = fightMustBeOn,
            xValue = xValue,
            canWaitForATarget = canWaitForATarget,
        )
    }

    fun grantsDamageRedirection(effect: Effect): Boolean =
        effect is GrantActivatedAbilityEffect && effect.duration == Duration.EndOfTurn &&
            effect.ability.cost == AbilityCost.Free && effect.ability.effect is RedirectNextDamageEffect

    /**
     * Whether an instant's **combat lever is thrown away** here while the card it draws is not —
     * the cantrip half [castBuysNothing] cannot judge, because it reads every leaf or none and a
     * draw always buys something.
     *
     * The shape is a spell that is a sequence of end-of-turn combat levers — a lure or block ban
     * ([PayoffKind.LURE]), a shrink, a keyword riding on the lure — beside lasting riders that
     * only put cards in hand: "target creature can't block this turn. Draw a card." (Stun),
     * "target creature gets -1/-0 until end of turn … draw a card" (Timely Interference), "target
     * creature blocks this turn if able … Learn" (Academic Dispute). Cast at the opponent's end
     * step it is a cantrip and nothing more, and the end-step reward for cantrips paid the AI to
     * cast it there. The same instant cast in the lever's own window draws the same card, so the
     * riders are no reason to spend it where the lever buys nothing; [nothingCanSpend] judges the
     * levers alone, with [castBuysNothing]'s own guards (a threat on the stack releases it, a
     * stat change counts only on a creature in the fight while the stack is empty).
     *
     * Read under [com.wingedsheep.ai.engine.AiProfile.refuseWastedPayoffs]; [HoldPolicy] lets
     * [Patience.releasedOutright] cash it as a plain cantrip all the same.
     */
    fun cantripLeverBuysNothing(
        state: GameState,
        playerId: EntityId,
        effects: List<Effect>,
        targets: List<ChosenTarget>,
        intents: IntentCatalog,
        /** The stack is empty — see [castBuysNothing]'s `fightMustBeOn`. */
        fightMustBeOn: Boolean,
    ): Boolean {
        val levers = effects.singleOrNull()?.let(::cantripLevers) ?: return false
        // A debuff aimed only at our own creatures (their board is empty, so ours are the only
        // targets): the levers have no window on any turn, and holding would never cycle the card.
        // A keyword grant aims at ours by design, and [canStillFight] judges it there.
        val projected = state.projectedState
        val aimed = targets.mapNotNull { (it as? ChosenTarget.Permanent)?.entityId }
        if (!isKeywordGrantLever(levers) && aimed.isNotEmpty() && aimed.all { projected.getController(it) == playerId }) return false
        return nothingCanSpend(
            state, playerId, levers,
            sourceId = null,
            targets = targets,
            sourceTaps = false,
            pendingSelfGrant = false,
            intents = intents,
            readGrants = readsLeverGrants(levers),
            readShrinks = true,
            fightMustBeOn = fightMustBeOn,
            canWaitForATarget = true,
        )
    }

    /**
     * Whether [effect] is the shape [cantripLeverBuysNothing] judges. Public for the AI
     * card-reading audit, which asks it of the whole spell.
     */
    fun readsCantripLever(effect: Effect): Boolean =
        cantripLevers(effect)?.let { levers -> expiringPayoffs(levers, readShrinks = true) != null } == true

    /**
     * The levers of a top-level sequence whose other steps are card-in-hand riders, or null when
     * the spell is not that shape — no rider, no lever, or a rider that does anything else.
     */
    private fun cantripLevers(effect: Effect): Effect? {
        val steps = (effect as? CompositeEffect)?.takeIf { !it.stopOnError }?.effects ?: return null
        // A card drawn at the next upkeep (Gorilla War Cry) is still the cantrip rider.
        val (riders, levers) = steps.partition {
            it is DrawCardsEffect || it is LearnEffect ||
                (it is CreateDelayedTriggerEffect && it.step == Step.UPKEEP &&
                    it.timing == DelayedTriggerTiming.NEXT_TURN && it.trigger == null &&
                    it.effect == DrawCardsEffect(1, EffectTarget.Controller))
        }
        if (riders.isEmpty() || levers.isEmpty()) return null
        if (riders.any { it is DrawCardsEffect && it.target != EffectTarget.Controller }) return null
        val lever = levers.singleOrNull() ?: CompositeEffect(levers)
        val payoffs = expiringPayoffs(lever, readShrinks = true) ?: return null
        // A grant is read here as the lure's rider (Academic Dispute's reach), or as the whole lever
        // when every payoff is a combat keyword for this turn's fight — "target creature gains fear
        // until end of turn. Draw a card." (Aphotic Wisps), "… gains deathtouch …" (Bladebrand). A
        // stat pump beside a draw stays the combat trick's question ([HoldPolicy]).
        // A cantrip can also grant a death trigger. Save it for a removal spell, sacrifice
        // outlet or combat in which the grant can actually pay off (Afterlife Insurance).
        if (payoffs.none { it.kind in SHRINK_KINDS } && !isKeywordGrantLever(payoffs) &&
            !readsSpellDeathGrant(lever)
        ) return null
        return lever
    }

    /** Whether every payoff of [levers] is a non-haste keyword granted to a creature for the turn. */
    private fun isKeywordGrantLever(levers: Effect): Boolean =
        expiringPayoffs(levers, readShrinks = true)?.let(::isKeywordGrantLever) == true

    private fun isKeywordGrantLever(payoffs: List<Payoff>): Boolean =
        payoffs.isNotEmpty() && payoffs.all {
            it.kind == PayoffKind.CREATURE && (it.animates || (it.keyword != null && (it.keyword != HASTE || it.untaps)))
        }

    /** Whether [levers] carry a keyword grant beside the lure or shrink it rides on. */
    private fun readsLeverGrants(levers: Effect): Boolean =
        expiringPayoffs(levers, readShrinks = true)?.any { it.kind !in SHRINK_KINDS } == true

    /** Whether [creature] is attacking or blocking in a combat whose damage is still to come. */
    internal fun inFightNow(state: GameState, creature: EntityId): Boolean {
        if (state.step !in FIGHT_STILL_AHEAD) return false
        val entity = state.getEntity(creature) ?: return false
        return entity.has<AttackingComponent>() || entity.has<BlockingComponent>()
    }

    /**
     * Whether we control a permanent that can sacrifice a creature as a cost — the one thing that
     * turns a creature borrowed past its last fight into something that outlives the turn
     * ("Threaten, then sacrifice it"). A [PayoffKind.BORROW] with one in play is left to the leaf.
     */
    private fun controlsASacrificeOutlet(state: GameState, playerId: EntityId, intents: IntentCatalog): Boolean {
        fun sacrifices(cost: AbilityCost): Boolean = when (cost) {
            is AbilityCost.Atom -> cost.atom is CostAtom.Sacrifice || cost.atom is CostAtom.SacrificeAll
            is AbilityCost.Composite -> cost.costs.any(::sacrifices)
            else -> false
        }
        val projected = state.projectedState
        return projected.getBattlefieldControlledBy(playerId).any { id ->
            val name = state.getEntity(id)?.get<CardComponent>()?.name ?: return@any false
            intents.definition(name)?.script?.activatedAbilities?.any { sacrifices(it.cost) } == true
        }
    }

    /**
     * Whether [activation] spends an end-of-turn combat **restriction** where it cannot matter — the
     * floor [com.wingedsheep.ai.engine.AiProfile.refuseWastedPayoffs] adds for "target creature
     * can't attack this turn" and its mirror "target creature can't block this turn".
     *
     * Off a live game (`2878b4bb`, turns 20, 22, 24): Edifice of Authority ("{1}, {T}: Target
     * creature can't attack this turn. Put a brick counter on this artifact.") activated in the
     * AI's *own* precombat main on the human's Reaper from the Abyss — a creature that cannot attack
     * on our turn anyway. The Edifice then sat tapped through the human's turn, and on turn 23 the
     * Reaper and six friends took the AI from 18 to 4. Activated in the human's upkeep or beginning
     * of combat, the same activation adds the same brick and keeps the 6/6 home.
     *
     * A restriction only buys something in one window, read off whose turn it is:
     *
     *  - **Can't attack** — on the turn of the creature's controller, before attackers are declared,
     *    on a creature that could attack ([CombatMath.getCreaturesThatCanAttack]).
     *  - **Can't block** — on our own turn, before blockers are declared, on an untapped creature
     *    (and once attackers are declared, only while something is attacking).
     *  - **Must block** ("target creature blocks this turn if able", Peema Aether-Seer) — the same
     *    window as can't block: only an attack of ours gives the creature something to block.
     *    A group lure, and a take-over of the opponents' block declaration (Brutal Hordechief's
     *    "block this turn if able, and you choose how those creatures block"), likewise.
     *  - **Tapped and locked** — "tap target creature or planeswalker; its activated abilities can't
     *    be activated this turn" (Deadlock Trap, Koma's serpent sacrifice): the lock buys something
     *    whenever the permanent has an activated ability to lose, so it is the leaf's call then.
     *    Without one, all that is left is the tap: on their turn, an untapped permanent tapped now
     *    stays tapped through our next turn (it can neither attack now nor block us then), so any
     *    step of their turn is a window; on ours, only before blocks.
     *  - **Can't cast spells** ("target player can't cast spells this turn", Oriss, Samite
     *    Guardian's Grandeur) — before the end step of the banned player's own turn, while their
     *    main phases (or what is left of them) are still ahead, or of ours, where it keeps them from
     *    answering what we cast or attack with next. An end step buys nothing.
     *  - **A group can't attack** ("creatures that player controls can't attack this turn") — the
     *    can't-attack window over a whole side: an opponent's turn before attackers are declared,
     *    with a creature that could attack. On our own turn it can only bench our attackers.
     *
     * Outside that window the restriction is worth nothing, and the question is what else the
     * ability buys:
     *
     *  - **Nothing else** — the activation is a waste of its cost, in this window, full stop.
     *  - **A counter on the source** (the brick) — bought just the same by the activation in the
     *    restriction's own window. That is dominance, not a guess, only when activating now *costs*
     *    that window: the source taps to pay ([tapsItsSource]) and stays tapped until our untap step,
     *    which for a can't-attack activated on our own turn is after the opponent's attack. A
     *    can't-block, or a can't-attack after their attack, gets the source back before its next
     *    window, so the counter there is free and stays the leaf's call.
     *
     * Any other leaf, a targeted restriction on a creature of ours, a target that cannot be
     * resolved, or a stack object that threatens us hands the decision back to the leaf score. A
     * group block lever sweeps ours in unasked, so our own members of it are skipped instead.
     */
    private fun restrictionHasNoWindow(
        state: GameState,
        playerId: EntityId,
        ability: ActivatedAbility,
        activation: ActivateAbility,
        intents: IntentCatalog,
    ): Boolean {
        val (restrictions, groupBlockLevers, sideBenefit, groupAttackLevers) = restrictionShape(ability.effect) ?: return false
        if (somethingOnTheStackThreatensUs(state, playerId, intents)) return false

        val projected = state.projectedState
        val ourTurn = state.isActiveTurnFor(playerId)
        for ((kind, target) in restrictions) {
            if (kind == Restriction.CANT_CAST) {
                if (target is EffectTarget.PlayerRef && target.player == Player.EachOpponent) {
                    if (state.turnOrder.any { it != playerId && castBanHasWindow(state, playerId, it) }) return false
                    continue
                }
                val banned = bannedPlayer(playerId, target, activation.targets) ?: return false
                if (banned == playerId || castBanHasWindow(state, playerId, banned)) return false
                continue
            }
            val affected = affectedBy(state, projected, playerId, target, activation.sourceId, activation.targets)
                ?: return false
            for (permanent in affected) {
                val controller = projected.getController(permanent) ?: return false
                if (controller == playerId) return false
                // A lock on a permanent with an activated ability to lose (a planeswalker's loyalty
                // abilities too) buys something in any window: the leaf's call.
                if (kind == Restriction.TAPPED_AND_LOCKED && hasActivatedAbility(state, playerId, permanent, intents) != false) return false
                if (!projected.isCreature(permanent)) return false
                // Tapped on its controller's turn, it doesn't untap until their next untap step: it
                // can't block on our coming turn, whichever step of theirs this is.
                if (kind == Restriction.TAPPED_AND_LOCKED && !ourTurn && state.isActiveTurnFor(controller) &&
                    state.getEntity(permanent)?.has<TappedComponent>() == false
                ) return false
                val cantAttack = (kind == Restriction.CANT_ATTACK || kind == Restriction.TAPPED_AND_LOCKED) &&
                    state.isActiveTurnFor(controller) && state.step in UNTIL_ATTACKERS_DECLARED &&
                    permanent in CombatMath.getCreaturesThatCanAttack(state, projected, controller)
                val cantBlock = kind != Restriction.CANT_ATTACK && ourTurn && opposingCanStillBeBlockedOut(state, permanent)
                if (cantAttack || cantBlock) return false
            }
        }
        // "Each creature with toughness greater than its power can't block this turn" (Immobilizer
        // Eldrazi): judged on the creatures the group holds now. A group sweeps ours in whether we
        // want them or not, and keeping our own creature from blocking buys us nothing on any
        // turn — on ours we never block, on theirs it only costs us a blocker. An opposing one it
        // can still keep out of a block is the leaf's call; nothing else is a window.
        for (group in groupBlockLevers) {
            val members = groupMembers(state, projected, playerId, group, activation.sourceId, intents) ?: return false
            for (creature in members) {
                if (projected.getController(creature) == playerId) continue
                if (ourTurn && opposingCanStillBeBlockedOut(state, creature)) return false
            }
        }
        if (groupAttackLevers.isNotEmpty() && !ourTurn && state.step in UNTIL_ATTACKERS_DECLARED &&
            state.activePlayerId?.let { CombatMath.getCreaturesThatCanAttack(state, projected, it).isNotEmpty() } != false
        ) return false
        if (!sideBenefit) return true

        // The side benefit is bought again in the restriction's own window, unless activating now
        // keeps the source tapped through it.
        return tapsItsSource(ability) && ourTurn && groupBlockLevers.isEmpty() && groupAttackLevers.isEmpty() &&
            restrictions.all { (kind, _) -> kind == Restriction.CANT_ATTACK }
    }

    /**
     * The creatures on the battlefield [group] holds right now, or null when the catalog cannot
     * evaluate its filter, which keeps the leaf in charge.
     */
    private fun groupMembers(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        group: GroupFilter,
        sourceId: EntityId?,
        intents: IntentCatalog,
        /** Only the creatures — false for a strip that may reach any permanent ([PayoffKind.STRIP]). */
        creaturesOnly: Boolean = true,
    ): List<EntityId>? {
        val predicates = intents.predicates ?: return null
        val context = PredicateContext(controllerId = playerId, sourceId = sourceId)
        return state.getBattlefield().filter { id ->
            (!creaturesOnly || projected.isCreature(id)) && !(group.excludeSelf && id == sourceId) &&
                predicates.matches(state, projected, id, group.baseFilter, context)
        }
    }

    /**
     * The player a [Restriction.CANT_CAST] binds: its caster, or the one player the activation
     * chose. Null when that can't be told, which keeps the leaf in charge.
     */
    private fun bannedPlayer(playerId: EntityId, target: EffectTarget, targets: List<ChosenTarget>): EntityId? = when (target) {
        EffectTarget.Controller -> playerId
        is EffectTarget.ContextTarget, is EffectTarget.BoundVariable ->
            targets.mapNotNull { (it as? ChosenTarget.Player)?.playerId }.distinct().singleOrNull()
        else -> null
    }

    /** Whether "[banned] can't cast spells this turn" still denies them something — see [restrictionHasNoWindow]. */
    private fun castBanHasWindow(state: GameState, playerId: EntityId, banned: EntityId): Boolean =
        (state.isActiveTurnFor(banned) || state.isActiveTurnFor(playerId)) && state.step !in TURN_ENDING

    private val TURN_ENDING = setOf(Step.END, Step.CLEANUP)

    /** What one restriction of [restrictionShape] keeps the permanent (or player) from doing this turn. */
    private enum class Restriction { CANT_ATTACK, CANT_BLOCK, MUST_BLOCK, TAPPED_AND_LOCKED, CANT_CAST }

    /**
     * Whether [permanent] currently has an activated ability a lock would take away — printed,
     * keyword or granted ([StatePredicate.HasActivatedAbilities]) — or null when the catalog can't
     * evaluate it, which counts as having one, keeping the leaf in charge.
     */
    private fun hasActivatedAbility(
        state: GameState,
        playerId: EntityId,
        permanent: EntityId,
        intents: IntentCatalog,
    ): Boolean? {
        val predicates = intents.predicates ?: return null
        return predicates.matches(
            state,
            state.projectedState,
            permanent,
            GameObjectFilter.Any.withStatePredicate(StatePredicate.HasActivatedAbilities()),
            PredicateContext(controllerId = playerId),
        )
    }

    /**
     * Whether [effect] is the shape [restrictionHasNoWindow] judges: until-end-of-turn can't-attack
     * and can't-block restrictions (on a target, or on a plain battlefield group), a group's
     * can't-attack, a player's can't-cast-spells, or a tap of a target whose activated abilities
     * are locked until end of turn, with at most a counter on or a tap of the source beside them.
     * The AI reading audit asks it to know which activations have a window reading.
     */
    fun readsRestriction(effect: Effect): Boolean = restrictionShape(effect) != null

    /** In a player loop the controller of the inner effect is the opponent being visited. */
    fun bansEachOpponentThisTurn(effect: ForEachEffect): Boolean {
        if ((effect.space as? IterationSpace.Players)?.players != Player.EachOpponent) return false
        val ban = effect.body as? CantCastSpellsEffect ?: return false
        return ban.duration == Duration.EndOfTurn && ban.target == EffectTarget.Controller
    }

    /** Player shroud and hexproof can answer a target on the stack, but never change a block. */
    fun shieldsPlayerThisTurn(effect: Effect): Boolean =
        effect is GrantEvasionKeywordEffect && effect.target == EffectTarget.Controller &&
            effect.duration == Duration.EndOfTurn && effect.keyword.name in SPENT_ONLY_AGAINST_TARGETING

    /** Defender handed to another creature until end of turn: it can't attack this turn. */
    private fun bansAttackWithDefender(leaf: Effect): Boolean = leaf is GrantKeywordEffect &&
        leaf.keyword == Keyword.DEFENDER.name && leaf.duration == Duration.EndOfTurn && leaf.target != EffectTarget.Self

    /**
     * The restrictions of [effect] and their targets, and whether it also puts a counter on its
     * source; null when anything else rides along, or when there is no restriction. A tap of a
     * target is read only beside the lock on that same target ([locksActivatedAbilities]): a bare
     * tapper buys a tap ability's use too, which this does not judge.
     */
    private fun restrictionShape(effect: Effect): RestrictionShape? {
        val restrictions = mutableListOf<Pair<Restriction, EffectTarget>>()
        val groupBlockLevers = mutableListOf<GroupFilter>()
        val groupAttackLevers = mutableListOf<GroupFilter>()
        val tapped = mutableListOf<EffectTarget>()
        var sideBenefit = false
        for (leaf in EffectWalker.leaves(effect)) {
            when {
                leaf is CantAttackEffect && leaf.duration == Duration.EndOfTurn -> restrictions += Restriction.CANT_ATTACK to leaf.target
                // "Enchanted creature gains defender until end of turn" (Gelid Shackles): the same ban.
                bansAttackWithDefender(leaf) -> restrictions += Restriction.CANT_ATTACK to (leaf as GrantKeywordEffect).target
                leaf is CantBlockEffect && leaf.duration == Duration.EndOfTurn -> restrictions += Restriction.CANT_BLOCK to leaf.target
                // "Target creature blocks this turn / this combat if able" (Peema Aether-Seer): a lure
                // drags an opposing creature into a block only in can't-block's own window, our turn
                // before blocks, on an untapped creature.
                leaf is MarkMustBlockEffect && (leaf.duration == Duration.EndOfTurn || leaf.duration == Duration.EndOfCombat) ->
                    restrictions += Restriction.MUST_BLOCK to leaf.target
                leaf is CantBlockGroupEffect && leaf.duration == Duration.EndOfTurn && isPlainBattlefieldGroup(leaf.filter) ->
                    groupBlockLevers += leaf.filter
                // "Creatures your opponents control block this turn if able, and you choose how those
                // creatures block" (Brutal Hordechief): a group lure and a take-over of the opponents'
                // block declaration both bend only a block still to come — can't-block's own window,
                // our turn before blocks, on the opposing creatures that are untapped.
                leaf is MustBlockGroupEffect && leaf.duration == Duration.EndOfTurn && isPlainBattlefieldGroup(leaf.filter) ->
                    groupBlockLevers += leaf.filter
                takesOverOpposingBlocks(leaf) -> groupBlockLevers += GroupFilter.AllCreaturesOpponentsControl
                // "Target player can't cast spells this turn, and creatures that player controls
                // can't attack this turn" (Oriss, Samite Guardian's Grandeur): a lock on a player's
                // turn, worth something only while that turn's casting or attack is still ahead.
                leaf is CantCastSpellsEffect && leaf.duration == Duration.EndOfTurn -> restrictions += Restriction.CANT_CAST to leaf.target
                leaf is ForEachEffect && bansEachOpponentThisTurn(leaf) ->
                    restrictions += Restriction.CANT_CAST to EffectTarget.PlayerRef(Player.EachOpponent)
                leaf is CantAttackGroupEffect && leaf.duration == Duration.EndOfTurn -> groupAttackLevers += leaf.filter
                locksActivatedAbilities(leaf) -> restrictions += Restriction.TAPPED_AND_LOCKED to (leaf as GrantStaticAbilityEffect).target
                leaf is AddCountersEffect && leaf.target == EffectTarget.Self -> sideBenefit = true
                leaf is TapUntapEffect && leaf.tap && leaf.target == EffectTarget.Self -> Unit
                leaf is TapUntapEffect && leaf.tap -> tapped += leaf.target
                else -> return null
            }
        }
        val locked = restrictions.filter { it.first == Restriction.TAPPED_AND_LOCKED }.map { it.second }
        if (locked.toSet() != tapped.toSet()) return null
        return if (restrictions.isEmpty() && groupBlockLevers.isEmpty() && groupAttackLevers.isEmpty()) null
        else RestrictionShape(restrictions, groupBlockLevers, sideBenefit, groupAttackLevers)
    }

    /** "You choose which creatures your opponents block with this turn / this combat", and nothing else. */
    private fun takesOverOpposingBlocks(leaf: Effect): Boolean =
        leaf is ControlCombatDeclarationsEffect && leaf.declarations == setOf(CombatDeclaration.BLOCKERS) &&
            leaf.declaringPlayers != Player.You

    /** A [isPlainBattlefieldGroup] of permanents we control and nothing else's — "creatures you control". */
    private fun isOurPlainGroup(group: GroupFilter): Boolean =
        isPlainBattlefieldGroup(group) && group.baseFilter.anyOf.isEmpty() &&
            group.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou

    private fun landManaReplacement(effect: Effect): ReplaceLandManaColor? =
        (effect as? GrantStaticAbilityEffect)?.takeIf {
            it.duration == Duration.EndOfTurn && it.target == EffectTarget.Controller
        }?.ability as? ReplaceLandManaColor

    // Mana fixing needs one of our lands, mana denial one of theirs. With no untapped
    // match, wait until a land enters or untaps before spending the spell or a discard.
    private fun noLandToChange(effect: Effect, state: GameState, playerId: EntityId, intents: IntentCatalog): Boolean {
        val replacement = landManaReplacement(effect) ?: return false
        val lands = groupMembers(state, state.projectedState, playerId, GroupFilter(replacement.filter),
            null, intents, creaturesOnly = false) ?: return false
        return lands.none { land ->
            val controller = state.projectedState.getController(land) ?: return@none false
            val relevant = if (replacement.produces == null) controller == playerId else state.isOpponentOf(playerId, controller)
            relevant && state.getEntity(land)?.has<TappedComponent>() == false
        }
    }

    private fun grantsSacrificeForMana(effect: GrantActivatedAbilityToGroupEffect): Boolean =
        effect.duration == Duration.EndOfTurn && isOurPlainGroup(effect.filter) &&
            effect.ability.isManaAbility && effect.ability.cost == AbilityCost.SacrificeSelf

    private fun isPlainNamedGroup(group: GroupFilter): Boolean =
        isPlainBattlefieldGroup(group) && group.baseFilter.anyOf.isEmpty() && group.baseFilter.controllerPredicate == null &&
            group.baseFilter.cardPredicates.any { it is com.wingedsheep.sdk.scripting.predicates.CardPredicate.NameEquals }

    /** A group [groupMembers] can enumerate: battlefield-wide, with no resolution-time binding. */
    private fun isPlainBattlefieldGroup(group: GroupFilter): Boolean =
        group.scope is Scope.Battlefield && group.chosenSubtypeKey == null &&
            !group.excludeTarget && !group.excludeTriggeringEntity

    /** What [restrictionShape] found: targeted restrictions, group can't-blocks, a source counter, and group can't-attacks. */
    private data class RestrictionShape(
        val restrictions: List<Pair<Restriction, EffectTarget>>,
        val groupBlockLevers: List<GroupFilter>,
        val sideBenefit: Boolean,
        val groupAttackLevers: List<GroupFilter>,
    )

    private fun grantsLandwalk(leaf: GrantStaticAbilityEffect): Boolean =
        leaf.duration == Duration.EndOfTurn && (leaf.ability as? CantBeBlockedIfDefenderControls)?.landwalk == true

    private fun preventsRegenerationOnDamage(leaf: Effect): Boolean =
        leaf is GrantStaticAbilityEffect && leaf.duration == Duration.EndOfTurn && leaf.target == EffectTarget.Self &&
            (leaf.ability as? CreaturesDamagedBySourceAreDoomed)?.cantBeRegenerated == true

    private fun damagedEarlier(leaf: ForEachEffect): GroupFilter? {
        val group = (leaf.space as? IterationSpace.Group)?.filter ?: return null
        if (StatePredicate.WasDealtDamageBySourceThisTurn !in group.baseFilter.statePredicates) return null
        return group.takeIf { EffectWalker.leaves(leaf.body).singleOrNull() == CantBeRegeneratedEffect(EffectTarget.IterationEntity) }
    }

    /**
     * "Can block an additional creature" (any number, as though it had reach) granted for the
     * turn — a static whose intent reading is [IntentTag.EXTRA_BLOCKING].
     */
    private fun grantsExtraBlocks(leaf: GrantStaticAbilityEffect): Boolean =
        IntentTag.EXTRA_BLOCKING in CardIntentAnalyzer.staticTags(leaf.ability)

    /** "Its activated abilities can't be activated this turn", granted to the permanent it names. */
    private fun locksActivatedAbilities(leaf: Effect): Boolean =
        leaf is GrantStaticAbilityEffect && leaf.duration == Duration.EndOfTurn && leaf.target != EffectTarget.Self &&
            (leaf.ability as? PreventActivatedAbilities)?.filter?.statePredicates?.contains(StatePredicate.IsSource) == true

    /** Whether a can't-block on an opposing [creature] still keeps it out of a block this turn. */
    private fun opposingCanStillBeBlockedOut(state: GameState, creature: EntityId, untaps: Boolean = false): Boolean {
        val entity = state.getEntity(creature) ?: return false
        if (!untaps && entity.has<TappedComponent>()) return false
        return when (state.step) {
            in UNTIL_ATTACKERS_DECLARED -> true
            Step.DECLARE_ATTACKERS -> state.getBattlefield().any { state.getEntity(it)?.has<AttackingComponent>() == true }
            else -> false
        }
    }

    /**
     * Whether everything [ability] buys is an until-end-of-turn grant on creatures — the shape
     * whose whole value has to be spent in a fight this turn. Read by `Strategist`'s
     * planned-attack floor ([com.wingedsheep.ai.engine.AiProfile.activatedPumpsNeedAPlannedAttack]).
     */
    fun buysOnlyExpiringCreatureGrants(ability: ActivatedAbility): Boolean =
        // An animation is left out: the land it animates is in no planned attack until it is a creature.
        !ability.isManaAbility &&
            expiringPayoffs(ability.effect)?.all { it.kind == PayoffKind.CREATURE && !it.animates } == true

    private enum class GroupWindow { ATTACK_TAX, SELF_SHIELD, ATTACKERS, BLOCK_TAX, TARGETING, PROTECTION, GRAVEYARD, NEXT_ROLL }
    private val MAIN_STEPS = setOf(Step.PRECOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

    // Read a permission and the accompanying replacement as a unit. The exile
    // rider on Magus of the Will is spent on the same turn as the permission.
    private fun groupActivationWindow(effect: Effect): GroupWindow? {
        if (effect is GrantStaticAbilityEffect && effect.duration == Duration.EndOfTurn &&
            (effect.ability as? com.wingedsheep.sdk.scripting.RollAdditionalDice)?.nextRollChosenByGrantor == true
        ) return GroupWindow.NEXT_ROLL
        val pump = storedGroupPump(effect)
        if ((pump?.space as? IterationSpace.Group)?.filter == GroupFilter.AttackingCreatures) {
            return GroupWindow.ATTACKERS
        }
        if (EffectWalker.leaves(effect).let { leaves ->
                leaves.isNotEmpty() && leaves.all {
                    it is GrantPlayerProtectionEffect && it.duration == Duration.EndOfTurn && it.fromPlayer != null
                }
            }) return GroupWindow.PROTECTION
        if (effect is GrantStaticAbilityEffect && effect.duration == Duration.EndOfTurn &&
            effect.ability is AttackTax
        ) return GroupWindow.ATTACK_TAX
        if (effect is PreventDamageEffect && effect.direction == PreventionDirection.FromTarget &&
            effect.target == EffectTarget.Self && effect.preventDamage && effect.amount != null &&
            effect.duration == Duration.EndOfTurn
        ) return GroupWindow.SELF_SHIELD
        if (effect is GrantStaticAbilityEffect && effect.duration == Duration.EndOfTurn &&
            effect.ability is BlockTax
        ) return GroupWindow.BLOCK_TAX
        if (effect is ForEachEffect) {
            val keys = EffectWalker.leaves(effect.body).map { leaf ->
                if (leaf !is GrantStaticAbilityEffect || leaf.duration != Duration.EndOfTurn) return null
                (leaf.ability as? RemoveKeywordStatic)?.keyword ?: return null
            }
            if (Keyword.SHROUD.name in keys && Keyword.HEXPROOF.name in keys) return GroupWindow.TARGETING
        }
        if (effect !is CompositeEffect) return null
        val leaves = EffectWalker.leaves(effect)
        if (leaves.size == 2 && leaves.any {
                it is GrantStaticAbilityEffect && it.duration == Duration.EndOfTurn && it.ability is MayCastFromGraveyard
            } && leaves.any {
                it is GrantReplacementEffectEffect && it.duration == Duration.EndOfTurn &&
                    (it.replacement as? RedirectZoneChange)?.newDestination == Zone.EXILE
            }) return GroupWindow.GRAVEYARD
        return null
    }

    fun readsGroupActivationWindow(effect: Effect): Boolean =
        groupActivationWindow(effect) != null || storedGroupPump(effect) != null

    // A visit roll at the start of main has no stack window. For spells and abilities
    // wait until the chosen roller actually commits a roll.
    private fun rollPending(state: GameState, roller: EntityId, intents: IntentCatalog): Boolean {
        if (state.step == Step.DRAW && state.isActiveTurnFor(roller) &&
            state.controlledBattlefield(roller).any { state.projectedState.hasSubtype(it, "Attraction") }
        ) return true
        return state.stack.any { id ->
            val entity = state.getEntity(id) ?: return@any false
            val controller = entity.get<TriggeredAbilityOnStackComponent>()?.controllerId
                ?: entity.get<ActivatedAbilityOnStackComponent>()?.controllerId
                ?: entity.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()?.casterId
                ?: return@any false
            controller == roller && IntentTag.ROLL_DICE in intents.forStackObject(entity)?.tags.orEmpty()
        }
    }

    private fun marksItsOwnDamage(effect: ForEachEffect): Boolean {
        val body = EffectWalker.leaves(effect.body)
        val mark = body.firstOrNull() as? MarkExileOnDeathEffect ?: return false
        val damage = body.lastOrNull() as? DealDamageEffect ?: return false
        return body.size == 2 && mark.duration == Duration.EndOfTurn && damage.target == mark.target
    }

    private fun retaliatesAgainstDamage(effect: ForEachEffect): Boolean {
        if (effect.space !is IterationSpace.Group) return false
        val grant = EffectWalker.leaves(effect.body).singleOrNull() as? GrantTriggeredAbilityEffect ?: return false
        val trigger = grant.ability.trigger as? EventPattern.DealsDamageEvent ?: return false
        return grant.duration == Duration.EndOfTurn &&
            trigger.recipient == Recipient.Player(Player.ControllerOfGrantingSource) &&
            EffectWalker.leaves(grant.ability.effect).any { it is SacrificeTargetEffect }
    }

    private enum class Transfer { SWAP, FORCE_BLOCKS }

    // Individual iterations of the same exchange must share a timing decision.
    private fun combatTransfer(effect: Effect): Transfer? {
        if (effect !is CompositeEffect) return null
        val leaves = EffectWalker.leaves(effect)
        val groups = leaves.filterIsInstance<ForEachEffect>()
        if (groups.isEmpty()) return null
        val body = groups.flatMap { EffectWalker.leaves(it.body) }
        // Both branches of a rolled choice between forcing and controlling blocks
        // need attackers on the battlefield and blockers still undeclared.
        if (leaves.any { it is RollDiceEffect } && leaves.any(::takesOverOpposingBlocks) &&
            body.any { it is MarkMustBlockEffect && it.duration == Duration.EndOfTurn }
        ) return Transfer.FORCE_BLOCKS
        if (groups.size < 2) return null
        if (body.none { it is GiveControlToTargetPlayerEffect && it.duration == Duration.EndOfTurn }) return null
        return when {
            body.any { it is MarkMustBlockEffect && it.duration == Duration.EndOfTurn } -> Transfer.FORCE_BLOCKS
            body.any { it is GainControlEffect && it.duration == Duration.EndOfTurn } &&
                body.any { it is GrantKeywordEffect && it.keyword == Keyword.HASTE.name } -> Transfer.SWAP
            else -> null
        }
    }

    private fun animatesAllLands(effect: Effect) = effect is MassAnimateEffect &&
        effect.filter == GameObjectFilter.Land && effect.duration == Duration.EndOfTurn

    /** A team-wide menace grant and its conditional blocking ban share the same pre-blockers window. */
    private fun blockDenial(effect: Effect): GroupFilter? {
        if (effect is CantBlockGroupEffect && effect.duration == Duration.EndOfTurn &&
            isPlainBattlefieldGroup(effect.filter)
        ) return effect.filter
        if (effect !is CompositeEffect || effect.effects.size != 2) return null
        val each = effect.effects.first() as? ForEachEffect ?: return null
        val group = (each.space as? IterationSpace.Group)?.filter ?: return null
        val grant = each.body as? GrantKeywordEffect ?: return null
        val gate = effect.effects.last() as? GatedEffect ?: return null
        val ban = gate.then as? CantBlockGroupEffect ?: return null
        return group.takeIf {
            group == GroupFilter.AllCreatures && grant.keyword == Keyword.MENACE.name &&
                grant.duration == Duration.EndOfTurn && grant.target == EffectTarget.IterationEntity &&
                gate.otherwise == null && ban.filter == group && ban.duration == Duration.EndOfTurn
        }
    }

    /** A temporary grant on a newly animated permanent expires with that body. */
    internal fun animationGrantTarget(effect: Effect): EffectTarget? = when (effect) {
        is GrantActivatedAbilityEffect -> effect.target.takeIf { effect.duration == Duration.EndOfTurn }
        is GrantTriggeredAbilityEffect -> effect.target.takeIf { effect.duration == Duration.EndOfTurn }
        is GrantStaticAbilityEffect -> effect.target.takeIf { effect.duration == Duration.EndOfTurn }
        else -> null
    }

    /**
     * Whether [effect] has an end-of-turn timing reading at all — every shape [holds] and
     * [castBuysNothing] can judge under some profile flag. With [creatureGrants] false the
     * creature-grant kind is left out, which is what a *spell* gets: [castBuysNothing] reads a
     * grant only when the whole spell is one ([readsSpellKeywordGrant], which the audit asks of the
     * spell); a pump spell's reading is [HoldPolicy]'s combat-trick tag instead. [source] is the
     * card an activated ability is printed on, which [PayoffKind.RETYPE] reads; [holds] resolves
     * the same card off the activation's source.
     *
     * Read only by the AI card-reading audit (`just ai-reading-audit`); nothing decides on it.
     */
    fun hasExpiringReading(effect: Effect, creatureGrants: Boolean, source: CardDefinition? = null): Boolean {
        if (!creatureGrants && animatesAllLands(effect)) return true
        if (landManaReplacement(effect) != null) return true
        if (effect is GrantActivatedAbilityToGroupEffect && grantsSacrificeForMana(effect)) return true
        if (!creatureGrants && blockDenial(effect) != null) return true
        if (!creatureGrants && combatTransfer(effect) != null) return true
        if (!creatureGrants && effect is ForEachEffect &&
            (marksItsOwnDamage(effect) || retaliatesAgainstDamage(effect))
        ) return true
        if (creatureGrants && permitsTargetingSource(effect)) return true
        val payoffs = expiringPayoffs(effect, readShrinks = true, readBorrows = true, source = source) ?: return false
        // A spell's shield is not read either: [castBuysNothing] asks only about shrinks.
        return creatureGrants || payoffs.none { it.kind in DEFERRABLE }
    }

    fun permitsTargetingSource(effect: Effect): Boolean =
        effect is GrantStaticAbilityEffect && effect.duration == Duration.EndOfTurn &&
            (effect.ability as? SuppressTargetingKeywordForGroup)?.let {
                it.keyword == Keyword.SHROUD && StatePredicate.IsSource in it.filter.baseFilter.statePredicates
            } == true

    /**
     * [canStillFight] for a grant that does not come from an activation — no source of ours taps
     * to pay for it. The yes/no half of
     * [com.wingedsheep.ai.engine.AiProfile.holdUnusablePumps] reads it.
     */
    fun creatureCanStillFight(state: GameState, playerId: EntityId, creature: EntityId): Boolean =
        canStillFight(state, state.projectedState, playerId, creature, sourceId = creature, sourceTaps = false)

    /**
     * Whether [creature] can still be in a fight this turn that a grant on it would change.
     *
     * Read off the step, from the seat of whoever is asking:
     *
     *  - **Our turn, before attackers are declared** — it can attack. Whether it *should* is the
     *    leaf's question, not this one's.
     *  - **Our turn, attackers declared, damage not yet dealt** — it is attacking.
     *  - **Their turn, before blockers are declared** — it can block, and once their attack is
     *    known there is something to block.
     *  - **Their turn, blockers declared** — it is blocking.
     *
     * The combat damage step and everything after it is never a fight: priority there comes after
     * the damage (CR 510.2–510.3). An additional combat phase later in the turn is a shape this
     * does not try to see.
     *
     * A [keyword] in [MATTERS_ONLY_WHEN_BLOCKED] narrows the attacking side: first strike,
     * deathtouch, indestructible and trample change nothing about an attacker no one blocks. So
     * before blocks it must have a blocker to fear — an untapped opposing creature that can block
     * it — and once blockers are declared it must actually be blocked. A pump, double strike and
     * lifelink keep the wider reading: each still changes the damage an unblocked attacker deals.
     * Off a live game: Leonardo, Leader in Blue buying first strike in the declare-attackers step
     * with every opposing creature tapped, with the mana for a removal spell.
     */
    private fun canStillFight(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        creature: EntityId,
        sourceId: EntityId?,
        sourceTaps: Boolean,
        keyword: String? = null,
        /**
         * The payoff *makes* [creature] a creature ("until end of turn, this land becomes a 2/1"):
         * it is not one yet, so it is judged as the creature it is about to be: untapped, before
         * attackers are declared (or, on their turn, with their attack still to block). Summoning
         * sickness is left to the leaf — the animation may grant haste (Avalanche Caller), or a lord
         * may once it is a creature — so a fresh land counts as able to attack, the generous side.
         */
        animates: Boolean = false,
        /**
         * The payoff is spent only by [creature] dealing combat damage to a player — see
         * [PayoffKind.CONNECT]. A blocker never does, so their turn has no fight for it, and once
         * blockers are declared a blocked attacker connects only with trample.
         */
        connects: Boolean = false,
        /**
         * The payoff only lets [creature] block more attackers ("can block an additional creature
         * this turn"). An attacker never blocks, so our own turn has no fight for it; on theirs it
         * is spent while blockers are still to be declared — and once their attack is known, only
         * when more than one creature attacks, since a single attacker needs no extra block.
         */
        blocks: Boolean = false,
        /**
         * The payoff only lets [creature] attack ("loses defender until end of turn"). A blocker
         * never needed it — defender doesn't stop a block — so their turn has no fight for it; on
         * ours it is spent only while attackers are still to be declared, by an untapped creature
         * that the ability doesn't tap, isn't summoning sick and isn't kept home by another
         * restriction — the defender it is about to lose aside.
         */
        attacks: Boolean = false,
        /**
         * The same spell untaps [creature] as it grants the payoff (Vault Skyward): a tapped one is
         * judged as untapped — it can still block on their turn, or attack on ours before attackers
         * are declared. Read in the keyword-grant branch only; the other payoffs never set it.
         */
        untaps: Boolean = false,
    ): Boolean {
        val entity = state.getEntity(creature) ?: return false
        if (connects && !state.isActiveTurnFor(playerId)) return false
        if (attacks) {
            return state.isActiveTurnFor(playerId) && state.step in UNTIL_ATTACKERS_DECLARED &&
                projected.isCreature(creature) && !(sourceTaps && creature == sourceId) &&
                !entity.has<TappedComponent>() && !projected.cantAttack(creature) &&
                (!entity.has<SummoningSicknessComponent>() || projected.hasKeyword(creature, Keyword.HASTE) ||
                    projected.canAttackAsThoughHasty(creature))
        }
        if (blocks) {
            if (state.isActiveTurnFor(playerId) || !projected.isCreature(creature)) return false
            if (sourceTaps && creature == sourceId || entity.has<TappedComponent>()) return false
            return when (state.step) {
                in UNTIL_ATTACKERS_DECLARED -> true
                // Only attackers coming at us (or our planeswalkers/battles) can be blocked by our creature.
                Step.DECLARE_ATTACKERS -> state.getBattlefield().count { id ->
                    val defender = state.getEntity(id)?.get<AttackingComponent>()?.defenderId
                    defender != null && (defender == playerId || projected.getController(defender) == playerId)
                } > 1
                else -> false
            }
        }
        val tapsAway = sourceTaps && creature == sourceId
        if (animates && !projected.isCreature(creature)) {
            if (tapsAway || entity.has<TappedComponent>()) return false
            return if (state.isActiveTurnFor(playerId)) {
                state.step in UNTIL_ATTACKERS_DECLARED
            } else {
                when (state.step) {
                    in UNTIL_ATTACKERS_DECLARED -> true
                    Step.DECLARE_ATTACKERS -> state.getBattlefield().any { state.getEntity(it)?.has<AttackingComponent>() == true }
                    else -> false
                }
            }
        }
        if (!projected.isCreature(creature)) return false
        return if (state.isActiveTurnFor(playerId)) {
            val blockedOnly = keyword in MATTERS_ONLY_WHEN_BLOCKED
            when (state.step) {
                in UNTIL_ATTACKERS_DECLARED -> !tapsAway &&
                    (creature in CombatMath.getCreaturesThatCanAttack(state, projected, playerId) ||
                        untaps && CombatMath.canAttack(state, projected, playerId, creature, ignoreTapped = true) ||
                        // Granted haste is what lets a fresh creature attack at all (Goblin Motivator,
                        // Flowstone Channeler), so it is judged as the hasty creature it is about to be.
                        keyword == HASTE &&
                        CombatMath.canAttack(state, projected, playerId, creature, ignoreSummoningSickness = true)) &&
                    (!blockedOnly || couldBeBlocked(state, projected, playerId, creature))
                Step.DECLARE_ATTACKERS -> entity.has<AttackingComponent>() &&
                    (!blockedOnly || couldBeBlocked(state, projected, playerId, creature))
                in FIGHT_STILL_AHEAD -> entity.has<AttackingComponent>() &&
                    (!blockedOnly || entity.has<BlockedComponent>()) &&
                    (!connects || !entity.has<BlockedComponent>() || projected.hasKeyword(creature, TRAMPLE))
                else -> false
            }
        } else {
            when (state.step) {
                in UNTIL_ATTACKERS_DECLARED -> !tapsAway && (untaps || !entity.has<TappedComponent>())
                Step.DECLARE_ATTACKERS -> !tapsAway && (untaps || !entity.has<TappedComponent>()) &&
                    state.getBattlefield().any { state.getEntity(it)?.has<AttackingComponent>() == true }
                in FIGHT_STILL_AHEAD -> entity.has<BlockingComponent>()
                else -> false
            }
        }
    }

    /**
     * Whether any untapped creature of an opponent's can block [attacker] — the evasion check
     * [CombatMath.canBeBlockedBy] makes, which is a heuristic, not the full blocking rules.
     */
    private fun couldBeBlocked(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        attacker: EntityId,
    ): Boolean = state.getOpponents(playerId).any { opponent ->
        CombatMath.getOpponentUntappedCreatures(state, projected, opponent).any { blocker ->
            CombatMath.canBeBlockedBy(state, projected, attacker, blocker)
        }
    }

    /**
     * Whether a creature of ours a [PayoffKind.CONNECT] trigger watches can still deal combat
     * damage to a player this turn — [canStillFight]'s step reading with `connects` on — or null
     * when the catalog cannot evaluate the trigger's filter, which keeps the leaf in charge.
     */
    private fun connectorCanStillHit(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        payoff: Payoff,
        sourceId: EntityId?,
        sourceTaps: Boolean,
        intents: IntentCatalog,
    ): Boolean? {
        val filter = payoff.matching ?: return null
        val predicates = intents.predicates ?: return null
        val context = PredicateContext(controllerId = playerId)
        return projected.getBattlefieldControlledBy(playerId).any { id ->
            projected.isCreature(id) &&
                predicates.matches(state, projected, id, filter, context) &&
                canStillFight(state, projected, playerId, id, sourceId, sourceTaps, connects = true)
        }
    }

    /**
     * Whether a land-type change on [land] can still change anything this turn.
     *
     * Three ways, and a land outside them is one whose type no longer matters to anyone: an
     * untapped land of ours (fixing our own colors), an untapped land of theirs on *their* turn
     * (denying the mana they were about to spend), and any land at all while a landwalker of ours
     * can still attack through it. An opponent's land on our own turn is left out on purpose: the
     * only mana it denies is an instant they might cast into our turn, and the price was a creature
     * tapped through *their* whole turn — Dream Thrush, at 4 life.
     */
    private fun canStillMatter(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        land: EntityId,
    ): Boolean {
        val untapped = state.getEntity(land)?.has<TappedComponent>() == false
        val ours = projected.getController(land) == playerId
        val ourTurn = state.isActiveTurnFor(playerId)
        if (untapped && (ours || !ourTurn)) return true
        if (!ourTurn || state.step !in UNTIL_ATTACKERS_DECLARED) return false
        return CombatMath.getCreaturesThatCanAttack(state, projected, playerId).any { attacker ->
            projected.getKeywords(attacker).any { it in LANDWALK_KEYWORDS }
        }
    }

    /**
     * The permanents a payoff lands on, or null when this cannot tell — which keeps the leaf in
     * charge rather than guessing.
     */
    private fun affectedBy(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        target: EffectTarget?,
        sourceId: EntityId?,
        targets: List<ChosenTarget>,
    ): List<EntityId>? = when (target) {
        EffectTarget.Self -> sourceId?.let(::listOf)
        // "Enchanted creature gets +2/-2 until end of turn" (Flowstone Embrace): the Aura or
        // Equipment names its host, not a chosen target.
        EffectTarget.EnchantedCreature, EffectTarget.EnchantedPermanent, EffectTarget.EquippedCreature ->
            sourceId?.let { state.getEntity(it)?.get<AttachedToComponent>()?.targetId }
                ?.takeIf { it in state.getBattlefield() }?.let(::listOf)
        // A player-level grant ("you have hexproof until end of turn") has no creature to fight
        // with and no land to tap, and is not a shape this reads.
        EffectTarget.Controller -> null
        // A group pump ("creatures you control get +1/+1"). Our own creatures are the ones whose
        // fights we can spend it in, whatever else the group reaches.
        EffectTarget.IterationEntity -> projected.getBattlefieldControlledBy(playerId)
            .filter { projected.isCreature(it) }
        null -> null
        else -> targets.mapNotNull { (it as? ChosenTarget.Permanent)?.entityId }
            .filter { it in state.getBattlefield() }
            .ifEmpty { null }
    }

    /**
     * Whether a [PayoffKind.SHIELD] on [target] can still prevent damage this turn, or null when
     * the recipient cannot be told — which keeps the leaf in charge.
     *
     * A creature of ours is the same question as a pump on it: [canStillFight]. Our own life is
     * attacked only on the opponent's turn, until combat damage is dealt. A shield on anything else —
     * a planeswalker or battle of ours, anything of theirs — is a shape this does not judge, and
     * counts as spendable. Damage on the stack is [shieldFacesTheStack]'s, read before this.
     */
    private fun shieldCanStillPrevent(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        target: EffectTarget?,
        sourceId: EntityId?,
        targets: List<ChosenTarget>,
        sourceTaps: Boolean,
    ): Boolean? {
        val recipients = when (target) {
            EffectTarget.Self -> listOfNotNull(sourceId)
            EffectTarget.Controller -> listOf(playerId)
            // A group shield ("face-up nontoken creatures you control gain …", Whisperwood
            // Elemental): our own creatures other than the source, which pays for it with its life.
            EffectTarget.IterationEntity -> projected.getBattlefieldControlledBy(playerId)
                .filter { projected.isCreature(it) && it != sourceId }
            null -> emptyList()
            else -> targets.mapNotNull {
                when (it) {
                    is ChosenTarget.Permanent -> it.entityId
                    is ChosenTarget.Player -> it.playerId
                    else -> null
                }
            }
        }.ifEmpty { return null }
        return recipients.any { id ->
            when {
                id == playerId -> !state.isActiveTurnFor(playerId) &&
                    (state.step in UNTIL_ATTACKERS_DECLARED || state.step in FIGHT_STILL_AHEAD)
                id in state.getBattlefield() && projected.getController(id) == playerId && projected.isCreature(id) ->
                    canStillFight(state, projected, playerId, id, sourceId, sourceTaps)
                else -> true
            }
        }
    }

    /**
     * Whether a [PayoffKind.SILENCE] can still stop damage this turn, or null when it silences a
     * source this does not judge — which keeps the leaf in charge.
     *
     * Damage that does not use the stack is combat damage; a spell or ability that would deal it
     * releases the floor before this is asked ([shieldFacesTheStack]). So off the stack a silence is
     * spent only on an opposing creature that still has a fight this turn — [opposingCanStillFight],
     * the same test a shrink on their creature takes. A source chosen on resolution ([target] null)
     * can be any of theirs; a targeted one must be the one it names. Silencing a creature of our own
     * (Moonlight Geist's "dealt by this creature") is not a shape this reads.
     */
    private fun silenceCanStillPrevent(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        payoff: Payoff,
        sourceId: EntityId?,
        targets: List<ChosenTarget>,
        intents: IntentCatalog,
    ): Boolean? {
        val silenced = when (payoff.target) {
            null -> state.getBattlefield().filter { id ->
                val controller = projected.getController(id)
                controller != null && controller != playerId
            }
            EffectTarget.Self -> listOfNotNull(sourceId)
            else -> targets.mapNotNull { (it as? ChosenTarget.Permanent)?.entityId }.ifEmpty { return null }
        }
        if (silenced.any { it in state.getBattlefield() && projected.getController(it) == playerId }) return null
        val filter = payoff.matching
        val context = PredicateContext(controllerId = playerId)
        return silenced.any { id ->
            opposingCanStillFight(state, projected, playerId, id) &&
                (filter == null || intents.predicates?.matches(state, projected, id, filter, context) != false)
        }
    }

    /**
     * Whether [creature]'s card carries an ability beyond its keywords — activated, triggered or
     * static — that losing all abilities could still stop this turn. Unknown counts as yes.
     */
    private fun hasAbilities(state: GameState, creature: EntityId, intents: IntentCatalog): Boolean {
        val name = state.getEntity(creature)?.get<CardComponent>()?.name ?: return true
        val script = intents.definition(name)?.script ?: return true
        return script.activatedAbilities.isNotEmpty() || script.triggeredAbilities.isNotEmpty() ||
            script.staticAbilities.isNotEmpty()
    }

    /** Whether paying for [ability] taps its own source — `{T}` in the cost, or "Tap it." on resolution. */
    private fun tapsItsSource(ability: ActivatedAbility): Boolean {
        fun costTaps(cost: AbilityCost): Boolean = when (cost) {
            AbilityCost.Tap -> true
            is AbilityCost.Composite -> cost.costs.any(::costTaps)
            else -> false
        }
        return costTaps(ability.cost) || EffectWalker.leaves(ability.effect).any {
            it is TapUntapEffect && it.tap && it.target == EffectTarget.Self
        }
    }

    /**
     * The toughness every [PayoffKind.SHRINK] in [payoffs] takes from its target, summed per target —
     * "-2/-2, and if kicked another -X/-X" lands both on one creature, and only together do they
     * say whether it dies. A counted loss ([Payoff.toughnessModifier]: Defile's Swamps, Feeding
     * Frenzy's Zombies, Bloodthirsty Ogre's devotion counters, an announced X) is resolved against
     * [state] as the engine would resolve it, from [sourceId]'s seat with [targets] and [xValue].
     *
     * Null — leave the cast to the leaf — when a counted loss comes out at nothing: that is an amount
     * this board cannot see yet (an X not announced, cards exiled as a cost, a count captured as
     * the spell is cast), never a shrink the reader can call wasted. A count that cannot be
     * resolved at all is null for the same reason.
     *
     * The count is read before the effect resolves. That is exact only because [expiringPayoffs]
     * fails any effect with a leaf that is not a payoff: a rider that ran first (Nightmare's
     * Thirst's life gain) could raise the count, and judging it early would undercount a kill.
     */
    private fun shrinkLosses(
        state: GameState,
        playerId: EntityId,
        payoffs: List<Payoff>,
        sourceId: EntityId?,
        targets: List<ChosenTarget>,
        xValue: Int?,
        intents: IntentCatalog,
    ): Map<EffectTarget?, Int>? {
        val shrinks = payoffs.filter { it.kind == PayoffKind.SHRINK }
        if (shrinks.isEmpty()) return emptyMap()
        val context by lazy {
            EffectContext(sourceId = sourceId, controllerId = playerId, targets = targets, xValue = xValue)
        }
        val losses = mutableMapOf<EffectTarget?, Int>()
        for (shrink in shrinks) {
            val loss = shrink.toughnessModifier?.let { modifier ->
                val amounts = intents.predicates?.amounts ?: return null
                val resolved = try {
                    -amounts.evaluate(state, modifier, context)
                } catch (_: RuntimeException) {
                    return null
                }
                resolved.takeIf { it > 0 } ?: return null
            } ?: shrink.toughnessLoss
            // A toughness raise (the "-1/+1" of "+1/-1 or -1/+1", Pemmin's Aura) is the other branch of
            // a choice, so it never cancels the loss beside it.
            losses.merge(shrink.target, loss.coerceAtLeast(0), Int::plus)
        }
        return losses
    }

    /**
     * Whether a shrink that takes [toughnessLoss] toughness off [creature] kills it — the one way a
     * shrink buys something that outlives the turn. Marked damage counts, as the state-based action
     * will count it (CR 704.5g).
     */
    private fun killedBy(state: GameState, projected: ProjectedState, creature: EntityId, toughnessLoss: Int): Boolean {
        val toughness = projected.getToughness(creature) ?: return false
        val damage = state.getEntity(creature)?.get<DamageComponent>()?.amount ?: 0
        return toughness - damage - toughnessLoss <= 0
    }

    /**
     * Whether an **opposing** creature can still be in a fight this turn that a shrink on it would
     * change — [canStillFight] from the other side of the table.
     *
     *  - **Our turn**: it can block. Before our attack that is any untapped creature of theirs while
     *    a creature of ours can still attack — with none, there is no attack for it to block; once
     *    attackers are declared it needs an attacker to block, and once blocks are in it must be
     *    blocking. A tapped one stays tapped until *their* untap step, so it fights nothing here.
     *  - **Their turn**: it can attack. Before their attack that is any untapped creature; once
     *    attackers are declared it must be attacking.
     *
     * The position that asked for it (2026-10-15, game `3f847e6d`, turn 8): Proft, Sinister
     * Mastermind discarded from hand in our own declare-attackers step, after we declared no attack,
     * to give an opposing 2/4 -3/-1 that wore off in cleanup.
     */
    private fun opposingCanStillFight(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        creature: EntityId,
    ): Boolean {
        if (!projected.isCreature(creature)) return false
        val entity = state.getEntity(creature) ?: return false
        val untapped = !entity.has<TappedComponent>()
        return if (state.isActiveTurnFor(playerId)) {
            when (state.step) {
                in UNTIL_ATTACKERS_DECLARED -> untapped &&
                    CombatMath.getCreaturesThatCanAttack(state, projected, playerId).isNotEmpty()
                Step.DECLARE_ATTACKERS -> untapped &&
                    state.getBattlefield().any { state.getEntity(it)?.has<AttackingComponent>() == true }
                in FIGHT_STILL_AHEAD -> entity.has<BlockingComponent>()
                else -> false
            }
        } else {
            when (state.step) {
                in UNTIL_ATTACKERS_DECLARED -> untapped
                in FIGHT_STILL_AHEAD -> entity.has<AttackingComponent>()
                else -> false
            }
        }
    }

    /** What an end-of-turn payoff is bought for — see [nothingCanSpend]. */
    private enum class PayoffKind {
        CREATURE,
        LAND,
        CREATURE_TYPE,

        /**
         * The colors of a group of creatures set until end of turn — "all creatures become black"
         * (Nightcreep). Which creatures can block or be blocked, and what protection stops, changes
         * with them, so it is spent only while one of those creatures has a fight left this turn.
         */
        COLOR,

        /**
         * "Prevent all combat damage that would be dealt to and dealt by target creature this turn"
         * (Cephalid Illusionist, Maze of Ith): the creature is taken out of this turn's fight, so it
         * is spent only while that creature — ours or theirs — still has one. Best raised once blocks
         * show which fight that is, so it waits for them as a [SILENCE] does.
         */
        ISOLATE,

        /**
         * A stat loss on a creature that is not the source — "target creature gets -3/-1 until end
         * of turn". It buys something only if it kills ([killedBy]) or if the creature it shrinks
         * still has a fight to shrink it in ([opposingCanStillFight]). Read only under
         * [com.wingedsheep.ai.engine.AiProfile.refuseWastedPayoffs].
         */
        SHRINK,

        /**
         * A base power/toughness **set** until end of turn on a creature that is not the source —
         * "target creature has base power and toughness 1/1 until end of turn" (Perfected Theory).
         * Read exactly like [SHRINK]: it outlives the turn only if it kills, and otherwise buys
         * something only in a fight its creature can still be in — on either side of the table, so
         * the same reading covers the mode that turns our own creature into a 4/5. Without a fight
         * left, the set wears off in cleanup having changed nothing (2026-11-02 user report: the AI
         * made an opposing creature 1/1 "whenever it feels like it, achieving nothing").
         *
         * The kill test swaps the creature's projected base toughness for the new one and keeps
         * everything layered on top — +1/+1 counters, pumps, anthems — then reads marked damage.
         * Reading the new base alone called "0/0" a kill on a 2/2 with a +1/+1 counter, which
         * stays a 1/1 (2026-11-04 user report: Multiply by Zero cast on countered creatures it
         * could not kill).
         */
        SET_BASE,

        /**
         * A creature's types set until end of turn on a creature that is not the source, where the
         * source card's own blocking restriction names the type ([TypeEvasion]) — "target creature
         * becomes a Coward until end of turn" beside "Cowards can't block Warriors" (Boldwyr
         * Intimidator, Kargan Intimidator), "… becomes a Warrior". On that card the new type's
         * whole payoff is what it changes in this turn's combat — a blocker kept off an attacker,
         * an attacker no longer blockable — and it kills nothing, so it is judged as a [SET_BASE]
         * that sets no toughness: spent only in a fight its creature can still be in, on either
         * side of the table, and wasted once the turn has none. Read with the shrinks, under
         * [com.wingedsheep.ai.engine.AiProfile.refuseWastedPayoffs]. A retype the source's statics
         * don't name (Mordenkainen's Polymorph, Wild Shape, Secret Identity) is not collected: what
         * that type is for is the board's question, not the fight's.
         */
        RETYPE,

        /**
         * A keyword taken away until end of turn from permanents that are not the source —
         * "creatures your opponents control lose hexproof and indestructible until end of turn"
         * (Bonds of Mortality), "target creature loses flying until end of turn". Read with the
         * shrinks, as the other opponent-side debuff, under
         * [com.wingedsheep.ai.engine.AiProfile.refuseWastedPayoffs]. What it buys is the removal or
         * the fight that now lands, which only the leaf's simulation of the turn's plays can price,
         * so the one window this calls structurally empty is a strip of a keyword nothing it reaches
         * has: it changes nothing at all. Over a group it carries the group's filter
         * ([Payoff.group]), judged on the permanents that filter holds now.
         */
        STRIP,

        /**
         * A block requirement on a creature that is not the source, gone at cleanup or with this
         * combat — "target creature blocks this turn if able" (Academic Dispute, Timely
         * Interference's kicker, Hustle) — or its mirror, a block ban for the turn ("target
         * creature can't block this turn", Stun). The other opponent-side combat lever: it drags
         * their creature into a block of our attacker, or keeps it out of one, so it buys something
         * only on our turn, before
         * blocks, on an untapped opposing creature that still has an attack of ours to meet
         * ([opposingCanStillBeBlockedOut]) — the window [restrictionHasNoWindow] gives the same
         * lure on an activation. On our own creature, or on their turn, it changes nothing. Read
         * with the shrinks, under [com.wingedsheep.ai.engine.AiProfile.refuseWastedPayoffs].
         */
        LURE,

        /** A block requirement on our attacker, spent before blockers are declared (Bloodscent). */
        MUST_BE_BLOCKED,

        /**
         * An attack requirement for the turn on a creature that is not the source — "target
         * creature attacks this turn if able" (Hustle's first half). It drags an opposing creature
         * into an attack its controller didn't choose, which only exists on their turn before
         * attackers are declared, on a creature that could attack and isn't already required to
         * ([ForcedAttackWindow.canStillBeForcedToAttack]). On our own creature it forces nothing
         * we couldn't choose; on our turn, or after their attack, "this turn" binds no attack of
         * theirs. Read with the shrinks, like [LURE], its blocking twin.
         */
        FORCED_ATTACK,

        /** Stop an upcoming attack, even one the creature was required to make. */
        PREVENT_ATTACK,

        /**
         * Control of a creature until end of turn — "gain control of target creature until end of
         * turn" (Threaten, Involuntary Employment, Sibling Rivalry). It goes home at cleanup, so it
         * buys only what the creature does before then: an attack or a block on our side, or a fight
         * it is pulled out of on theirs. Once the last combat damage of the turn is dealt there is
         * none left, and a borrow is spent on nothing — unless a sacrifice outlet of ours can turn
         * it into something permanent. Read only under
         * [com.wingedsheep.ai.engine.AiProfile.borrowedCreaturesGoHome].
         */
        BORROW,

        /**
         * A damage shield that ends at cleanup — "prevent the next 1 damage that would be dealt to
         * any target this turn" (Samite Healer, Abuna Acolyte, Benevolent Ancestor). Its payoff
         * is damage that does not happen, so it buys something only while damage can still come
         * to its recipient this turn: a fight the creature is in, an attack on us, or a spell or
         * ability on the stack (which releases the floor outright — see [shieldFacesTheStack]). Raised before it is needed,
         * it is the same shield raised later — at the same cost, with the source still untapped
         * to block in between. Read with the grants, under
         * [com.wingedsheep.ai.engine.AiProfile.refuseUnspendableGrants].
         */
        SHIELD,

        /**
         * Damage a **source** would deal is prevented until end of turn, whatever it would hit —
         * "prevent all damage that would be dealt this turn by a source of your choice" (Mourner's
         * Shield, Burrenton Forge-Tender) or "…by target creature" (Safeguard, Lady Evangela): a
         * [PreventionDirection.FromTarget] shield. The mirror of [SHIELD]: its payoff is damage that
         * does not happen, judged from the source's side — an opposing creature that can still
         * fight ([silenceCanStillPrevent]), or anything on the stack. With the source chosen on
         * resolution, the window after blocks is strictly better than any before it, so the
         * deferral waits for blocks ([holds]).
         */
        SILENCE,

        /**
         * An until-end-of-turn global trigger that fires when creatures of ours matching a filter
         * deal combat damage to a player — "until end of turn, whenever one or more Gorgons and/or
         * Snakes you control deal combat damage to a player, that player loses half their life"
         * (Aphelia, Viper Whisperer), the shape of The Raven's Warning's chapter II, Jace, Cunning
         * Castaway's +1 and Mistway Spy's turned-face-up trigger. A loyalty ability carrying it is
         * never refused on it ([holds]): the loyalty is permanent. Whatever its trigger does, it is
         * spent only by one of those creatures connecting in this turn's combat, so it is
         * [PayoffKind.CREATURE]'s fight read from the attacker's side alone ([canStillFight] with
         * `connects`): on our turn, a matching creature that can still attack, or an attacker not
         * blocked (or trampling over). Their turn, our second main and the end step have none.
         * Blocks show who connects and the trigger changes no declaration, so the deferral waits
         * for them ([holds]).
         */
        CONNECT,

        /**
         * A `{T}` activated ability handed to a group of ours until end of turn — "until end of turn,
         * creatures you control gain '{T}: This creature deals 1 damage to any target'" (Lightning
         * Volley), "Wizards you control gain '{T}: Counter target spell'" (Psychic Trance). Whatever
         * the ability does, it is spent only by a member tapping for it before cleanup, so it buys
         * something only while one of them is untapped and free of summoning sickness
         * ([canStillTap]). Cast with every member tapped or freshly arrived, the grant wears off
         * unused. Carries the group it lands on ([Payoff.group]). The single-target form — "target
         * creature gains '{T}: Return target nonland permanent to its owner's hand' until end of
         * turn" (Retraction Helix) — is the same question asked of that one creature, which must be
         * ours: it carries [Payoff.target] instead. Not deferred ([holds]): any window with an
         * untapped holder is one it can be spent in.
         */
        ACTIVATION,

        /**
         * An entry replacement over our own creatures until end of turn — "this turn, each creature
         * you control enters with an additional +1/+1 counter on it" (Zameck Guildmage, Combine
         * Guildmage). It is spent only by creatures of ours entering after it, and most of the ones
         * we can choose to put down are cast in a main phase of our own turn. So it is read as
         * buying something on our turn until the ending phase — a main phase still ahead, or the one
         * we are in — and nothing on theirs or in our end step. Deliberately conservative: pairing
         * it with a flash creature on the opponent's turn is not modelled.
         * Not deferred ([holds]): our first main and our second are the same window for it.
         */
        ENTRY,

        /**
         * A trigger until end of turn that drains an opponent for each of their cards put into a
         * graveyard — "whenever a card is put into an opponent's graveyard from anywhere this turn,
         * that player loses 1 life" (Duskmantle Guildmage). It is spent by what still reaches their
         * graveyard: a combat's deaths, removal, a mill or discard, the spells they cast themselves —
         * on either turn. So it buys something until the ending phase and nothing there, where the
         * turn's fights and main phases are over and it wears off at cleanup. Conservative: a mill
         * activated in the end step right after it is not modelled.
         * Not deferred ([holds]): it is not spent on one fight.
         */
        GRAVEYARD_DRAIN,

        /**
         * A trigger until end of turn that drains each opponent for the life we gain — "whenever you
         * gain life this turn, each opponent loses that much life" (Vizkopa Guildmage). It is spent
         * by the life still to be gained this turn: lifelink in a fight, a lifegain spell or trigger,
         * on either turn. So, like [GRAVEYARD_DRAIN], it buys something until the ending phase and
         * nothing there. Not deferred ([holds]): it is not spent on one fight.
         */
        LIFE_GAIN_DRAIN,
    }

    /**
     * Whether a [PayoffKind.SHIELD] is among [payoffs] while anything at all is on the stack. A
     * shield answers damage, and [somethingOnTheStackThreatensUs] sees only part of it: burn aimed at
     * our face reads as removal (Lava Axe), but a damage trigger without that tag ("deals 2 damage
     * to each opponent") names no permanent of ours, and our own burn (an Earthquake) is excluded
     * as ours. So any stack object hands the shield back to the leaf, whose simulation resolves the
     * stack and prices what it prevents.
     */
    private fun shieldFacesTheStack(state: GameState, payoffs: List<Payoff>): Boolean =
        state.stack.isNotEmpty() && payoffs.any { it.kind == PayoffKind.SHIELD || (it.kind == PayoffKind.SILENCE && it.matching == null) }

    /** The opponent-side debuffs [nothingCanSpend] reads under `readShrinks` alone, without the grants. */
    private val SHRINK_KINDS = setOf(
        PayoffKind.SHRINK, PayoffKind.SET_BASE, PayoffKind.RETYPE, PayoffKind.STRIP, PayoffKind.LURE,
        PayoffKind.MUST_BE_BLOCKED, PayoffKind.FORCED_ATTACK, PayoffKind.PREVENT_ATTACK,
    )

    /** The payoffs judged on every permanent of the group they are walked over ([Payoff.group]), not just our creatures. */
    private val READ_OVER_THEIR_GROUP = setOf(PayoffKind.STRIP, PayoffKind.ACTIVATION, PayoffKind.LAND)

    /** The payoffs [holds]' deferral holds for a later window this turn. */
    private val DEFERRABLE = setOf(
        PayoffKind.CREATURE, PayoffKind.SHIELD, PayoffKind.SILENCE, PayoffKind.CONNECT, PayoffKind.ISOLATE,
    )

    /** One leaf of an ability whose payoff ends at cleanup, and where it lands. */
    private data class Payoff(
        val kind: PayoffKind,
        val target: EffectTarget?,
        val keyword: String? = null,
        /** For a [PayoffKind.SHRINK]: the toughness it takes away. */
        val toughnessLoss: Int = 0,
        /**
         * For a [PayoffKind.SHRINK] whose loss is counted rather than printed — "-1/-1 for each Swamp
         * you control" (Defile), "-X/-X where X is …": the toughness modifier itself, resolved
         * against the board when the shrink is judged ([shrinkLosses]). Null for a fixed loss.
         */
        val toughnessModifier: DynamicAmount? = null,
        /** For a [PayoffKind.SET_BASE]: the base toughness it sets, or null when it sets power only. */
        val setToughness: Int? = null,
        /** For a [PayoffKind.SHIELD]: a granted dies trigger, which a sacrifice outlet of ours also spends. */
        val diesPayoff: Boolean = false,
        /** For a [PayoffKind.CREATURE]: the payoff is the body itself — see [canStillFight]'s `animates`. */
        val animates: Boolean = false,
        /** For a [PayoffKind.CREATURE]: the payoff is only more blocks — see [canStillFight]'s `blocks`. */
        val blocks: Boolean = false,
        /** For a [PayoffKind.CREATURE]: the payoff is only an attack it opens — see [canStillFight]'s `attacks`. */
        val attacks: Boolean = false,
        /**
         * For a [PayoffKind.CREATURE]: the payoff is a trigger granted for the turn that only a fight
         * fires ([firesOnlyInAFight]) — read with the keyword grants by [readsSpellKeywordGrant].
         */
        val firesInFight: Boolean = false,
        /**
         * For a [PayoffKind.CREATURE]: that trigger fires only on combat damage to a player — see
         * [canStillFight]'s `connects`.
         */
        val connects: Boolean = false,
        /** Creatures that can connect ([PayoffKind.CONNECT]) or whose damage is prevented ([PayoffKind.SILENCE]). */
        val matching: GameObjectFilter? = null,
        /**
         * For a [PayoffKind.STRIP] over a group: the group it strips — `IterationEntity` is its members.
         * For a [PayoffKind.ACTIVATION]: the group handed the ability. For a [PayoffKind.LAND] or
         * [PayoffKind.COLOR] over a group: the permanents it rewrites.
         * For a team base reset: only members of this group can spend the pump in combat.
         */
        val group: GroupFilter? = null,
        /** For a [PayoffKind.LAND]: the type it sets, or null when it is chosen on resolution. */
        val landType: String? = null,
        /** For a [PayoffKind.COLOR]: the colors it sets. */
        val colors: Set<String> = emptySet(),
        /** For a [PayoffKind.SET_BASE]: its creature also loses all abilities until end of turn. */
        val neutralizes: Boolean = false,
        /**
         * For a [PayoffKind.CREATURE]: the same spell untaps the creature it grants to ("Target
         * creature gains flying until end of turn. Untap it." — Vault Skyward), so a tapped one is
         * judged as the untapped creature it is about to be — see [canStillFight]'s `untaps`.
         */
        val untaps: Boolean = false,
        val beforeBlocks: Boolean = false,
        /**
         * For a [PayoffKind.CREATURE]: its combat damage is assigned "as though it weren't blocked"
         * (Gurzigost) — spent only by an attacker of ours that is blocked, so it waits for blocks.
         */
        val throughBlocks: Boolean = false,
        val damagedBySource: GroupFilter? = null,
    )

    /**
     * The payoffs of [effect] when **every** one of them is gone at cleanup, or null when any part
     * of it outlives the turn or cannot be read.
     *
     * The `refuseUnspendable` reading of [everyPayoffExpiresThisTurn]: the same three grant leaves,
     * plus the shapes the log review found that one could not see —
     *
     *  - a **group pump**, which `Patterns.Group.modifyStatsForAll` lowers to a `ForEachEffect` over
     *    a group whose body is the ordinary pump bound to the iteration entity (Esquire of the King);
     *  - an end-of-turn **land-type change** (Dream Thrush);
     *  - a **trade-off pump on the source itself** — "this creature gets +1/-1 until end of turn"
     *    (Undulating Witness). The sign test that keeps "-2/-2 until end of turn" out as removal is
     *    about an effect aimed at someone else; on its own source a lowered toughness is the price,
     *    not the payoff, and the extra power is spent only in a fight like any other pump;
     *  - and two leaves that are not payoffs at all, skipped rather than failing the test: the
     *    source tapping *itself* ("Tap it." on Vanguard of the Rose — a drawback, which
     *    [tapsItsSource] reads separately) and the option choice a land-type change opens with.
     *
     * An effect with no payoff left once those are skipped is not this shape either.
     */
    private fun expiringPayoffs(
        effect: Effect,
        readShrinks: Boolean = false,
        readBorrows: Boolean = false,
        /** The card the effect is printed on, for [PayoffKind.RETYPE]'s [TypeEvasion] reading. */
        source: CardDefinition? = null,
        ownTeam: GroupFilter? = null,
    ): List<Payoff>? {
        val payoffs = mutableListOf<Payoff>()
        // Leaves that are not payoffs of their own but ride on a borrow — see the end of the loop.
        var borrowRiders = 0
        // What the end-of-turn delayed triggers riding on the payoffs watch — see the loop.
        val watchRiders = mutableListOf<EffectTarget>()
        // The creatures it untaps beside the keyword it grants them — see the TapUntapEffect case.
        val untapped = mutableSetOf<EffectTarget>()
        val leaves = EffectWalker.leaves(storedGroupPump(effect) ?: effect).map(EffectWalker::targetGroupMember)
        // The creatures it strips of every ability for the turn — see the RemoveAllAbilitiesEffect case.
        val neutralized = if (!readShrinks) emptySet() else leaves.mapNotNullTo(mutableSetOf()) { leaf ->
            (leaf as? RemoveAllAbilitiesEffect)
                ?.takeIf { it.duration == Duration.EndOfTurn && it.target != EffectTarget.Self }?.target
        }
        for (leaf in leaves) {
            when {
                // An opponent may pay to strip the source itself. A solo loss has a
                // window while the source still has that keyword, just like a target.
                readShrinks && leaf is RemoveKeywordEffect && leaf.duration == Duration.EndOfTurn &&
                    leaf.target == EffectTarget.Self && leaf.keyword != Keyword.DEFENDER.name && leaves.size == 1 ->
                    payoffs += Payoff(PayoffKind.STRIP, leaf.target, leaf.keyword)
                readBorrows && leaf is GainControlEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.BORROW, leaf.target)
                // "Untap that creature" readies the borrowed creature to fight; "create a Treasure"
                // is a rider holding the card keeps — the same cast in a window with a fight left
                // buys it too, so it is no reason to spend the card where the borrow buys nothing.
                readBorrows && leaf is TapUntapEffect && !leaf.tap && leaf.target != EffectTarget.Self &&
                    leaves.any { it is GainControlEffect } ->
                    borrowRiders++
                readBorrows && leaf is CreatePredefinedTokenEffect -> borrowRiders++
                leaf is TapUntapEffect && leaf.tap && leaf.target == EffectTarget.Self -> Unit
                // "Target creature gains flying until end of turn. Untap it." (Vault Skyward): the
                // untap readies the creature the grant lands on for this turn's fight — a tapped one
                // can block again, or attack — so it rides on that grant, spent in the same fight.
                // Checked against the payoffs' targets once the loop is done, and the grant is then
                // judged as landing on an untapped creature ([Payoff.untaps]).
                leaf is TapUntapEffect && !leaf.tap && leaf.target != EffectTarget.Self &&
                    leaves.any {
                        (it is GrantKeywordEffect && it.duration == Duration.EndOfTurn && it.target == leaf.target) ||
                            (it is ModifyStatsEffect && it.duration == Duration.EndOfTurn && it.target == leaf.target) ||
                            (it is MarkMustBlockEffect && it.target == leaf.target)
                    } -> {
                    watchRiders += leaf.target
                    untapped += leaf.target
                }
                leaf is ChooseOptionEffect -> Unit
                // Returning a creature at end of turn is the drawback accompanying
                // temporary landwalk (Barbarian Guides). Require the very same target.
                leaf is CreateDelayedTriggerEffect && leaf.step == Step.END &&
                    leaves.any { it is GrantStaticAbilityEffect && grantsLandwalk(it) &&
                        leaf.effect == MoveToZoneEffect(it.target, Zone.HAND) } -> Unit
                // A free untap granted beside haste can ready the same creature this turn
                // (Touch of Vitae). It also opens the blocker window on the opponent's turn.
                leaf is GrantActivatedAbilityEffect && leaf.duration == Duration.EndOfTurn &&
                    leaf.ability.cost == AbilityCost.Free && leaf.ability.effect == TapUntapEffect(EffectTarget.Self, tap = false) &&
                    leaf.ability.restrictions.all { it == ActivationRestriction.Once || it == ActivationRestriction.OncePerTurn } &&
                    leaf.restrictActivationTo == null && leaves.any {
                        it is GrantKeywordEffect && it.keyword == HASTE && it.target == leaf.target && it.duration == Duration.EndOfTurn
                    } -> untapped += leaf.target
                // "When that creature dies this turn, create a 2/2 Elf" (Scarblade's Malice): a
                // rider watching the creature the grant lands on, gone at cleanup, so it pays off
                // only in the same fight the grant is spent in — it buys nothing a held card would
                // not. Checked against the payoffs' targets once the loop is done.
                leaf is CreateDelayedTriggerEffect && leaf.trigger != null &&
                    leaf.expiry == DelayedTriggerExpiry.EndOfTurn && leaf.watchedTarget != null ->
                    watchRiders += checkNotNull(leaf.watchedTarget)
                // "It must be blocked this turn if able" (Elemental Uprising) beside the animation or
                // pump it rides on: spent only in that creature's attack this turn, so it watches the
                // same payoff target a death rider does.
                readShrinks && leaf is MustBeBlockedEffect && leaves.size == 1 &&
                    (leaf.duration == Duration.EndOfTurn || leaf.duration == Duration.EndOfCombat) ->
                    payoffs += Payoff(PayoffKind.MUST_BE_BLOCKED, leaf.target)
                leaf is MustBeBlockedEffect &&
                    (leaf.duration == Duration.EndOfTurn || leaf.duration == Duration.EndOfCombat) ->
                    watchRiders += leaf.target
                // "Until end of turn, this creature loses hexproof and gains first strike and
                // deathtouch" (Xathrid Slyblade): the keyword its own source gives up is the price of
                // the grant beside it, gone at cleanup with it — spent in the grant's fight, so it
                // watches the same payoff target and is timed as that grant is. Not defender: losing it
                // opens an attack, which is reach of its own (Gargoyle Sentinel).
                leaf is RemoveKeywordEffect && leaf.duration == Duration.EndOfTurn && leaf.target == EffectTarget.Self &&
                    leaf.keyword != Keyword.DEFENDER.name ->
                    watchRiders += leaf.target
                // "Until end of turn, this creature loses defender and gains flying" (Gargoyle
                // Sentinel, Manor Gargoyle): losing defender opens an attack this turn — spent only
                // in one, see [Payoff.attacks].
                leaf is RemoveKeywordEffect && leaf.duration == Duration.EndOfTurn && leaf.target == EffectTarget.Self &&
                    leaf.keyword == Keyword.DEFENDER.name ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target, attacks = true)
                // This is the retrospective half of the same prohibition (Bone Shaman).
                leaf is ForEachEffect && damagedEarlier(leaf) != null && leaves.any(::preventsRegenerationOnDamage) -> Unit
                // A shield for each player protects us as well. Its useful window is the same
                // as a shield on us, alongside any separate shields for the creatures in combat.
                leaf is ForEachEffect && (leaf.space as? IterationSpace.Players)?.players == Player.Each &&
                    isShield(leaf.body) && (leaf.body as PreventDamageEffect).target == EffectTarget.Controller ->
                    payoffs += Payoff(PayoffKind.SHIELD, EffectTarget.Controller)
                leaf is ForEachEffect && leaf.space is IterationSpace.Group -> {
                    val group = (leaf.space as IterationSpace.Group).filter
                    val body = expiringPayoffs(
                        leaf.body, readShrinks, source = source, ownTeam = group.takeIf {
                            isOurPlainGroup(it) && it.baseFilter.cardPredicates.containsAll(GameObjectFilter.Creature.cardPredicates)
                        }
                    ) ?: return null
                    if (body.any { it.target != EffectTarget.IterationEntity }) return null
                    payoffs += body.map { if (it.kind in READ_OVER_THEIR_GROUP) it.copy(group = group) else it }
                }
                // "Any number of target creatures each gain double strike until end of turn" (Phalanx
                // Formation): the body runs once per declared target, each seeing it as
                // `ContextTarget(0)`, so every chosen target gets the same grant — read as the
                // single-target grant over all of them, the spell's chosen targets [affectedBy] reads.
                // The named equivalent of the targets loop binds each chosen object as
                // IterationEntity. Keep the group name when mapping a grant back to its slot.
                leaf is ForEachEffect && leaf.space is IterationSpace.TargetsOf -> {
                    val body = expiringPayoffs(leaf.body, readShrinks, source = source) ?: return null
                    if (body.any { it.target != EffectTarget.IterationEntity }) return null
                    val group = (leaf.space as IterationSpace.TargetsOf).group
                    payoffs += body.map { it.copy(target = EffectTarget.BoundVariable(group)) }
                }
                leaf is ForEachEffect && leaf.space == IterationSpace.Targets -> {
                    val body = expiringPayoffs(leaf.body, readShrinks, source = source) ?: return null
                    if (body.any { it.target != EffectTarget.ContextTarget(0) }) return null
                    payoffs += body
                }
                // "Target creature gains protection from each of the chosen colors until end of turn"
                // (Floating Shield): the body runs once per color on the same creature, so it is
                // the body's own payoffs, whichever colors they are.
                leaf is ForEachEffect && (leaf.space is IterationSpace.ChosenColorsOf || leaf.space is IterationSpace.ColorsOf) ->
                    payoffs += expiringPayoffs(leaf.body, readShrinks, source = source) ?: return null
                // A chosen type can affect both combat and noncombat tribal interactions.
                leaf is BecomeCreatureTypeEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.CREATURE_TYPE, leaf.target)
                leaf is SetLandTypeEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.LAND, leaf.target, landType = leaf.landType.takeIf { leaf.fromChosenValueKey == null })
                leaf is ChangeGroupColorEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.COLOR, null, group = leaf.filter, colors = leaf.colors)
                // "Until end of turn, target creature loses all abilities and becomes a green Elephant
                // with base power and toughness 3/3" (Gift of Tusks, Turn to Frog): the body is the
                // base set beside the strip ([SetBaseStatsEffect], below, marked neutralizing) — a big
                // creature of theirs made vanilla, a small one of ours grown to it. The strip, the
                // creature type and the colour ride on it, watching the same creature. Spent in a fight
                // it can still be in, or on an ability of theirs that could still be used this turn
                // ([Payoff.neutralizes]).
                leaf is RemoveAllAbilitiesEffect && leaf.target in neutralized -> watchRiders += leaf.target
                leaf is SetCreatureSubtypesEffect && leaf.duration == Duration.EndOfTurn && leaf.target in neutralized ->
                    watchRiders += leaf.target
                // "Target creature becomes a blue Serpent with base power and toughness 5/5 until end of
                // turn" (Serpentine Ambush, Omnibian): the new type and colour are gone at cleanup with
                // the base set beside them, and buy nothing it doesn't, so they ride on it.
                leaf is SetCreatureSubtypesEffect && leaf.duration == Duration.EndOfTurn && setsBaseThisTurn(leaf.target, leaves) ->
                    watchRiders += leaf.target
                leaf is ChangeColorEffect && leaf.duration == Duration.EndOfTurn && setsBaseThisTurn(leaf.target, leaves) ->
                    watchRiders += leaf.target
                // "Until end of turn, this creature becomes an Angel, gets +3/+3, and gains flying and
                // lifelink" (Paragon of the Amesha): the source's own new creature type is gone at
                // cleanup with the pump and grants beside it, and buys nothing they don't — so it
                // rides on them, watching the source, and is timed as they are.
                leaf is SetCreatureSubtypesEffect && leaf.duration == Duration.EndOfTurn && leaf.target == EffectTarget.Self ->
                    watchRiders += leaf.target
                EffectWalker.selfAnimationSubtype(leaf, leaves) -> watchRiders += EffectTarget.Self
                leaf is ChangeColorEffect && leaf.duration == Duration.EndOfTurn && leaf.target in neutralized ->
                    watchRiders += leaf.target
                // "Target creature becomes black and gains fear until end of turn" (Aphotic Wisps): the
                // colour is gone at cleanup with the keyword beside it on the same creature, and buys
                // nothing a held card would not — it rides on that grant, timed as the grant is.
                leaf is ChangeColorEffect && leaf.duration == Duration.EndOfTurn && leaf.target != EffectTarget.Self &&
                    leaves.any { it is GrantKeywordEffect && it.duration == Duration.EndOfTurn && it.target == leaf.target } ->
                    watchRiders += leaf.target
                // "Until end of turn, this land becomes a 2/1": a body that fights this turn or not at all.
                leaf is BecomeCreatureEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target, animates = true)
                leaf is AnimateLandEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target, animates = true)
                // "Until end of turn, this becomes a copy of target creature" (Mirage Mirror, Hall of
                // Echoes, Oko the Trickster), "each other creature you control becomes a copy of it
                // until end of turn" (Naga Fleshcrafter): the same body-for-this-fight — the copy is
                // gone at cleanup. The group form lands on our creatures, as a team pump does.
                leaf is EachPermanentBecomesCopyOfTargetEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.affected ?: EffectTarget.IterationEntity, animates = true)
                grantsTapActivationToOurGroup(leaf) ->
                    payoffs += Payoff(PayoffKind.ACTIVATION, null, group = (leaf as GrantActivatedAbilityToGroupEffect).filter)
                grantsTapActivationToTarget(leaf) ->
                    payoffs += Payoff(PayoffKind.ACTIVATION, (leaf as GrantActivatedAbilityEffect).target)
                // A shield divided among the chosen targets lands on them, not on the `target` it ignores.
                isShield(leaf) -> payoffs += Payoff(
                    PayoffKind.SHIELD,
                    (leaf as PreventDamageEffect).let { if (it.dividedAmongTargets) EffectTarget.ContextTarget(0) else it.target },
                )
                // "The next time a source of your choice would deal damage to you this turn, that
                // damage is dealt to this creature instead" (Beacon of Destiny, Jade Monolith): a
                // shield over the one recipient it protects, spent only if damage comes at it.
                leaf is RedirectDamageFromChosenSourceEffect && leaf.duration == Duration.EndOfTurn &&
                    leaf.protectedFilter == null ->
                    payoffs += Payoff(PayoffKind.SHIELD, leaf.protectedTarget)
                // "All damage that would be dealt to you this turn by target attacking creature" (Shimian
                // Night Stalker), "all combat damage that would be dealt to you by unblocked creatures
                // this turn" (Kjeldoran Royal Guard): the same one-recipient shield, spent only if
                // damage comes at it this turn.
                leaf is RedirectNextDamageEffect && leaf.duration == Duration.EndOfTurn &&
                    leaf.protectedFilter == null && !leaf.optional && leaf.protectedTargets.size == 1 ->
                    payoffs += Payoff(PayoffKind.SHIELD, leaf.protectedTargets.single())
                // "This turn, each creature you control enters with an additional +1/+1 counter on
                // it" (Zameck Guildmage): see [PayoffKind.ENTRY]. It lands on no permanent.
                countersEntriesThisTurn(leaf) -> payoffs += Payoff(PayoffKind.ENTRY, null)
                // "Whenever a card is put into an opponent's graveyard from anywhere this turn, that
                // player loses 1 life" (Duskmantle Guildmage): see [PayoffKind.GRAVEYARD_DRAIN].
                leaf is CreateGlobalTriggeredAbilityEffect && leaf.duration == Duration.EndOfTurn &&
                    CardIntentAnalyzer.drainsOwnerOfOpponentsCards(leaf.ability) ->
                    payoffs += Payoff(PayoffKind.GRAVEYARD_DRAIN, null)
                // "Whenever you gain life this turn, each opponent loses that much life" (Vizkopa
                // Guildmage): see [PayoffKind.LIFE_GAIN_DRAIN].
                leaf is CreateGlobalTriggeredAbilityEffect && leaf.duration == Duration.EndOfTurn &&
                    CardIntentAnalyzer.drainsOpponentsOnOwnLifeGain(leaf.ability) ->
                    payoffs += Payoff(PayoffKind.LIFE_GAIN_DRAIN, null)
                isIsolation(leaf) -> payoffs += Payoff(PayoffKind.ISOLATE, (leaf as PreventDamageEffect).target)
                // Radiant Kavu stops combat damage from every matching source.
                leaf is PreventDamageEffect && leaf.sourceFilter is PreventionSourceFilter.Matching &&
                    leaf.scope == com.wingedsheep.sdk.scripting.effects.PreventionScope.CombatOnly &&
                    leaf.direction == PreventionDirection.FromTarget && leaf.duration == Duration.EndOfTurn &&
                    leaf.preventDamage && leaf.amount == null && leaf.onPrevented == null && leaf.recipientGroup == null ->
                    payoffs += Payoff(PayoffKind.SILENCE, null, matching = (leaf.sourceFilter as PreventionSourceFilter.Matching).filter)
                // A source chosen on resolution has no target to land on: null.
                isSilence(leaf) -> payoffs += Payoff(
                    PayoffKind.SILENCE,
                    (leaf as PreventDamageEffect).target.takeUnless { leaf.sourceFilter is PreventionSourceFilter.Chosen },
                )
                // "Target creature blocks this turn if able. You may have it gain reach until end of
                // turn" (Academic Dispute): the reach only lets the forced blocker meet our flier, so
                // it is spent in the block the lure drags it into — a rider watching the lure's target.
                readShrinks && leaf is GrantKeywordEffect && leaf.duration == Duration.EndOfTurn &&
                    leaf.keyword == Keyword.REACH.name && leaves.any { it is MarkMustBlockEffect && it.target == leaf.target } ->
                    watchRiders += leaf.target
                leaf is GrantKeywordEffect && leaf.duration == Duration.EndOfTurn && !bansAttackWithDefender(leaf) ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target, leaf.keyword)
                // "This creature can block an additional creature this turn" (Coastline Chimera):
                // more blocks for this turn's fight — spent only in a block, see [Payoff.blocks].
                leaf is GrantStaticAbilityEffect && leaf.duration == Duration.EndOfTurn && grantsExtraBlocks(leaf) ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target, blocks = true)
                // "This creature assigns its combat damage this turn as though it weren't blocked"
                // (Gurzigost): see [Payoff.throughBlocks].
                leaf is GrantStaticAbilityEffect && leaf.duration == Duration.EndOfTurn &&
                    leaf.ability is com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target, throughBlocks = true)
                leaf is GrantStaticAbilityEffect && grantsLandwalk(leaf) ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target, connects = true, beforeBlocks = true)
                preventsRegenerationOnDamage(leaf) ->
                    payoffs += Payoff(
                        PayoffKind.CREATURE, EffectTarget.Self,
                        damagedBySource = leaves.filterIsInstance<ForEachEffect>().firstNotNullOfOrNull(::damagedEarlier)
                    )
                leaf is GrantEvasionKeywordEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target)
                // "Creatures you control can't be blocked this turn" (Glaring Spotlight):
                // evasion for our whole team, spent only by an attack that connects this turn — so
                // our turn, before blocks; on their turn it buys nothing.
                // "Creatures named Leitmotif Composer" are ours too: we play the card that names them.
                leaf is CantBeBlockedGroupEffect && leaf.duration == Duration.EndOfTurn &&
                    (isOurPlainGroup(leaf.filter) || isPlainNamedGroup(leaf.filter)) ->
                    payoffs += Payoff(PayoffKind.CREATURE, EffectTarget.IterationEntity, connects = true)
                // "Target creature can't be blocked by creatures of the color of your choice this turn"
                // (Sungold Sentinel, Skrelv): the same evasion, its color picked on resolution.
                leaf is GrantCantBeBlockedByChosenColorEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target)
                // "Target creature can't be blocked this turn except by artifact creatures and/or red
                // creatures" (Firefright Mage): evasion for one attacker, spent only by an attack of
                // ours that connects this turn — Glaring Spotlight's window, for a single creature.
                leaf is GrantCantBeBlockedExceptByEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target, connects = true)
                // "Target creature gains protection from the color of your choice until end of turn"
                // (Mother of Runes, Center Soul): a protection grant whose color is picked on
                // resolution — it changes the fight the way a `PROTECTION_FROM_<X>` keyword does, and
                // it answers removal on the stack, which releases this floor on its own.
                leaf is GrantProtectionFromChosenColorEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target)
                leaf is GrantProtectionFromColorlessOrChosenColorEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target)
                // Its hexproof form changes no fight: like hexproof, it is spent only against
                // something that targets the creature, so it reads as that keyword.
                leaf is GrantHexproofFromChosenColorEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target, Keyword.HEXPROOF.name)
                // "Until end of turn, target creature gains 'when this creature dies, return it'"
                // (Feign Death, Verdant Rebirth): a shield against dying rather than damage — it
                // buys something only while the creature can still die this turn, in a fight or to
                // something on the stack, which is exactly when a [PayoffKind.SHIELD] is spendable.
                // "Until end of turn, face-up nontoken creatures you control gain 'When this creature
                // dies, manifest the top card of your library'" (Whisperwood Elemental): any granted
                // dies trigger pays off the same way — only if the creature dies before cleanup.
                returnsFromDeathThisTurn(leaf) || paysOffIfItDiesThisTurn(leaf) ->
                    payoffs += Payoff(PayoffKind.SHIELD, (leaf as GrantTriggeredAbilityEffect).target, diesPayoff = true)
                // "Until end of turn, whenever one or more Snakes you control deal combat damage to a
                // player, …" (Aphelia, Viper Whisperer; Jace, Cunning Castaway): see [PayoffKind.CONNECT].
                leaf is CreateGlobalTriggeredAbilityEffect && leaf.duration == Duration.EndOfTurn &&
                    combatDamageConnectors(leaf.ability) != null ->
                    payoffs += Payoff(PayoffKind.CONNECT, null, matching = combatDamageConnectors(leaf.ability))
                // "Until end of turn, up to two target creatures you control each gain 'whenever this
                // creature deals combat damage to a player, draw a card'" (Warriors' Lesson, Commando
                // Raid): spent only in this turn's fight, like a keyword grant — and one that pays on a
                // hit to a player only in our own attack, by a creature that gets through.
                leaf is GrantTriggeredAbilityEffect && leaf.duration == Duration.EndOfTurn &&
                    firesOnlyInAFight(leaf.ability) ->
                    payoffs += Payoff(
                        PayoffKind.CREATURE, leaf.target, firesInFight = true, connects = hitsAPlayerOnly(leaf.ability),
                    )
                // "… with '{0}: Switch this creature's power and toughness until end of turn'"
                // (Wandering Fumarole) granted for the turn: a trick on the holder's own stats,
                // spent in this turn's fight like the pump it resembles.
                leaf is GrantActivatedAbilityEffect && leaf.duration == Duration.EndOfTurn &&
                    CardIntentAnalyzer.grantsOwnFightTrick(leaf.ability) ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target)
                // "This land becomes a 1/1 black Skeleton creature with '{B}: Regenerate this
                // creature' until end of turn" (Spawning Pool): the ability lives on the body the
                // same effect animates and is gone at cleanup with it — it rides on the animation,
                // watching the same permanent, and is timed as the animation is.
                animationGrantTarget(leaf) != null &&
                    leaves.any { it is BecomeCreatureEffect && it.duration == Duration.EndOfTurn && it.target == animationGrantTarget(leaf) } ->
                    watchRiders += checkNotNull(animationGrantTarget(leaf))
                // "Switch target creature's power and toughness until end of turn" (Turtleshell
                // Changeling, Strange Inversion): the creature's stats reshaped for this fight only.
                leaf is SwitchPowerToughnessEffect && leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target)
                leaf is ModifyStatsEffect && leaf.duration == Duration.EndOfTurn &&
                    (isPump(leaf) || leaf.target == EffectTarget.Self ||
                        (leaf.toughnessModifier == DynamicAmount.XValue &&
                            leaf.powerModifier == DynamicAmount.Multiply(DynamicAmount.XValue, -1))) ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target)
                // "This creature has base power 8 until end of turn" (Crater Elemental): the
                // holder's own body reset for this fight, read as the self-pump it is — spent in a
                // fight it can still be in, like a self-targeted [ModifyStatsEffect] above.
                leaf is SetBaseStatsEffect && leaf.duration == Duration.EndOfTurn && leaf.target == EffectTarget.Self ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target)
                // Mirror Entity resets the whole team. Allosaurus Shepherd resets just our Elves.
                // The simulation prices the change, but only a matching creature can spend it.
                ownTeam != null && leaf is SetBaseStatsEffect && leaf.duration == Duration.EndOfTurn &&
                    leaf.target == EffectTarget.IterationEntity && !leaf.reevaluateContinuously &&
                    leaf.power == leaf.toughness &&
                    // A fixed reset on its own still goes through SET_BASE (Oko's Hospitality).
                    (leaf.power == DynamicAmount.XValue ||
                        (((leaf.power as? DynamicAmount.Fixed)?.amount ?: 0) > 0 && leaves.any {
                            it is AddCreatureTypeEffect && it.target == leaf.target && it.duration == Duration.EndOfTurn
                        })) ->
                    payoffs += Payoff(PayoffKind.CREATURE, leaf.target, group = ownTeam)
                ownTeam != null && leaf is AddCreatureTypeEffect && leaf.duration == Duration.EndOfTurn &&
                    leaf.target == EffectTarget.IterationEntity && setsBaseThisTurn(leaf.target, leaves) ->
                    watchRiders += leaf.target
                readShrinks && leaf is ModifyStatsEffect && leaf.duration == Duration.EndOfTurn &&
                    statsSign(leaf.powerModifier, leaf.toughnessModifier) == AmountSign.LOSS -> {
                    // The loss has to be a number to tell a shrink from removal: a printed one is
                    // read now, a counted one when the shrink is judged ([shrinkLosses]), against
                    // the board it would resolve on.
                    payoffs += when (val toughness = leaf.toughnessModifier) {
                        is DynamicAmount.Fixed -> Payoff(PayoffKind.SHRINK, leaf.target, toughnessLoss = -toughness.amount)
                        else -> Payoff(PayoffKind.SHRINK, leaf.target, toughnessModifier = toughness)
                    }
                }
                // "Enchanted creature gets +2/-2 until end of turn" (Flowstone Embrace): a printed
                // trade of one stat for the other on a creature that is not the source. It kills, or
                // it reshapes a fight on either side of the table, or it wears off having done
                // nothing — the [PayoffKind.SHRINK] question, whose toughness loss is negative when
                // toughness is the stat it raises.
                readShrinks && leaf is ModifyStatsEffect && leaf.duration == Duration.EndOfTurn && isFixedTrade(leaf) ->
                    payoffs += Payoff(
                        PayoffKind.SHRINK, leaf.target,
                        toughnessLoss = -(leaf.toughnessModifier as DynamicAmount.Fixed).amount,
                    )
                readShrinks && leaf is SetBaseStatsEffect && leaf.duration == Duration.EndOfTurn &&
                    !leaf.reevaluateContinuously && leaf.target != EffectTarget.Self -> {
                    // A number, or the leaf decides — the same fail-safe as the shrink above.
                    val toughness = leaf.toughness?.let { it as? DynamicAmount.Fixed ?: return null }
                    if (leaf.power != null && leaf.power !is DynamicAmount.Fixed) return null
                    payoffs += Payoff(
                        PayoffKind.SET_BASE, leaf.target, setToughness = toughness?.amount,
                        neutralizes = leaf.target in neutralized,
                    )
                }
                readShrinks && leaf is MarkMustBlockEffect && leaf.target != EffectTarget.Self &&
                    (leaf.duration == Duration.EndOfTurn || leaf.duration == Duration.EndOfCombat) ->
                    payoffs += Payoff(PayoffKind.LURE, leaf.target)
                // Preventing an attack (Change of Heart) has the same deadline as forcing one.
                readShrinks && leaf is CantAttackEffect && leaf.target != EffectTarget.Self &&
                    leaf.duration == Duration.EndOfTurn ->
                    payoffs += Payoff(PayoffKind.PREVENT_ATTACK, leaf.target)
                // "Target creature attacks this turn if able" (Hustle): the lure's attacking twin,
                // spent on their turn before attacks — see [PayoffKind.FORCED_ATTACK].
                readShrinks && leaf is MarkMustAttackEffect && leaf.target != EffectTarget.Self &&
                    leaf.target != EffectTarget.IterationEntity && leaf.window == MustAttackWindow.ThisTurn ->
                    payoffs += Payoff(PayoffKind.FORCED_ATTACK, leaf.target)
                // "Target creature can't block this turn" (Stun): the lure's mirror, spent in the
                // same window — see [PayoffKind.LURE].
                readShrinks && leaf is CantBlockEffect && leaf.target != EffectTarget.Self &&
                    leaf.duration == Duration.EndOfTurn && leaf.attacker == null ->
                    payoffs += Payoff(PayoffKind.LURE, leaf.target)
                readShrinks && leaf is RemoveKeywordEffect && leaf.duration == Duration.EndOfTurn &&
                    leaf.target != EffectTarget.Self ->
                    payoffs += Payoff(PayoffKind.STRIP, leaf.target, leaf.keyword)
                readShrinks && leaf is SetCreatureSubtypesEffect && leaf.duration == Duration.EndOfTurn &&
                    leaf.target != EffectTarget.Self && TypeEvasion.of(source, leaf) != null ->
                    payoffs += Payoff(PayoffKind.RETYPE, leaf.target)
                else -> return null
            }
        }
        if (borrowRiders > 0 && payoffs.none { it.kind == PayoffKind.BORROW }) return null
        if (watchRiders.any { watched -> payoffs.none { it.target == watched } }) return null
        return payoffs
            .map { if ((it.kind == PayoffKind.CREATURE || it.kind == PayoffKind.LURE) && it.target in untapped) it.copy(untaps = true) else it }
            .ifEmpty { null }
    }

    /** Whether [leaves] also set [target]'s base power and toughness until end of turn. */
    private fun setsBaseThisTurn(target: EffectTarget, leaves: List<Effect>): Boolean =
        leaves.any { it is SetBaseStatsEffect && it.duration == Duration.EndOfTurn && it.target == target }

    /**
     * Whether **everything** [effect] does is gone at cleanup.
     *
     * The test is over [EffectWalker.leaves], so a composite, a gate and a "you may" are all seen
     * through to the leaves that actually do something — and both branches of a conditional count,
     * which is the conservative reading: an ability that *might* make a token is an ability that
     * buys something permanent.
     *
     * Only the three duration-carrying grant leaves and a damage shield ([isShield]) are recognized as expiring. Everything else —
     * including an unrecognized effect — fails the test, so a shape this cannot read keeps the
     * pre-flag behaviour rather than earning a veto. That is the same fail-safe direction
     * [IntentCatalog] takes about a card it has never seen.
     *
     * [Duration.EndOfTurn] specifically, not "any bounded duration": [Duration.UntilYourNextTurn]
     * spans the opponent's whole turn, which is precisely a payoff that outlives the window this
     * policy would defer past.
     *
     * And a [ModifyStatsEffect] counts only when it **pumps**. "Target creature gets -2/-2 until end
     * of turn" is removal with a duration on it: the modifier expires, the creature it killed does
     * not, so its payoff is permanent and waiting is not free. `CardIntentAnalyzer` draws the same
     * line one file over, tagging a negative toughness modifier `REMOVAL` rather than `PUMP`. A
     * modifier whose sign [AmountSign] cannot pin down (power, a pipeline variable) fails for the same
     * fail-safe reason an unrecognized leaf does; a "+X" that cannot go negative is a pump.
     */
    private fun everyPayoffExpiresThisTurn(effect: Effect): Boolean {
        val leaves = EffectWalker.leaves(effect)
        return leaves.isNotEmpty() && leaves.all { leaf ->
            when (leaf) {
                is GrantKeywordEffect -> leaf.duration == Duration.EndOfTurn
                is GrantEvasionKeywordEffect -> leaf.duration == Duration.EndOfTurn
                is GrantCantBeBlockedByChosenColorEffect -> leaf.duration == Duration.EndOfTurn
                is GrantCantBeBlockedExceptByEffect -> leaf.duration == Duration.EndOfTurn
                is GrantProtectionFromChosenColorEffect -> leaf.duration == Duration.EndOfTurn
                is GrantProtectionFromColorlessOrChosenColorEffect -> leaf.duration == Duration.EndOfTurn
                is GrantHexproofFromChosenColorEffect -> leaf.duration == Duration.EndOfTurn
                is ModifyStatsEffect ->
                    leaf.duration == Duration.EndOfTurn && isPump(leaf)
                is PreventDamageEffect -> isShield(leaf)
                else -> false
            }
        }
    }

    /**
     * Whether [effect] is a [PayoffKind.SHIELD]: damage prevented *to* one recipient until end of
     * turn. A shield over a group (Fog's "all combat damage") or one that stops a creature dealing
     * damage ([PreventionDirection.FromTarget], a Maze of Ith) is a different payoff and stays
     * unread, as does a "shield" that lets the damage through ([PreventDamageEffect.preventDamage]).
     */
    /**
     * Whether a granted trigger fires only when the creature that holds it fights — "until end of
     * turn, whenever this creature deals combat damage to a player, draw two cards" (Lyra, Tolarian
     * Archangel; Herd Heirloom; The Pride of Hull Clade), or attacks, blocks, is blocked or isn't.
     * Like a pump, it is spent in this turn's combat or wears off unused at cleanup, so it reads as
     * a [PayoffKind.CREATURE] grant on that creature.
     *
     * Bound to the holder itself ([TriggerBinding.SELF]) only: a trigger granted to an Equipment
     * about the creature it equips (Vorpal Sword's) names a different creature than the grant's
     * target, and "is dealt damage" can be spent outside combat, so both stay unread.
     */
    internal fun firesOnlyInAFight(ability: TriggeredAbility): Boolean {
        if (ability.binding != TriggerBinding.SELF) return false
        return when (val pattern = ability.trigger) {
            is EventPattern.AttackEvent, is EventPattern.BlockEvent, is EventPattern.BecomesBlockedEvent,
            is EventPattern.BecomesUnblockedEvent, is EventPattern.BlocksOrBecomesBlockedByEvent -> true
            is EventPattern.DealsDamageEvent -> pattern.damageType == DamageType.Combat
            else -> false
        }
    }

    /**
     * The creatures of ours whose combat damage to a player fires [ability], when that is its whole
     * trigger — the batched "one or more [filter] you control deal combat damage to a player"
     * (whose event reads "you control" itself), or "a [filter] deals combat damage to a player"
     * bound to any matching creature (Mistway Spy's). Null for any other trigger. See
     * [PayoffKind.CONNECT].
     */
    private fun combatDamageConnectors(ability: TriggeredAbility): GameObjectFilter? =
        when (val pattern = ability.trigger) {
            is EventPattern.OneOrMoreDealCombatDamageToPlayerEvent -> pattern.sourceFilter
            is EventPattern.DealsDamageEvent -> pattern.sourceFilter.takeIf {
                ability.binding == TriggerBinding.ANY && pattern.damageType == DamageType.Combat &&
                    pattern.recipient in PLAYER_RECIPIENTS && pattern.requires.isEmpty()
            }
            else -> null
        }

    /**
     * Whether [ability] — a trigger bound to the creature holding it — fires only on that creature's
     * combat damage to a player ("whenever this creature deals combat damage to a player, draw a
     * card"): see [canStillFight]'s `connects`.
     */
    private fun hitsAPlayerOnly(ability: TriggeredAbility): Boolean {
        val pattern = ability.trigger as? EventPattern.DealsDamageEvent ?: return false
        return ability.binding == TriggerBinding.SELF && pattern.damageType == DamageType.Combat &&
            pattern.recipient in PLAYER_RECIPIENTS
    }

    private val PLAYER_RECIPIENTS = setOf(Recipient.AnyPlayer, Recipient.Opponent, Recipient.AnotherPlayer)

    /**
     * Whether [effect] grants, until end of turn, a "when this creature dies, return it to the
     * battlefield / its owner's hand" trigger (Feign Death, Verdant Rebirth, Ashnod's
     * Intervention): protection that is spent only if the creature dies before cleanup. Public for
     * [HoldPolicy], which holds such a spell for that window, and for the AI card-reading audit.
     */
    fun returnsFromDeathThisTurn(effect: Effect): Boolean =
        effect is GrantTriggeredAbilityEffect && effect.duration == Duration.EndOfTurn &&
            CardIntentAnalyzer.returnsItselfWhenItLeaves(effect.ability)

    /**
     * Whether [effect] grants, until end of turn, a "when this creature dies, …" trigger of any kind
     * (Whisperwood Elemental's "manifest the top card of your library"): like
     * [returnsFromDeathThisTurn], a payoff spent only if the creature dies before cleanup — in a
     * fight or to something on the stack.
     */
    private fun paysOffIfItDiesThisTurn(effect: Effect): Boolean =
        effect is GrantTriggeredAbilityEffect && effect.duration == Duration.EndOfTurn &&
            CardIntentAnalyzer.firesWhenItDies(effect.ability)

    /**
     * Whether [effect] grants indestructible until end of turn — "target permanent gains
     * indestructible until end of turn" (Renegade's Getaway): like [returnsFromDeathThisTurn], a
     * protection spent only if the permanent would be destroyed before cleanup, to removal on the
     * stack or in a fight. Cast on an empty stack outside a fight it is thrown away, and a
     * permanent rider beside it (Renegade's Getaway's Servo) would otherwise pay for casting it
     * there; held for the window it answers, the same cast buys the rider too. Public for
     * [HoldPolicy], which holds such a spell for that window, and for the AI card-reading audit.
     */
    fun shieldsFromDestructionThisTurn(effect: Effect): Boolean =
        effect is GrantKeywordEffect && effect.duration == Duration.EndOfTurn &&
            effect.keyword == Keyword.INDESTRUCTIBLE.name

    /**
     * The groups of ours a spell shields from destruction until end of turn, when that is all it
     * surely does: "creatures you control gain indestructible until end of turn" (Unbreakable
     * Formation, Flawless Maneuver). Empty when any unconditional step outlives the turn or isn't
     * read here — Grand Crescendo's tokens are worth a cast with nothing to shield. A step behind an
     * "if" (an addendum) is left out: whether it happens is asked when the cast is judged.
     * Public for [HoldPolicy] and the AI card-reading audit.
     */
    fun groupShields(effect: Effect): List<GroupFilter> {
        fun steps(step: Effect): List<Effect> = when {
            step is CompositeEffect -> step.effects.flatMap(::steps)
            step.asConditional() != null -> emptyList()
            else -> listOf(step)
        }
        val unconditional = steps(effect)
        val groups = unconditional.map { step ->
            val each = step as? ForEachEffect ?: return emptyList()
            val group = (each.space as? IterationSpace.Group)?.filter ?: return emptyList()
            val body = EffectWalker.leaves(each.body)
            if (!isOurPlainGroup(group) || !body.all(::isExpiringGrant)) return emptyList()
            group.takeIf { body.any(::shieldsFromDestructionThisTurn) }
        }
        return groups.filterNotNull()
    }

    private fun isExpiringGrant(effect: Effect): Boolean =
        (effect is GrantKeywordEffect && effect.duration == Duration.EndOfTurn) ||
            (effect is ModifyStatsEffect && effect.duration == Duration.EndOfTurn)

    /** The permanents [groups] cover on this board; empty when the catalog can't evaluate the filter. */
    fun coveredBy(state: GameState, playerId: EntityId, groups: List<GroupFilter>, intents: IntentCatalog): Set<EntityId> =
        groups.flatMapTo(mutableSetOf()) {
            groupMembers(state, state.projectedState, playerId, it, sourceId = null, intents, creaturesOnly = false).orEmpty()
        }

    /**
     * Whether [effect] shields our side from opposing spells until end of turn — "spells you control
     * can't be countered [by blue or black spells] this turn" (Autumn's Veil, Veil of Summer) or
     * "creatures you control can't be the targets of blue or black spells this turn", a
     * battlefield-wide [CardsInZonesCantBeTargeted] lock its caster holds for the turn (Autumn's
     * Veil, Display of Dominance). Like [shieldsFromDestructionThisTurn] it is spent only on a spell
     * cast at us before cleanup, so cast on an empty stack it is thrown away. Public for
     * [HoldPolicy], which holds such a spell for the counter or removal it answers, and for the AI
     * card-reading audit.
     */
    fun shieldsFromSpellsThisTurn(effect: Effect): Boolean = when (effect) {
        is GrantSpellsCantBeCounteredEffect ->
            effect.duration == Duration.EndOfTurn && effect.target == EffectTarget.Controller
        is GrantStaticAbilityEffect ->
            effect.duration == Duration.EndOfTurn && effect.target == EffectTarget.Controller &&
                (effect.ability as? CardsInZonesCantBeTargeted)?.let { Zone.BATTLEFIELD in it.zones } == true
        else -> false
    }

    /** Whether [effect] is the counter half of [shieldsFromSpellsThisTurn]. */
    fun shieldsFromCountersThisTurn(effect: Effect): Boolean =
        effect is GrantSpellsCantBeCounteredEffect && shieldsFromSpellsThisTurn(effect)

    /**
     * Whether [effect] grants, until end of turn, a battlefield-entry exile — "if a creature would
     * enter and it wasn't cast, exile it instead" (Hallowed Moonlight, Mistcaller). Like a prevention
     * shield it needs no hold: raised before anything enters, it leaves the simulated board as it was,
     * and raised in response to a reanimation or a token maker, simulating that object's resolution
     * prices the creature it sends to exile. For the AI card-reading audit.
     */
    fun exilesEntriesThisTurn(effect: Effect): Boolean =
        effect is GrantReplacementEffectEffect && effect.duration == Duration.EndOfTurn &&
            CardIntentAnalyzer.exilesEnteringCreatures(effect.replacement)

    /**
     * Whether [effect] grants, until end of turn, a battlefield-entry controller redirect toward us
     * — "if a creature would enter under an opponent's control this turn, it enters under your
     * control instead" (Gather Specimens), or the token form (Crafty Cutpurse). Read like the entry
     * exile above: raised before anything enters it leaves the simulated board as it was, and raised
     * in response to an opponent's creature spell, reanimation or token maker, simulating that
     * object's resolution prices the permanent it hands us. No window of its own to hold for. For
     * the AI card-reading audit.
     */
    fun stealsEntriesThisTurn(effect: Effect): Boolean =
        effect is GrantReplacementEffectEffect && effect.duration == Duration.EndOfTurn &&
            (effect.replacement as? com.wingedsheep.sdk.scripting.RedirectEntryController)?.wouldBeController ==
            com.wingedsheep.sdk.scripting.references.Player.EachOpponent

    /**
     * Whether [effect] grants, until end of turn, "permanents enter tapped" (Due Respect). Read like
     * the entry exile above: raised before anything enters it leaves the simulated board as it was,
     * and raised in response to a creature spell or token maker, simulating that object's
     * resolution prices the permanent it taps. No window of its own to hold for. For the AI
     * card-reading audit.
     */
    fun tapsEntriesThisTurn(effect: Effect): Boolean =
        effect is GrantReplacementEffectEffect && effect.duration == Duration.EndOfTurn &&
            effect.replacement is com.wingedsheep.sdk.scripting.PermanentsEnterTapped

    /**
     * Whether [effect] sets, until end of turn, how much damage sources deal — "if a source would deal
     * damage this turn, it deals 2 damage instead" (Equal Treatment). Read like a prevention shield:
     * raised before any damage it leaves the simulated board as it was, and raised into a burn spell
     * or a combat, simulating through that damage prices both sides' changed numbers. No window of its
     * own to hold for. For the AI card-reading audit.
     */
    fun setsDamageThisTurn(effect: Effect): Boolean =
        effect is GrantReplacementEffectEffect && effect.duration == Duration.EndOfTurn &&
            effect.replacement is com.wingedsheep.sdk.scripting.SetDamageAmount

    /**
     * Whether [effect] hands a card in a graveyard a way to be cast until end of turn — "target
     * instant or sorcery card in your graveyard gains flashback until end of turn" (Dralnu, Lich Lord;
     * Flashback; Archmage's Newt), harmonize (Songcrafter Mage) or escape (Desdemona). The grant is
     * spent on the cast it makes legal, in the window it is granted in: `Strategist` scores the line as
     * at least that cast ([com.wingedsheep.ai.engine.AiProfile.castGrantedGraveyardCards]), and where
     * the granted card can't be cast before the grant ends there is no such cast and passing beats it.
     * No window of its own to hold for. For the AI card-reading audit.
     */
    fun spentOnTheCastItGrants(effect: Effect): Boolean = when (effect) {
        is ForEachEffect -> effect.space is IterationSpace.Collection &&
            EffectWalker.leaves(effect.body).singleOrNull()?.let(::spentOnTheCastItGrants) == true
        is GrantStaticAbilityEffect -> effect.duration == Duration.EndOfTurn && effect.target == EffectTarget.Controller &&
            (effect.ability as? GraveyardPlayRule)?.mode == GraveyardPlayRule.Mode.OTHERS_AS_OWN
        is GrantFlashbackEffect -> effect.duration == Duration.EndOfTurn
        is com.wingedsheep.sdk.scripting.effects.GrantHarmonizeEffect -> effect.duration == Duration.EndOfTurn
        is com.wingedsheep.sdk.scripting.effects.GrantEscapeEffect -> effect.duration == Duration.EndOfTurn
        else -> false
    }

    /**
     * Whether [effect] keeps its caster in the game for the turn — "you can't lose the game this
     * turn and your opponents can't win the game this turn" handed to the caster (Angel's Grace), or
     * Ali from Cairo's "damage can't reduce your life total below 1" floor granted until end of turn
     * (Angel's Grace, Angel of Grace). Read like a prevention shield: raised before anything could
     * finish us it leaves the simulated board as it was, so it isn't cast for nothing, and raised in
     * response to lethal burn or in combat, simulating through that damage prices the game it saves.
     * No window of its own to hold for. For the AI card-reading audit.
     */
    fun shieldsFromLossThisTurn(effect: Effect): Boolean = when (effect) {
        is GrantStaticAbilityEffect ->
            effect.duration == Duration.EndOfTurn && effect.target == EffectTarget.Controller &&
                when (val ability = effect.ability) {
                    is com.wingedsheep.sdk.scripting.GrantCantLoseGame ->
                        ability.affected == com.wingedsheep.sdk.scripting.references.Player.You
                    is com.wingedsheep.sdk.scripting.GrantCantWinGame ->
                        ability.affected == com.wingedsheep.sdk.scripting.references.Player.EachOpponent
                    else -> false
                }
        is GrantReplacementEffectEffect -> floorsOwnLifeThisTurn(effect)
        else -> false
    }

    /** Whether [effect] is the life-floor half of [shieldsFromLossThisTurn]. */
    fun floorsOwnLifeThisTurn(effect: GrantReplacementEffectEffect): Boolean =
        effect.duration == Duration.EndOfTurn &&
            ((effect.replacement as? com.wingedsheep.sdk.scripting.LifeLossFloor)?.appliesTo as?
                com.wingedsheep.sdk.scripting.EventPattern.LifeLossEvent)?.player ==
            com.wingedsheep.sdk.scripting.references.Player.You

    /**
     * Whether [effect] grants, until end of turn, +1/+1 counters on each creature of ours that
     * enters (Zameck Guildmage, Combine Guildmage) — a [PayoffKind.ENTRY]. Public for the AI
     * card-reading audit.
     */
    fun countersEntriesThisTurn(effect: Effect): Boolean =
        effect is GrantReplacementEffectEffect && effect.duration == Duration.EndOfTurn &&
            CardIntentAnalyzer.countersOwnEnteringCreatures(effect.replacement)

    /** Whether [effect] is a [PayoffKind.ISOLATE]: all combat damage to and by one creature prevented this turn. */
    private fun isIsolation(effect: Effect): Boolean =
        effect is PreventDamageEffect && effect.duration == Duration.EndOfTurn && effect.preventDamage &&
            effect.direction == PreventionDirection.Both &&
            effect.scope == com.wingedsheep.sdk.scripting.effects.PreventionScope.CombatOnly && effect.recipientGroup == null &&
            effect.onPrevented == null && effect.amount == null

    private fun isShield(effect: Effect): Boolean =
        effect is PreventDamageEffect && effect.duration == Duration.EndOfTurn && effect.preventDamage &&
            effect.direction == PreventionDirection.ToTarget && effect.recipientGroup == null

    /**
     * Whether [effect] is a [PayoffKind.SILENCE]: all damage a source would deal this turn
     * prevented, with no recipient clause — a chosen source, or the target it names. A reflecting
     * shield ([PreventDamageEffect.onPrevented], Deflecting Palm) buys the reflected damage too, and
     * stays unread.
     */
    private fun isSilence(effect: Effect): Boolean =
        effect is PreventDamageEffect && effect.duration == Duration.EndOfTurn && effect.preventDamage &&
            effect.direction == PreventionDirection.FromTarget && effect.recipientGroup == null &&
            effect.onPrevented == null && effect.amount == null &&
            (effect.sourceFilter is PreventionSourceFilter.Chosen || effect.sourceFilter == PreventionSourceFilter.AnySource)

    /** Whether [effect] raises one stat by a printed number and lowers the other by one ("+2/-2", "-1/+1"). */
    private fun isFixedTrade(effect: ModifyStatsEffect): Boolean {
        val power = (effect.powerModifier as? DynamicAmount.Fixed)?.amount ?: return false
        val toughness = (effect.toughnessModifier as? DynamicAmount.Fixed)?.amount ?: return false
        return (power > 0 && toughness < 0) || (power < 0 && toughness > 0)
    }

    /** Whether [effect] only ever adds stats — see [everyPayoffExpiresThisTurn]. */
    private fun isPump(effect: ModifyStatsEffect): Boolean {
        val sign = statsSign(effect.powerModifier, effect.toughnessModifier)
        return sign == AmountSign.GAIN || sign == AmountSign.ZERO
    }

    /**
     * Whether a window at least as good as this one is still coming this turn.
     *
     * **The deadline is one step earlier on our own turn than on theirs**, and the asymmetry is
     * load-bearing rather than fussy — it is the difference between holding a grant and throwing
     * away the attack it was for.
     *
     * *Their turn* releases at [Step.DECLARE_ATTACKERS]. That is the last window an evasion grant
     * can still change a block (CR 509.1a — a creature with flying can be blocked only by a
     * creature with flying or reach, and blockers are declared in the next step), and by then the
     * attack is known, which is the whole reason to wait.
     *
     * *Our turn* releases at [Step.BEGIN_COMBAT], one step sooner, because our attack is declared
     * *in* `DECLARE_ATTACKERS` and the AI receives priority there only after declaring. `CombatAdvisor`
     * reads the board as it stands, so a grant held past begin-combat is not in force when the
     * attack is chosen: the 2/2 that would have attacked as a flier stays home, and the floor has
     * cost the line it was protecting. Begin-combat is the last window that is still strictly better
     * than the main phase (a flash blocker may have appeared) *and* still ahead of the declaration.
     *
     * Both are the earliest of the last-useful windows across the grants this covers rather than the
     * latest — a raw +3/+0 could honestly wait until after blocks — and releasing early is the
     * conservative direction: from there on this policy says nothing and the leaf score decides, so
     * it can cost the AI a slightly early activation but can never make it miss the payoff.
     *
     * A turn where no attackers are declared still passes through the declare-attackers step, so on
     * the opponent's turn the floor is released there with nothing attacking — and the leaf score,
     * not this policy, then decides. With no combat the grant had nothing to buy in the first place,
     * so the score sees no payoff for paying a card to watch it expire in the end step.
     */
    private fun laterWindowIsStillAhead(state: GameState, playerId: EntityId, untilBlocks: Boolean = false): Boolean =
        if (untilBlocks) state.step in BEFORE_BLOCKS
        else if (state.isActiveTurnFor(playerId)) state.step in BEFORE_OUR_ATTACK
        else state.step in BEFORE_THEIR_ATTACK

    /**
     * Whether everything [effect] buys is a keyword that changes only what the creature's damage
     * *does* — [SPENT_ONLY_IN_DAMAGE] — so the window after blockers are declared is strictly
     * better than any before it, on either side's turn.
     *
     * [laterWindowIsStillAhead]'s ordinary deadline is the last window that can still change a
     * declaration, because most grants change one: evasion decides who can block, and a pump,
     * deathtouch or first strike decides who survives, which is what the block and attack planners
     * read off the board. Lifelink decides neither. It adds life to damage dealt and nothing else,
     * so a blocker gains nothing from having it before it blocks, and an attacker gains nothing
     * from having it before blocks are known. Once they are, [nothingCanSpend] refuses it on a
     * creature that is not in the fight, and on one that is the simulation carries the line through
     * combat damage, so the leaf prices the life actually gained against the cost — two life at 20
     * is not worth a card; two life at 2 is.
     *
     * Off the 2026-10-19 log review: Hardened Academic pitching a card for lifelink in the
     * opponent's declare-attackers step and then not blocking, and pitching one before blocks while
     * attacking an empty board at 20 life.
     */
    private fun waitsForBlocks(effect: Effect): Boolean =
        expiringPayoffs(effect)?.all { it.kind == PayoffKind.CREATURE && it.keyword in SPENT_ONLY_IN_DAMAGE } == true

    /**
     * Whether [ability] buys only a damage-only keyword ([waitsForBlocks]) at instant speed while
     * blockers are still to be declared — a hold none of [holds]' releases apply to.
     *
     * The ordinary deferral stands down for a stack object that threatens our board and for
     * [Patience]'s releases (lethal against us, a full hand). Each is a reason a grant might be
     * needed *now*: indestructible answers a wrath, a pump answers a burn spell, a blocker's
     * deathtouch is what keeps us alive. Lifelink is none of those. It answers nothing on the stack,
     * and the life it gains exists only once its creature deals damage — so with lethal on board it
     * is worth most exactly where this defers it to, on the creature that turned out to block. And
     * the ability is still there at the same cost after blocks, so even a full hand loses nothing
     * by waiting.
     *
     * Off a live game report (2026-12-02), Hardened Academic twice: a card pitched in the opponent's
     * main phase with the opponent's own lifegain triggers on the stack (the stack release), and one
     * pitched in our own main phase while facing a lethal attacker, the Academic then tapped for
     * Warden of the Inner Sky's cost (the lethal release).
     *
     * One thing on the stack does spend lifelink early: an opposing spell or ability that targets
     * the creature the grant lands on, since that may be a fight, and a fight deals damage. This
     * hold stands down for that case alone ([cardForLifeWeDoNotNeed] may still refuse it). Our own
     * fight spell is not read, and neither is a fight aimed at another creature a group grant
     * would cover.
     */
    private fun damageOnlyGrantWaitsForBlocks(
        state: GameState,
        playerId: EntityId,
        ability: ActivatedAbility,
        activation: ActivateAbility?,
    ): Boolean {
        if (ability.timing != TimingRule.InstantSpeed) return false
        if (state.step !in BEFORE_BLOCKS) return false
        if (!waitsForBlocks(ability.effect)) return false
        val recipients = buildSet {
            activation?.sourceId?.let(::add)
            activation?.targets.orEmpty().forEach { if (it is ChosenTarget.Permanent) add(it.entityId) }
        }
        return state.stack.none { stackId ->
            val container = state.getEntity(stackId) ?: return@none false
            container.get<ControllerComponent>()?.playerId != playerId &&
                container.get<TargetsComponent>()?.targets.orEmpty().any { target ->
                    target is ChosenTarget.Permanent && target.entityId in recipients
                }
        }
    }

    /**
     * Whether [ability] discards a card to buy only a damage-only keyword ([waitsForBlocks]) while
     * our life total is healthy — a card traded for life that is not under pressure.
     *
     * Once blocks are in, [damageOnlyGrantWaitsForBlocks] hands the grant back to the leaf, which
     * prices the life gained against the card. The leaf counts cards without reading them
     * (`CardAdvantage`): from a hand of four to seven the marginal card is worth 0.8, and two life
     * above [HEALTHY_LIFE] is worth 1.0, so the trade came out ahead whenever the hand was not
     * nearly empty. Off a live game report (2026-12-02): turn 3, the Academic unblocked into an
     * empty board at 20 life, and Terror of the Peaks pitched from a four-card hand for two life.
     *
     * So above [HEALTHY_LIFE] the card stays in hand, with three ways out that keep the leaf in
     * charge: [Patience.releasedOutright] (a hand at maximum size is discarding anyway; lethal
     * against us makes every life point count), and a surplus land in hand
     * (`CardAdvantage.surplusLands`), which is the card a flood is glad to pitch.
     *
     * Narrow on purpose: only a grant to the source itself, and only while its power is at most
     * [SMALL_LIFELINK_GAIN] — a bigger body, or a grant aimed elsewhere, gains life the leaf may
     * rightly price above a card. Not step-limited: where no fight is left [nothingCanSpend]
     * refuses the grant anyway.
     *
     * Known refusals this does not see, all above [HEALTHY_LIFE]: a deck that wants the discard
     * itself (threshold on Cabal Initiate, madness, a reanimation target) and one that is paid for
     * gaining life ("whenever you gain life").
     */
    private fun cardForLifeWeDoNotNeed(
        state: GameState,
        playerId: EntityId,
        ability: ActivatedAbility,
        activation: ActivateAbility?,
    ): Boolean {
        fun discards(cost: AbilityCost): Boolean = when (cost) {
            is AbilityCost.Atom -> cost.atom is CostAtom.Discard
            is AbilityCost.Composite -> cost.costs.any(::discards)
            else -> false
        }
        if (!discards(ability.cost) || !waitsForBlocks(ability.effect)) return false
        if (expiringPayoffs(ability.effect)?.all { it.target == EffectTarget.Self } != true) return false
        val power = activation?.sourceId?.let { state.projectedState.getPower(it) } ?: return false
        if (power > SMALL_LIFELINK_GAIN) return false
        if (state.lifeTotal(playerId) <= HEALTHY_LIFE) return false
        if (CardAdvantage.surplusLands(state, playerId) > 0) return false
        return !Patience.releasedOutright(state, state.projectedState, playerId)
    }

    /**
     * The life total above which `LifeDifferential.lifeValue` is at its flattest (half a point per
     * life): a life total not under pressure — see [cardForLifeWeDoNotNeed].
     */
    private const val HEALTHY_LIFE = 15

    /**
     * The most life a lifelink grant can gain per hit and still be worth less than a card at a
     * healthy life total — Hardened Academic's two power. See [cardForLifeWeDoNotNeed].
     */
    private const val SMALL_LIFELINK_GAIN = 2

    /**
     * Whether anything on the stack is a reason to spend the grant *now* rather than later.
     *
     * Three ways to be one, and they are ordered from the cheapest question to the most
     * information-hungry:
     *
     *  1. **It points at a permanent we control.** No intent needed and it catches the whole shape
     *     of spot removal, a fight, a bounce, a tapper — anything that names one of our permanents
     *     is something a grant might answer, and this policy has no business ranking those.
     *  2. **We cannot read it, and it is not ours.** The same "silence is not a veto" line
     *     [HoldPolicy.responseWindowFor] takes: an unknown opposing spell is not evidence that
     *     waiting is safe.
     *  3. **We can read it, it is not ours, and it answers a board.** This is the clause a sweeper
     *     needs. A Wrath of God names no targets at all, so clause 1 never sees it, and an ability
     *     that grants indestructible until end of turn is exactly the thing you activate in
     *     response to one — a floor that deferred past it would be actively losing the board.
     *
     * Our own spells and abilities are excluded throughout, and that test runs **first**: an ETB
     * trigger of ours resolving is not a deadline, and treating it as one would release the floor on
     * most turns for no reason. Clause 1 used to run ahead of it, so our own spell aimed at our own
     * creature read as a threat — a Rocky Rebuke of ours targeting our Avatar Kyoshi released the
     * floor, and the AI tapped Deserter's Disciple to make a creature that was not attacking
     * unblockable, after attackers were declared.
     *
     * The position that motivated this file has an opposing *creature spell* on the stack — read,
     * not ours, and carrying none of [THREATENS_A_BOARD] — so the floor correctly stands there.
     */
    private fun somethingOnTheStackThreatensUs(
        state: GameState,
        playerId: EntityId,
        intents: IntentCatalog,
    ): Boolean {
        if (state.stack.isEmpty()) return false
        val projected = state.projectedState
        return state.stack.any { stackId ->
            val container = state.getEntity(stackId) ?: return@any false

            // Ours: never a deadline, whatever it points at. Read off the base state — the
            // projected-state rule is about battlefield permanents, and this is the stack.
            if (container.get<ControllerComponent>()?.playerId == playerId) return@any false

            val aimedAtUs = container.get<TargetsComponent>()?.targets.orEmpty().any { target ->
                target is ChosenTarget.Permanent && projected.getController(target.entityId) == playerId
            }
            if (aimedAtUs) return@any true

            val intent = intents.forStackObject(container) ?: return@any true
            intent.tags.any { it in THREATENS_A_BOARD }
        }
    }

    /**
     * Tags that answer a board rather than build one — the stack objects a grant is plausibly a
     * response to even when they name no target.
     *
     * The same set [AmbushWindow.ANSWERS_THEIR_BOARD] names, and for a mirrored reason: there it is
     * "this ETB wants to happen before we attack", here it is "this is a deadline we must not defer
     * past". [IntentTag.SWEEPER] is the member that earns the set — it is the one shape that cannot
     * be caught by looking at targets, because a wrath has none.
     */
    private val THREATENS_A_BOARD = setOf(
        IntentTag.REMOVAL, IntentTag.EXILE_REMOVAL, IntentTag.SWEEPER, IntentTag.NEUTRALIZE,
        IntentTag.TAPPER, IntentTag.FIGHT,
    )

    /** Every step before we choose our attackers — see [laterWindowIsStillAhead]. */
    private val BEFORE_OUR_ATTACK = setOf(
        Step.UNTAP, Step.UPKEEP, Step.DRAW, Step.PRECOMBAT_MAIN,
    )

    /** [BEFORE_OUR_ATTACK] plus the step where their attack is not yet known. */
    private val BEFORE_THEIR_ATTACK = BEFORE_OUR_ATTACK + Step.BEGIN_COMBAT

    /** Every step before blockers are declared, on either side's turn — see [waitsForBlocks]. */
    private val BEFORE_BLOCKS = BEFORE_THEIR_ATTACK + Step.DECLARE_ATTACKERS

    /**
     * Every step in which, on either side of the table, no attacker has been declared yet — the
     * same set as [BEFORE_THEIR_ATTACK], named for what [canStillFight] reads it as.
     */
    private val UNTIL_ATTACKERS_DECLARED = BEFORE_THEIR_ATTACK

    /** Attackers declared and combat damage still to come — see [canStillFight]. */
    private val FIGHT_STILL_AHEAD = setOf(
        Step.DECLARE_ATTACKERS, Step.DECLARE_BLOCKERS, Step.FIRST_STRIKE_COMBAT_DAMAGE,
    )

    /**
     * Keywords that change a fight only when the attacker is blocked — see [canStillFight]. Double
     * strike and lifelink are left out on purpose: both still matter against an empty board.
     */
    private val MATTERS_ONLY_WHEN_BLOCKED = setOf(
        Keyword.FIRST_STRIKE, Keyword.DEATHTOUCH, Keyword.INDESTRUCTIBLE, Keyword.TRAMPLE,
    ).map { it.name }.toSet()

    /**
     * Keywords whose whole payoff is turning away a spell or ability that targets — hexproof and
     * shroud change no fight. Granted until end of turn by something that can still answer at
     * instant speed, they are worth buying only in response to a targeted threat; on an empty stack
     * the same grant is still there when one arrives. Off a live misplay report (2026-11-07):
     * Liliana the Faultless discarding a card in the opponent's declare-attackers step to give a
     * creature hexproof, with nothing on the stack.
     */
    private val SPENT_ONLY_AGAINST_TARGETING = setOf(Keyword.HEXPROOF, Keyword.SHROUD).map { it.name }.toSet()

    /**
     * Keywords that change only what a creature's combat damage does — not who can block it, not
     * who survives the fight. See [waitsForBlocks].
     */
    private val SPENT_ONLY_IN_DAMAGE = setOf(Keyword.LIFELINK.name)

    /** The keywords a land-type change can open a path for — see [canStillMatter]. */
    private val LANDWALK_KEYWORDS = Keyword.LANDWALK.map { it.name }.toSet()
}
