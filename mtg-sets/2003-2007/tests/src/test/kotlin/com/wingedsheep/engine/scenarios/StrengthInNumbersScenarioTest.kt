package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.StrengthInNumbers
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Strength in Numbers (TSP #224): "Until end of turn, target creature gains trample and gets +X/+X,
 * where X is the number of attacking creatures."
 */
class StrengthInNumbersScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + StrengthInNumbers)
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.attackWithBears(count: Int): List<EntityId> {
        val attackers = List(count) {
            putCreatureOnBattlefield(player1, "Grizzly Bears").also { removeSummoningSickness(it) }
        }
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, attackers, player2).error shouldBe null
        return attackers
    }

    fun GameTestDriver.castStrength(caster: EntityId, target: EntityId) {
        val spell = putCardInHand(caster, "Strength in Numbers")
        giveMana(caster, Color.GREEN, 2)
        castSpell(caster, spell, listOf(target)).error shouldBe null
    }

    fun GameTestDriver.shouldBeBear(creature: EntityId, size: Int, trample: Boolean) {
        state.projectedState.getPower(creature) shouldBe size
        state.projectedState.getToughness(creature) shouldBe size
        state.projectedState.hasKeyword(creature, Keyword.TRAMPLE) shouldBe trample
    }

    test("X is locked in at resolution: it survives combat ending and wears off at end of turn") {
        val d = driver()
        val idle = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val attackers = d.attackWithBears(3)
        d.castStrength(d.player1, attackers[0])
        d.bothPass()
        withClue("three attackers; the creature that stayed home is neither counted nor pumped") {
            d.shouldBeBear(attackers[0], 5, trample = true)
            d.shouldBeBear(attackers[1], 2, trample = false)
            d.shouldBeBear(idle, 2, trample = false)
        }

        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        withClue("nothing is attacking any more") {
            d.shouldBeBear(attackers[0], 5, trample = true)
        }

        d.passPriorityUntil(Step.UPKEEP)
        d.shouldBeBear(attackers[0], 2, trample = false)
    }

    test("the defending player's creature counts the opponent's attackers") {
        val d = driver()
        val defender = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.attackWithBears(2)
        d.passPriority(d.player1)
        d.castStrength(d.player2, defender)
        d.bothPass()
        d.shouldBeBear(defender, 4, trample = true)
    }

    test("an attacker killed in response isn't counted") {
        val d = driver()
        val attackers = d.attackWithBears(3)
        d.castStrength(d.player1, attackers[0])
        d.passPriority(d.player1)
        val bolt = d.putCardInHand(d.player2, "Lightning Bolt")
        d.giveMana(d.player2, Color.RED, 1)
        d.castSpell(d.player2, bolt, listOf(attackers[2])).error shouldBe null
        d.bothPass()
        withClue("only the Bolt has resolved") {
            d.stackSize shouldBe 1
            d.shouldBeBear(attackers[0], 2, trample = false)
        }
        d.bothPass()
        d.shouldBeBear(attackers[0], 4, trample = true)
    }

    test("outside combat X is 0, but the creature still gains trample") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.castStrength(d.player1, bears)
        d.bothPass()
        d.shouldBeBear(bears, 2, trample = true)
    }
})
