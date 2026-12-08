package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Esperzoa (CON) — "At the beginning of your upkeep, return an artifact you control to its
 * owner's hand." The artifact is chosen on resolution (no target); only your own artifacts are
 * candidates, and Esperzoa itself is one.
 */
class EsperzoaScenarioTest : ScenarioTestBase() {

    private fun game(withOtherArtifact: Boolean) = run {
        var builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Esperzoa", summoningSickness = false)
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(2, "Armillary Sphere")
            .withActivePlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        if (withOtherArtifact) builder = builder.withCardOnBattlefield(1, "Kaleidostone")
        repeat(5) { builder = builder.withCardInLibrary(1, "Grizzly Bears") }
        repeat(5) { builder = builder.withCardInLibrary(2, "Grizzly Bears") }
        builder.build()
    }

    init {
        test("on your upkeep you choose one of your own artifacts to return") {
            val game = game(withOtherArtifact = true)

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            val decision = game.getPendingDecision() as SelectCardsDecision
            val esperzoa = game.findPermanent("Esperzoa")!!
            val stone = game.findPermanent("Kaleidostone")!!
            decision.options.toSet() shouldBe setOf(esperzoa, stone)
            game.selectCards(listOf(stone)).error shouldBe null

            game.isInHand(1, "Kaleidostone") shouldBe true
            game.isOnBattlefield("Esperzoa") shouldBe true
            game.isOnBattlefield("Armillary Sphere") shouldBe true
        }

        test("with no other artifact, Esperzoa returns itself") {
            val game = game(withOtherArtifact = false)

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            game.isInHand(1, "Esperzoa") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
