package com.wingedsheep.rules.game

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** The parts of a turn, and what happens in them without anybody doing anything. */
class TurnTest : RulesTest({

    section("Beginning") {
        rule("502.3", "your permanents untap, and nobody else's") {
            val mine = you.controls(artifact(), tapped = true)
            val theirs = opponent.controls(artifact(), tapped = true)
            advanceToNextTurn()
            (mine.isTapped to theirs.isTapped) shouldBe (true to false)
            advanceToNextTurn()
            mine.isTapped shouldBe false
        }
        rule("502.4", "nobody gets priority while permanents untap, so upkeep triggers wait") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP); effect = gainLife() } })
            advanceTo(Step.UPKEEP)
            stackSize shouldBe 1
        }
        rule("504.1", "the active player draws a card") {
            advanceTo(Step.UPKEEP, opponent)
            val (mine, theirs) = you.hand.size to opponent.hand.size
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            (you.hand.size to opponent.hand.size) shouldBe (mine to theirs + 1)
        }
    }

    section("Drawing") {
        rule("103.8a", "only the player who goes first skips the draw, and only in the first turn") {
            val hand = you.hand.size
            advanceTo(Step.UPKEEP, you)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.hand.size shouldBe hand + 1
        }
    }

    section("Main phases") {
        rule("305.2", "one land each turn, on your own turn, with nothing on the stack") {
            val (first, second) = List(2) { you.holds(land()) }
            illegal { opponent.plays(opponent.holds(land())) }
            you.casts(instant { effect = gainLife() })
            illegal { you.plays(first) }
            resolve()
            you.plays(first)
            illegal { you.plays(second) }
        }
        rule("307.1", "sorceries and permanents only when you could play a land, instants whenever you have priority") {
            val shock = instant { effect = gainLife() }
            illegal { opponent.casts(sorcery { effect = gainLife() }) }
            illegal { opponent.casts(creature(1, 1)) }
            opponent.casts(shock)
            illegal { you.casts(creature(1, 1)) }
            you.casts(shock)
        }
    }

    section("Ending") {
        rule("514.1", "the active player discards down to seven") {
            repeat(9 - you.hand.size) { you.holds(land()) }
            advanceTo(Step.UPKEEP, opponent)
            you.hand.size shouldBe 7
        }
        rule("514.2", "damage wears off and \"until end of turn\" ends together") {
            val bear = you.controls(creature(2, 2))
            you.does(bear) { Effects.ModifyStats(2, 2, it) }
            you.resolves(damageSpell(3), bear)
            advanceToNextTurn()
            bear.onBattlefield shouldBe true
            (bear.stats to bear.damage) shouldBe ((2 to 2) to 0)
        }
        rule("513.2", "a permanent that arrives in the end step waits for the next one") {
            val clock = instant { effect = Effects.CreateToken(1, 1, creatureTypes = setOf("Elf")) }
            you.controls(enchantment { triggeredAbility { trigger = Triggers.anyPlayer.beginningOf(Step.END); effect = gainLife() } })
            advanceTo(Step.END)
            resolve()
            you.resolves(clock)
            you.life shouldBe 21
            advanceTo(Step.END, opponent)
            resolve()
            you.life shouldBe 22
        }
    }

    section("Cleaning up again") {
        rule("514.3a", "once players got priority there, another cleanup step follows") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.discards(); effect = Effects.DrawCards(1); oncePerTurn = true } })
            repeat(8 - you.hand.size) { you.holds(land()) }
            repeat(2) {
                advanceToDecision()
                step shouldBe Step.CLEANUP
                choose(you.hand.first())
            }
            advanceTo(Step.UPKEEP, opponent)
            you.hand.size shouldBe 7
        }
    }

    section("Still the same turn") {
        rule("514.3a", "what happened this turn still counts for a spell cast while cleaning up") {
            val memory = instant("{5}", text = { madness("{0}") }) {
                effect = Effects.If(Conditions.CreatureDiedThisTurn, gainLife(3))
            }
            val card = you.holds(memory)
            repeat(8 - you.hand.size) { you.holds(land()) }
            you.does(you.controls(creature(1, 1))) { Effects.Destroy(it) }
            advanceToDecision()
            choose(card)
            resolve()
            yes()
            resolve()
            you.life shouldBe 23
        }
    }

    section("Extra turns") {
        rule("500.7", "the most recently created is taken first", players = 3) {
            you.does(Effects.TakeExtraTurn(target = EffectTarget.PlayerRef(Player.You)))
            you.does(opponent) { Effects.TakeExtraTurn(target = it) }
            val turns = List(4) { advanceToNextTurn(); activePlayer }
            turns shouldBe listOf(opponent, you, opponent, thirdPlayer)
            driver.events.filterIsInstance<TurnChangedEvent>().takeLast(4).map { it.extraTurn } shouldBe listOf(true, true, false, false)
        }
    }
})
