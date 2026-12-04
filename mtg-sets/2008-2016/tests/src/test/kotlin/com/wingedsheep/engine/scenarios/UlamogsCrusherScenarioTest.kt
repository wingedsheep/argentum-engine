package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Ulamog's Crusher (ROE #13) — {8} Creature — Eldrazi 8/8.
 *
 * "Annihilator 2. This creature attacks each combat if able."
 */
class UlamogsCrusherScenarioTest : ScenarioTestBase() {

    init {
        context("Ulamog's Crusher") {

            test("attacking makes the defending player sacrifice two permanents of their choice") {
                val game = scenario()
                    .withPlayers("Player1", "Opponent")
                    .withCardOnBattlefield(1, "Ulamog's Crusher", summoningSickness = false)
                    .withCardOnBattlefield(2, "Grizzly Bears", summoningSickness = false)
                    .withLandsOnBattlefield(2, "Forest", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                val forest = game.findPermanents("Forest").first()

                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Ulamog's Crusher" to 2)).error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
                withClue("the defending player chooses") { decision.playerId shouldBe game.player2Id }
                withClue("any permanent is a legal sacrifice") { decision.options.size shouldBe 3 }

                game.selectCards(listOf(bears, forest)).error shouldBe null
                game.resolveStack()

                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
                game.findPermanents("Forest").size shouldBe 1
            }

            test("must attack each combat if able") {
                val game = scenario()
                    .withPlayers("Player1", "Opponent")
                    .withCardOnBattlefield(1, "Ulamog's Crusher", summoningSickness = false)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(emptyMap()).error shouldNotBe null
            }
        }
    }
}
