package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Mycoid Shepherd (Alara Reborn #73) — {1}{G}{G}{W} Creature — Fungus 5/4.
 *
 * "Whenever this creature or another creature you control with power 5 or greater dies, you may
 * gain 5 life."
 */
class MycoidShepherdScenarioTest : ScenarioTestBase() {

    private fun build(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Mycoid Shepherd")
        .withCardOnBattlefield(1, "Craw Wurm")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardInHand(1, "Doom Blade")
        .withCardInHand(1, "Disfigure")
        .withLandsOnBattlefield(1, "Swamp", 3)
        .withCardInLibrary(1, "Plains")
        .withCardInLibrary(2, "Plains")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.killAndAccept(name: String) {
        castSpell(1, "Doom Blade", findPermanent(name)!!).error shouldBe null
        resolveStack()
        getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
        answerYesNo(true).error shouldBe null
        resolveStack()
    }

    init {
        test("when it dies, you may gain 5 life") {
            val game = build()
            game.killAndAccept("Mycoid Shepherd")
            game.getLifeTotal(1) shouldBe 25
        }

        test("it triggers on its own death even when its power is below 5") {
            val game = build()
            game.castSpell(1, "Disfigure", game.findPermanent("Mycoid Shepherd")!!).error shouldBe null
            game.resolveStack()
            game.killAndAccept("Mycoid Shepherd")
            game.getLifeTotal(1) shouldBe 25
        }

        test("another creature you control with power 5 or greater dying also triggers") {
            val game = build()
            game.killAndAccept("Craw Wurm")
            game.getLifeTotal(1) shouldBe 25
        }

        test("a smaller creature dying doesn't trigger") {
            val game = build()
            game.castSpell(1, "Doom Blade", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            withClue("no may-gain decision for a 2-power creature") {
                game.hasPendingDecision() shouldBe false
                game.getLifeTotal(1) shouldBe 20
            }
        }
    }
}
