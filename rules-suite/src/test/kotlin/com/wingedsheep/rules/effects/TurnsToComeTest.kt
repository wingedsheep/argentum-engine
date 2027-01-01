package com.wingedsheep.rules.effects

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.mechanics.combat.CombatDeclarationControl
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** Effects on turns still to come: parts skipped or taken over, extra turns with strings attached, and triggers that wait for a step. */
class TurnsToComeTest : RulesTest({
    val creatures = Filter.Creature
    val bear = creature(2, 2)

    section("Skipping") {
        rule("614.10", "every untap step") {
            you.controls(static(SkipStepOrPhase(TurnPart.UNTAP_STEP, Player.Each)))
            val sleeper = opponent.controls(bear, tapped = true)
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            sleeper.isTapped shouldBe true
        }
        rule("614.10", "the upkeep step") {
            opponent.controls(static(SkipStepOrPhase(TurnPart.UPKEEP_STEP)))
            you.controls(enchantment { countsEach(Triggers.anyPlayer.beginningOf(Step.UPKEEP)) })
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            you.counters(CounterType.ENERGY) shouldBe 0
        }
        rule("500.11", "the draw step, with nothing that would happen at its beginning") {
            you.controls(enchantment { countsEach(Triggers.anyPlayer.beginningOf(Step.DRAW)) })
            fun Game.drawStepsOfNextTurn() {
                advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
                advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            }
            you.does(opponent) { Effects.SkipNextStepOrPhase(TurnPart.DRAW_STEP, it) }
            drawStepsOfNextTurn()
            (you.counters(CounterType.ENERGY) to opponent.hand.size) shouldBe (1 to 0)
            opponent.controls(static(SkipStepOrPhase(TurnPart.DRAW_STEP)))
            drawStepsOfNextTurn()
            (you.counters(CounterType.ENERGY) to opponent.hand.size) shouldBe (2 to 0)
        }
        rule("614.10", "the next combat phase") {
            you.does(opponent) { Effects.SkipNextStepOrPhase(TurnPart.COMBAT_PHASE, it) }
            opponent.controls(creature(2, 2) { staticAbility { ability = MustAttack() } })
            advanceTo(Step.POSTCOMBAT_MAIN, whose = opponent)
            you.life shouldBe 20
        }
        rule("614.10", "the next combat phase, when that is an additional one") {
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            val combats = you.controls(enchantment { countsEach(Triggers.anyPlayer.beginningOf(Step.BEGIN_COMBAT)) })
            opponent.does(Effects.AddCombatPhase)
            you.does(opponent) { Effects.SkipNextStepOrPhase(TurnPart.COMBAT_PHASE, it) }
            advanceTo(Step.END)
            combats.onBattlefield shouldBe true
            you.counters(CounterType.ENERGY) shouldBe 1
            advanceTo(Step.END, whose = you)
            advanceTo(Step.END, whose = opponent)
            you.counters(CounterType.ENERGY) shouldBe 3
        }
        rule("614.10", "both main phases of this turn") {
            advanceTo(Step.UPKEEP, whose = opponent)
            you.controls(enchantment { countsEach(Triggers.anyPlayer.beginningOf(Step.PRECOMBAT_MAIN)); countsEach(Triggers.anyPlayer.beginningOf(Step.POSTCOMBAT_MAIN)) })
            you.does(opponent) { Effects.SkipStepOrPhaseThisTurn(TurnPart.MAIN_PHASE, it) }
            advanceTo(Step.END)
            activePlayer shouldBe opponent
            you.counters(CounterType.ENERGY) shouldBe 0
        }
        rule("502.3", "untapping, for the creatures there now but not later ones") {
            val now = opponent.controls(bear, tapped = true)
            you.does(opponent) { Effects.SkipUntap(it, creatures, lockedAtResolution = true) }
            val later = opponent.controls(bear, tapped = true)
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            (now.isTapped to later.isTapped) shouldBe (true to false)
        }
        rule("702.26a", "phased out until this leaves, and tapped when back") {
            val cell = you.controls(enchantment {
                triggeredAbility { trigger = Triggers.self.leaves(); effect = Effects.PhaseInLinkedToSource() }
                activatedAbility { cost = Costs.Free; val it = target(TargetFilter.Creature); effect = Effects.PhaseOutUntilLeaves(it, tapOnPhaseIn = true) }
            })
            val prisoner = opponent.controls(bear)
            you.activates(cell, prisoner)
            resolve()
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            (prisoner in opponent.battlefield) shouldBe false
            you.does(cell) { Effects.Destroy(it) }
            (prisoner in opponent.battlefield && prisoner.isTapped) shouldBe true
        }
        rule("702.26a", "phased out until an ability brings it back, not merely until this leaves") {
            fun cell() = you.controls(enchantment {
                activatedAbility { cost = Costs.Free; val it = target(TargetFilter.Creature); effect = Effects.PhaseOutUntilLeaves(it, returnsByAbility = true) }
                activatedAbility { cost = Costs.Free; effect = Effects.PhaseInLinkedToSource() }
            })
            fun imprisoned(cell: Obj) = opponent.controls(bear).also { you.activates(cell, it); resolve() }
            val (open, broken) = cell() to cell()
            val (freed, lost) = imprisoned(open) to imprisoned(broken)
            you.does(broken) { Effects.Destroy(it) }
            you.activates(open, index = 1)
            resolve()
            listOf(freed, lost).map { it in opponent.battlefield } shouldBe listOf(true, false)
        }
        rule("614.10a", "the next two combat phases, when told to skip the next one twice") {
            repeat(2) { you.does(opponent) { Effects.SkipNextStepOrPhase(TurnPart.COMBAT_PHASE, it) } }
            you.controls(enchantment { countsEach(Triggers.anOpponent.beginningOf(Step.BEGIN_COMBAT)) })
            for (combats in listOf(0, 0, 1)) {
                advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
                advanceTo(Step.POSTCOMBAT_MAIN)
                you.counters(CounterType.ENERGY) shouldBe combats
                advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            }
        }
        rule("514.2", "ends with the turn: a creature saddled by an effect, and one more counter wherever counters go") {
            val mount = you.controls(creature(3, 3) { countsEach(Triggers.self.becomesSaddled()) })
            val counter: (EffectTarget) -> Effect = { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
            you.does(mount) { Effects.BecomeSaddled(it) then Effects.GrantCounterPlacementModifier() }
            you.does(mount, counter)
            mount.stats shouldBe (5 to 5)
            matching(Filter.Creature.saddled()) shouldBe setOf(mount)
            advanceTo(Step.UPKEEP)
            matching(Filter.Creature.saddled()) shouldBe emptySet()
            you.does(mount, counter)
            mount.stats shouldBe (6 to 6)
        }
        rule("502.3", "its own next untap step, whoever controls the creature when it is told so") {
            val wizard = you.controls(creature(0, 1) { activatedAbility {
                cost = Costs.Tap
                effect = gainLife() then Effects.SkipUntap(EffectTarget.Controller, Filter.Any.sourceItself(), lockedAtResolution = true)
            } })
            you.activates(wizard)
            opponent.casts(targeting(TargetFilter.Creature) { Effects.GainControl(it, Duration.EndOfTurn) }, wizard)
            resolve()
            wizard.controller shouldBe opponent
            for (tapped in listOf(true, false)) {
                advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
                advanceTo(Step.PRECOMBAT_MAIN, whose = you)
                wizard.isTapped shouldBe tapped
            }
        }
        rule("614.10a", "both the extra combat phase and the one of the turn itself") {
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            you.controls(enchantment { countsEach(Triggers.anyPlayer.beginningOf(Step.BEGIN_COMBAT)) })
            opponent.does(Effects.AddCombatPhase)
            repeat(2) { you.does(opponent) { Effects.SkipNextStepOrPhase(TurnPart.COMBAT_PHASE, it) } }
            advanceTo(Step.END)
            you.counters(CounterType.ENERGY) shouldBe 0
            advanceTo(Step.END, whose = you)
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }

    section("Extra turns") {
        fun Game.anExtraTurn(effect: Effect) { you.does(effect); advanceTo(Step.END); advanceTo(Step.UPKEEP); activePlayer shouldBe you }
        rule("500.7", "after which you lose the game") {
            anExtraTurn(Effects.TakeExtraTurn(loseAtEndStep = true))
            advanceTo(Step.END)
            resolve()
            you.hasLost shouldBe true
        }
        rule("500.7", "without an untap step") {
            val sleeper = you.controls(bear, tapped = true)
            anExtraTurn(Effects.TakeExtraTurn(skipUntapStep = true))
            sleeper.isTapped shouldBe true
        }
        rule("615.12", "during which damage can't be prevented") {
            anExtraTurn(Effects.TakeExtraTurn(damageCantBePrevented = true))
            opponent.does(opponent) { Effects.PreventDamage(target = it, amount = DynamicAmounts.fixed(5)) }
            you.resolves(damageSpell(3), opponent)
            opponent.life shouldBe 17
        }
        fact("during which power-up abilities can't be activated") {
            val hero = you.controls(creature(1, 1) { activatedAbility { isPowerUp = true; cost = Costs.Free; effect = gainLife() } })
            anExtraTurn(Effects.TakeExtraTurn(powerUpAbilitiesCantBeActivated = true))
            illegal { you.activates(hero) }
        }
        rule("500.9", "a second upkeep right after the first, once") {
            you.controls(enchantment {
                countsEach(Triggers.anyPlayer.beginningOf(Step.UPKEEP))
                triggeredAbility { trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP); interveningIf = Conditions.IsFirstUpkeepStepOfTurn; effect = Effects.AddAdditionalUpkeepSteps(1, afterThisStep = true) }
            })
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            you.counters(CounterType.ENERGY) shouldBe 2
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            you.counters(CounterType.ENERGY) shouldBe 4
        }
    }

    section("Taken over") {
        rule("724.1", "even when that combat phase is an additional one") {
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            opponent.does(Effects.AddCombatPhase)
            you.does(opponent) { Effects.HijackNextCombatPhase(it) }
            advanceTo(Step.BEGIN_COMBAT)
            CombatDeclarationControl.inputActorFor(state, opponent.id) shouldBe you.id
            advanceTo(Step.END_COMBAT)
            advanceTo(Step.BEGIN_COMBAT)
            CombatDeclarationControl.inputActorFor(state, opponent.id) shouldBe opponent.id
        }
        rule("724.1", "another player's next combat phase, but no more of the turn") {
            you.does(opponent) { Effects.HijackNextCombatPhase(it) }
            val pawn = opponent.controls(bear)
            fun youAct() = CombatDeclarationControl.inputActorFor(state, opponent.id) == you.id
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            youAct() shouldBe false
            advanceTo(Step.BEGIN_COMBAT)
            youAct() shouldBe true
            attack(pawn)
            advanceTo(Step.POSTCOMBAT_MAIN)
            youAct() shouldBe false
        }
    }

    section("A trigger that waits for a step") {
        for (leaves in listOf("never", "before", "in response")) rule("603.4", "an intervening if is checked as the step arrives and again on resolution, card leaves: $leaves") {
            val tracked = you.controls(bear)
            you.does(Effects.Pipeline {
                val cards = gather(Filter.Creature)
                run(Effects.CreateDelayedTrigger(
                    step = Step.END, carry = listOf(cards), interveningIf = Conditions.CollectionContainsMatch(cards), effect = gainLife()
                ))
            })
            if (leaves == "before") you.does(tracked) { Effects.ReturnToHand(it) }
            advanceTo(Step.END)
            state.stack.isEmpty() shouldBe (leaves == "before")
            if (leaves == "in response") you.casts(targeting(TargetFilter.Creature) { Effects.ReturnToHand(it) }, tracked)
            resolve()
            you.life shouldBe if (leaves == "never") 21 else 20
        }
        rule("603.7c", "returns only the exiled cards still in exile as it resolves") {
            val (kept, lost) = you.holds(bear) to you.holds(bear)
            you.does(Effects.Pipeline {
                val exiled = gather(Zone.HAND)
                exile(exiled)
                run(Effects.CreateDelayedTrigger(step = Step.END, carry = listOf(exiled), effect = Effects.Pipeline { toHand(exiled) }))
            })
            listOf(kept, lost).map { it.zone } shouldBe listOf(Zone.EXILE, Zone.EXILE)
            advanceTo(Step.END)
            you.does(lost) { Effects.Move(it, Zone.GRAVEYARD) }
            resolve()
            listOf(kept, lost).map { it.zone } shouldBe listOf(Zone.HAND, Zone.GRAVEYARD)
        }
        /** The life you have at the end of this turn and of each turn after it, when every time [trigger] goes off is worth 1. */
        fun Section.waits(words: String, vararg lives: Int, trigger: () -> Effect) = rule("603.7b", words) {
            you.does(trigger())
            lives.map { advanceTo(Step.END); resolve(); you.life.also { advanceTo(Step.UPKEEP); resolve() } } shouldBe lives.toList()
        }
        waits("the next end step", 21, 21) { Effects.CreateDelayedTrigger(step = Step.END, timing = DelayedTriggerTiming.NEXT_END_STEP, effect = gainLife()) }
        for (timing in listOf(DelayedTriggerTiming.CURRENT_TURN_OR_LATER, DelayedTriggerTiming.NEXT_END_STEP)) {
            rule("513.2", "the next turn's end step, if this turn's has begun: $timing") {
                advanceTo(Step.END)
                you.does(Effects.CreateDelayedTrigger(step = Step.END, timing = timing, effect = gainLife()))
                advanceTo(Step.UPKEEP)
                you.life shouldBe 20
                advanceTo(Step.END)
                resolve()
                you.life shouldBe 21
            }
        }
        waits("the next turn's upkeep", 20, 21, 21) { Effects.CreateDelayedTrigger(step = Step.UPKEEP, timing = DelayedTriggerTiming.NEXT_TURN, effect = gainLife()) }
        waits("the end of combat, this turn only", 21, 21) { Effects.CreateDelayedTrigger(step = Step.END_COMBAT, timing = DelayedTriggerTiming.THIS_TURN_ONLY, effect = gainLife()) }
        rule("603.7b", "one trigger sacrifices the created tokens together at your own next upkeep") {
            you.does(Effects.CreateToken(power = 1, toughness = 1, count = 2, creatureTypes = setOf("Bear")) then
                Effects.CreateDelayedTrigger(
                    step = Step.UPKEEP, fireOnPlayer = EffectTarget.Controller,
                    expiry = DelayedTriggerExpiry.Never, fireOnce = true,
                    carry = listOf(CollectionSlot.CreatedTokens),
                    effect = Effects.Pipeline { sacrifice(filter(CollectionSlot.CreatedTokens, Filter.Permanent.youControl())) }
                ))
            advanceTo(Step.UPKEEP, opponent)
            resolve()
            you.tokens.size shouldBe 2
            advanceTo(Step.UPKEEP, you)
            state.stack.size shouldBe 1
            resolve()
            you.tokens.size shouldBe 0
        }
        rule("603.7b", "your next main phase, whichever of the two") {
            advanceTo(Step.BEGIN_COMBAT)
            you.does(Effects.CreateDelayedTrigger(step = Step.PRECOMBAT_MAIN, stepScope = DelayedTriggerStepScope.ANY_MAIN_PHASE, fireOnPlayer = EffectTarget.PlayerRef(Player.You), effect = gainLife()))
            advanceTo(Step.POSTCOMBAT_MAIN)
            resolve()
            you.life shouldBe 21
        }
        rule("603.7b", "each combat this turn") {
            you.does(Effects.CreateDelayedTrigger(step = Step.BEGIN_COMBAT, repeatAtEachMatchingStep = true, expiry = DelayedTriggerExpiry.EndOfTurn, effect = gainLife()) then Effects.AddCombatPhase)
            advanceTo(Step.BEGIN_COMBAT); resolve()
            advanceTo(Step.END_COMBAT); advanceTo(Step.BEGIN_COMBAT); resolve()
            you.life shouldBe 22
        }
        rule("603.12", "right away, when you do, without a choice") {
            val victim = opponent.controls(bear)
            you.does(Effects.ReflexiveTrigger(Effects.CreateToken(1, 1, creatureTypes = setOf("Faerie")), optional = false) {
                effect = Effects.Tap(target(TargetFilter.CreatureOpponentControls))
            })
            if (decision != null) chooseTargets(victim)
            resolve()
            victim.isTapped shouldBe true
        }
        rule("603.12", "asking for its target with its own text, not the action already done") {
            opponent.controls(bear)
            fun promptAfter(authored: String?, action: Effect = Effects.GainLife(1)): String? {
                you.does(Effects.ReflexiveTrigger(action, optional = false, descriptionOverride = authored) {
                    effect = Effects.Tap(target(TargetFilter.Creature))
                })
                val prompt = pending<ChooseTargetsDecision>().context.effectHint
                chooseTargets(opponent.battlefield.first())
                resolve()
                return prompt
            }
            you.controls(bear)
            val unwritten = promptAfter(null)
            listOf(
                "You may gain 1 life. When you do, tap target creature.",
                "When this creature enters, you may gain 1 life. When you do, tap target creature.",
                "Gain 1 life. When you gain life this way, tap target creature.",
                "You may pay {1} any number of times. When you pay this cost one or more times, tap target creature.",
                "tap target creature."
            ).map { promptAfter(it)?.lowercase() }.toSet() shouldBe setOf("tap target creature.")
            promptAfter("You may gain 1 life") shouldBe unwritten
        }
        rule("603.12", "not at all, when there was nothing to sacrifice") {
            val victim = opponent.controls(bear)
            you.does(Effects.ReflexiveTrigger(Effects.SacrificeOwn(Filter.Artifact), optional = false) {
                effect = Effects.Tap(target(TargetFilter.CreatureOpponentControls))
            })
            (decision to victim.isTapped) shouldBe (null to false)
        }
        rule("114.3", "forever, from an emblem") {
            you.resolves(instant { effect = Effects.CreateGlobalTriggeredAbility(grantedTriggeredAbility { trigger = Triggers.anyPlayer.draws(); effect = gainLife() }, emblem = true) })
            you.does(Effects.DestroyAll(anything))
            opponent.does(Effects.DrawCards(1))
            you.life shouldBe 21
        }
        rule("121.2", "once for each card drawn, or discarded, from an emblem as from a permanent") {
            fun emblem(on: TriggerSpec) = you.resolves(instant { effect = Effects.CreateGlobalTriggeredAbility(grantedTriggeredAbility { trigger = on; effect = gainLife() }, emblem = true) })
            emblem(Triggers.anyPlayer.draws())
            emblem(Triggers.you.discards())
            you.does(Effects.DrawCards(2))
            resolve()
            you.life shouldBe 22
            you.does(Effects.Discard(2))
            resolve()
            you.life shouldBe 24
        }
    }

    section("Draws") {
        rule("614.11", "each of a player's draws this turn is yours instead") {
            you.does(opponent) { Effects.ReplaceDrawsThisTurn(Effects.DrawCards(1), player = it) }
            repeat(2) { opponent.does(Effects.DrawCards(1)) }
            (you.hand.size to opponent.hand.size) shouldBe (2 to 0)
        }
        rule("614.11", "two instead of one, except the first in your draw step") {
            opponent.controls(replacing(ReplaceDrawWith(Effects.DrawCards(2), appliesTo = EventPattern.DrawEvent(player = Player.You, firstInDrawStep = DrawStepFirstCard.EXCLUDED))))
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            opponent.hand.size shouldBe 1
            opponent.does(Effects.DrawCards(1))
            opponent.hand.size shouldBe 3
        }
        fact("a trigger on only that first one") {
            you.controls(enchantment { countsEach(Triggers.anOpponent.draws(DrawStepFirstCard.ONLY)) })
            opponent.does(Effects.DrawCards(1))
            you.counters(CounterType.ENERGY) shouldBe 0
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        rule("614.11", "four instead of one, but only the first time each turn, and not in your draw step") {
            you.controls(replacing(ReplaceDrawWith(Effects.DrawCards(4), appliesTo = EventPattern.DrawEvent(Player.You, firstInDrawStep = DrawStepFirstCard.EXCLUDED, firstOutsideNormalDraw = true))))
            fun drawn(event: () -> Any?): Int { val before = you.hand.size; event(); return you.hand.size - before }
            val one = { you.does(Effects.DrawCards(1)) }
            List(2) { drawn(one) } shouldBe listOf(4, 1)
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            List(2) { drawn(one) } shouldBe listOf(4, 1)
            drawn { advanceTo(Step.PRECOMBAT_MAIN, whose = you) } shouldBe 1
            drawn(one) shouldBe 4
        }
    }

    section("Loyalty") {
        rule("606.3", "activated at instant speed this turn") {
            val jace = opponent.controls(planeswalker(2) { loyaltyAbility(1) { effect = gainLife() } })
            illegal { opponent.activates(jace) }
            opponent.does(Effects.InstantSpeedLoyaltyAbilities(planeswalkerFilter = Filter.Planeswalker.youControl()))
            opponent.activates(jace)
            resolve()
            opponent.life shouldBe 21
        }
    }
})
