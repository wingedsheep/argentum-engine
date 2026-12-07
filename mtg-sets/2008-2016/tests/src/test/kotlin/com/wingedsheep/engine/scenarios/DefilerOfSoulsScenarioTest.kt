package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Defiler of Souls (ARB #37) — {3}{B}{B}{R} Creature — Demon, 5/5.
 *
 *   Flying
 *   At the beginning of each player's upkeep, that player sacrifices a monocolored creature of
 *   their choice.
 *
 * Proves: the trigger fires on an opponent's upkeep too and only the active player sacrifices;
 * "monocolored" means exactly one colour, so multicolored (Gloryscale Viashino, the Defiler itself)
 * and colorless (Ornithopter) creatures are never eligible.
 */
class DefilerOfSoulsScenarioTest : ScenarioTestBase() {

    init {
        test("on an opponent's upkeep only that player sacrifices, and only a monocolored creature") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Defiler of Souls")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Gloryscale Viashino")
                .withCardOnBattlefield(2, "Ornithopter")
                .withActivePlayer(2)
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            withClue("Grizzly Bears is Player2's only monocolored creature, so nobody is asked") {
                game.hasPendingDecision() shouldBe false
            }
            game.isOnBattlefield("Grizzly Bears") shouldBe false
            withClue("multicolored and colorless creatures are not monocolored") {
                game.isOnBattlefield("Gloryscale Viashino") shouldBe true
                game.isOnBattlefield("Ornithopter") shouldBe true
            }
            withClue("the Defiler's controller sacrifices nothing on another player's upkeep") {
                game.isOnBattlefield("Hill Giant") shouldBe true
                game.isOnBattlefield("Defiler of Souls") shouldBe true
            }
        }

        test("on its controller's upkeep the controller chooses among their monocolored creatures") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Defiler of Souls")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Centaur Courser")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UNTAP)
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()

            val giant = game.findPermanent("Hill Giant")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe game.player1Id
            withClue("the multicolored Defiler itself is not offered") {
                decision.options shouldContainExactlyInAnyOrder listOf(giant, bears)
            }
            game.selectCards(listOf(giant)).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Hill Giant") shouldBe false
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Defiler of Souls") shouldBe true
            withClue("the opponent sacrifices nothing on the Defiler controller's upkeep") {
                game.isOnBattlefield("Centaur Courser") shouldBe true
            }
        }
    }
}
