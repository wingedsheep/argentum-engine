package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class CallToTheVoidScenarioTest : ScenarioTestBase() {
    init {
        test("both players choose by controller before any chosen creature is destroyed") {
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardInHand(1, "Call to the Void")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Centaur Courser")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            val elves = game.findPermanent("Llanowar Elves")!!
            val giant = game.findPermanent("Hill Giant")!!
            val courser = game.findPermanent("Centaur Courser")!!

            game.castSpell(1, "Call to the Void").error shouldBe null
            game.resolveStack()

            val mine = setOf(bear, elves)
            val theirs = setOf(giant, courser)
            val answers = listOf(mine to bear, theirs to giant, theirs to courser, mine to bear)
            for ((options, picked) in answers) {
                val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
                decision.options.toSet() shouldBe options
                game.findPermanent("Grizzly Bears") shouldBe bear
                game.findPermanent("Hill Giant") shouldBe giant
                game.selectCards(listOf(picked)).error shouldBe null
            }
            game.resolveStack()
            game.findPermanent("Grizzly Bears") shouldBe null
            game.findPermanent("Hill Giant") shouldBe null
            game.findPermanent("Centaur Courser") shouldBe null
            game.findPermanent("Llanowar Elves") shouldBe elves
        }
    }
}
