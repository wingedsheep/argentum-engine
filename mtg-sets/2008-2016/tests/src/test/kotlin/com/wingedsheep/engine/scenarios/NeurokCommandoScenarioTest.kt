package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Neurok Commando (MBS #28) — {1}{U}{U} Creature — Human Rogue, 2/1.
 *
 * "Shroud
 *  Whenever this creature deals combat damage to a player, you may draw a card."
 */
class NeurokCommandoScenarioTest : ScenarioTestBase() {

    init {
        context("Neurok Commando") {
            test("connecting with a player lets you draw a card") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Neurok Commando")
                    .withCardInLibrary(1, "Island")
                    .withCardInLibrary(2, "Island")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Neurok Commando" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareNoBlockers().error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 18
                withClue("the draw is optional") { game.hasPendingDecision() shouldBe true }
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()

                game.handSize(1) shouldBe 1
                game.librarySize(1) shouldBe 0
            }

            test("shroud: it can't be targeted, even by its controller") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Neurok Commando")
                    .withCardInHand(1, "Shock")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val commando = game.findPermanent("Neurok Commando")!!
                game.castSpell(1, "Shock", commando).error shouldNotBe null
                game.isOnBattlefield("Neurok Commando") shouldBe true
            }
        }
    }
}
