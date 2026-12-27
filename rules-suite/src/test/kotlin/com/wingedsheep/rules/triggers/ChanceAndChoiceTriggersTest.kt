package com.wingedsheep.rules.triggers

import com.wingedsheep.engine.core.*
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
import com.wingedsheep.sdk.scripting.predicates.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** Triggers that watch coins, random choices, votes, teamwork and damage happening an additional time. */
class ChanceAndChoiceTriggersTest : RulesTest({
    section("Chance") {
        rule("705.1", "each win in a sequence by any player triggers separately", players = 4, format = Format.TwoHeadedGiant()) {
            you.controls(enchantment { countsEach(Triggers.anyPlayer.flipsCoin(won = true)) })
            for (flipper in seats) {
                flipper.controls(static(WinCoinFlips()))
                flipper.does(Effects.FlipCoinsUntilLoss(mayStop = false, maxFlips = Amount.Fixed(2)))
                resolve()
            }
            you.counters(CounterType.ENERGY) shouldBe 8
        }
        fires("whenever you flip a coin", Triggers.you.flipsCoin()) { you.does(Effects.FlipCoin()) }
        fires("once for a coin, won or lost", Triggers.or(Triggers.you.flipsCoin(won = true), Triggers.you.flipsCoin(won = false))) {
            you.does(Effects.FlipCoin())
        }
        fires("whenever you flip a coin, though it only came up heads or tails", Triggers.you.flipsCoin()) { you.does(Effects.FlipCoinHeadsOrTails()) }
        rule("705.2", "nobody wins or loses a coin that only came up heads or tails") {
            for (won in listOf(true, false)) you.controls(enchantment { countsEach(Triggers.you.flipsCoin(won = won)) })
            you.does(Effects.FlipCoinHeadsOrTails(headsEffect = gainLife(), tailsEffect = gainLife()))
            resolve()
            (you.life to you.counters(CounterType.ENERGY)) shouldBe (21 to 0)
        }
        fires("whenever you choose at random", Triggers.you.makesRandomChoice()) {
            repeat(2) { you.holds(land()) }
            you.does(Effects.Pipeline { discard(chooseRandom(1, gather(Zone.HAND))) })
        }
        fires("whenever you discard at random to cast a spell", Triggers.you.makesRandomChoice(), times = 2) {
            repeat(3) { you.holds(land()) }
            fun paying(cost: AdditionalCost) = instant(text = { additionalCost(cost) }) { effect = gainLife() }
            you.resolves(paying(Costs.additional.DiscardCards(random = true)))
            you.resolves(paying(Costs.additional.DiscardVariableCards(random = true)), x = 2)
            you.resolves(paying(Costs.additional.DiscardVariableCards(random = true)), x = 0)
        }
        fact("whenever a die shows its highest number, whatever is added to it") {
            you.controls(enchantment { countsEach(Triggers.you.rollsDie(highestNatural = true)) })
            you.does(Effects.RollDice(Amount.Fixed(20), sides = 2, modifier = Amount.Fixed(1)))
            resolve()
            you.counters(CounterType.ENERGY) shouldBe driver.events.filterIsInstance<DieRolledEvent>().count { it.natural == 2 }
        }
    }

    section("Votes") {
        fires("whenever players finish voting", Triggers.votingFinished(), theirs = 1) {
            you.does(Effects.Pipeline { vote("Yes", "No") })
            repeat(2) { chooseOption("Yes") }
        }
    }

    section("An additional time") {
        rule("603.2d", "for combat damage your creatures deal to a player") {
            val bear = you.controls(creature(2, 2) { countsEach(Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)) })
            you.controls(static(AdditionalDamageTriggers(Filter.Creature.youControl(), Recipient.AnyPlayer, DamageType.Combat)))
            advanceTo(Step.DECLARE_ATTACKERS)
            attack(bear)
            combatDamage()
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        rule("603.2d", "but not for noncombat damage, nor while it has lost its abilities") {
            val bear = you.controls(creature(2, 2) { countsEach(Triggers.self.dealsDamage(Recipient.AnyPlayer)) })
            val doubler = you.controls(static(AdditionalDamageTriggers(Filter.Creature.youControl(), Recipient.AnyPlayer, DamageType.Combat)))
            you.does(bear) { Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent), damageSource = it) }
            you.counters(CounterType.ENERGY) shouldBe 1
            you.does(doubler) { Effects.RemoveAllAbilities(it) }
            attack(bear)
            combatDamage()
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        rule("603.2d", "nor for damage from other creatures") {
            val theirs = opponent.controls(creature(2, 2))
            you.controls(enchantment { countsEach(Triggers.a(Filter.Creature).dealsCombatDamage(Recipient.AnyPlayer)) })
            you.controls(static(AdditionalDamageTriggers(Filter.Creature.youControl(), Recipient.AnyPlayer, DamageType.Combat)))
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            attack(theirs)
            combatDamage()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        rule("603.2d", "for damage dealt to your creatures, but not to theirs") {
            val yours = you.controls(creature(2, 5) { countsEach(Triggers.self.isDealtDamage()) })
            val theirs = opponent.controls(creature(2, 5) { countsEach(Triggers.self.isDealtDamage()) })
            you.controls(static(AdditionalDamageTriggers(recipient = Recipient.CreatureYouControl)))
            you.does(yours, theirs) { mine, other -> Effects.Fight(mine, other) }
            (you.counters(CounterType.ENERGY) to opponent.counters(CounterType.ENERGY)) shouldBe (2 to 1)
        }
    }
})
