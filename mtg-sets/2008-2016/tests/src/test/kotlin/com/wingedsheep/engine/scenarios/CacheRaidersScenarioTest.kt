package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Cache Raiders (EVE #18) — {3}{U}{U} Creature — Merfolk Rogue 4/4.
 *
 *   At the beginning of your upkeep, return a permanent you control to its owner's hand.
 *
 * Pins that the choice is among your own permanents only (Cache Raiders itself included) and that
 * the chosen one goes back to hand.
 */
class CacheRaidersScenarioTest : ScenarioTestBase() {

    init {
        test("at your upkeep you return a permanent you control to hand") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Cache Raiders")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val raiders = game.findPermanent("Cache Raiders")!!
            val bears = game.findPermanent("Grizzly Bears")!!

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            val decision = game.getPendingDecision()
            (decision is SelectCardsDecision) shouldBe true
            withClue("only permanents you control are offered, Cache Raiders included") {
                (decision as SelectCardsDecision).options shouldContainExactlyInAnyOrder listOf(raiders, bears)
            }
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isOnBattlefield("Cache Raiders") shouldBe true
            game.isOnBattlefield("Savannah Lions") shouldBe true
        }
    }
}
