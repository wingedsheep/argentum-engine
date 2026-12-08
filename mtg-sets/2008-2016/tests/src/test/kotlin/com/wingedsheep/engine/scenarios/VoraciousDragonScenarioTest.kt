package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Voracious Dragon (CON #56) — {3}{R}{R} 4/4 Flying, Devour 1. When this creature enters, it deals
 * damage to any target equal to twice the number of Goblins it devoured.
 */
class VoraciousDragonScenarioTest : ScenarioTestBase() {

    init {
        fun game() = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Voracious Dragon")
            .withLandsOnBattlefield(1, "Mountain", 5)
            .withCardOnBattlefield(1, "Raging Goblin")
            .withCardOnBattlefield(1, "Goblin Piker")
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardInHand(2, "Terminate")
            .withLandsOnBattlefield(2, "Badlands", 2)
            .withCardInLibrary(1, "Mountain").withCardInLibrary(2, "Swamp")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("only the devoured Goblins count: two Goblins and a Bear deal 4 damage") {
            val game = game()
            val raging = game.findPermanent("Raging Goblin")!!
            val piker = game.findPermanent("Goblin Piker")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Voracious Dragon").error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            game.selectCards(listOf(raging, piker, bears)).error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()

            val dragon = game.findPermanent("Voracious Dragon")!!
            // Devour counts every creature sacrificed: three +1/+1 counters.
            game.state.getEntity(dragon)!!.get<CountersComponent>()!!
                .getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 3
            game.getLifeTotal(2) shouldBe 16
        }

        test("devouring only non-Goblins deals no damage") {
            val game = game()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Voracious Dragon").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bears)).error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 20
        }

        test("the Goblin count survives the Dragon leaving before its trigger resolves") {
            val game = game()
            val raging = game.findPermanent("Raging Goblin")!!
            game.castSpell(1, "Voracious Dragon").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(raging)).error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null

            // The enters trigger is on the stack; the opponent Terminates the Dragon in response.
            val dragon = game.findPermanent("Voracious Dragon")!!
            game.passPriority()
            game.castSpell(2, "Terminate", dragon).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Voracious Dragon") shouldBe true
            game.getLifeTotal(2) shouldBe 18
        }
    }
}
