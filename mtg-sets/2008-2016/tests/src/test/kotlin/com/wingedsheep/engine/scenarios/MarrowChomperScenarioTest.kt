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
 * Marrow Chomper (ARB #93) — {3}{B}{G} 3/3. Devour 2. When this creature enters, you gain 2 life
 * for each creature it devoured.
 */
class MarrowChomperScenarioTest : ScenarioTestBase() {

    init {
        fun game() = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Marrow Chomper")
            .withLandsOnBattlefield(1, "Swamp", 3)
            .withLandsOnBattlefield(1, "Forest", 2)
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(1, "Llanowar Elves")
            .withCardInHand(2, "Terminate")
            .withLandsOnBattlefield(2, "Badlands", 2)
            .withCardInLibrary(1, "Swamp").withCardInLibrary(2, "Swamp")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        test("devouring two creatures gains 4 life and enters with four counters") {
            val game = game()
            val bears = game.findPermanent("Grizzly Bears")!!
            val elves = game.findPermanent("Llanowar Elves")!!
            game.castSpell(1, "Marrow Chomper").error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            game.selectCards(listOf(bears, elves)).error shouldBe null
            game.resolveStack()

            val chomper = game.findPermanent("Marrow Chomper")!!
            game.state.getEntity(chomper)!!.get<CountersComponent>()!!
                .getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 4
            game.getLifeTotal(1) shouldBe 24
        }

        test("devouring nothing gains no life") {
            val game = game()
            game.castSpell(1, "Marrow Chomper").error shouldBe null
            game.resolveStack()
            game.selectCards(emptyList()).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 20
        }

        test("the count survives the Chomper leaving before its trigger resolves") {
            val game = game()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Marrow Chomper").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bears)).error shouldBe null

            // The enters trigger is on the stack; the opponent Terminates the Chomper in response.
            val chomper = game.findPermanent("Marrow Chomper")!!
            game.passPriority()
            game.castSpell(2, "Terminate", chomper).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Marrow Chomper") shouldBe true
            game.getLifeTotal(1) shouldBe 22
        }
    }
}
