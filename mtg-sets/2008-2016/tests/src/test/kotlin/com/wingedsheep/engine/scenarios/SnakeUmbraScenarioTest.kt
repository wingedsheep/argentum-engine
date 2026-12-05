package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Snake Umbra (ROE #207) — the Aura grants "Whenever this creature deals damage to an opponent,
 * you may draw a card" to the enchanted creature. Pins the +1/+1, the optional draw on connecting,
 * declining, and that "you" is the enchanted creature's controller when the Aura sits on someone
 * else's creature.
 */
class SnakeUmbraScenarioTest : ScenarioTestBase() {

    private fun TestGame.connect(attackerOwner: Int) {
        val defender = if (attackerOwner == 1) 2 else 1
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Grizzly Bears" to defender)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        declareNoBlockers()
        passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
        var guard = 0
        while (state.pendingDecision !is YesNoDecision && guard++ < 20) resolveStack()
    }

    init {
        test("dealing damage to an opponent lets you draw a card") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardAttachedTo(1, "Snake Umbra", "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            withClue("enchanted creature gets +1/+1") {
                game.state.projectedState.getPower(bears) shouldBe 3
                game.state.projectedState.getToughness(bears) shouldBe 3
            }

            game.connect(attackerOwner = 1)
            game.getLifeTotal(2) shouldBe 17
            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<YesNoDecision>()
            decision.playerId shouldBe game.player1Id
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            withClue("the attacking player drew the Island") {
                game.isInHand(1, "Island") shouldBe true
                game.handSize(2) shouldBe 0
            }
        }

        test("declining draws nothing") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardAttachedTo(1, "Snake Umbra", "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.connect(attackerOwner = 1)
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Island") shouldBe false
            game.librarySize(1) shouldBe 1
        }

        test("on an opponent's creature the draw goes to that creature's controller") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(2, "Grizzly Bears", summoningSickness = false)
                .withCardAttachedTo(1, "Snake Umbra", "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.connect(attackerOwner = 2)
            game.getLifeTotal(1) shouldBe 17
            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<YesNoDecision>()
            withClue("the granted trigger is controlled by the enchanted creature's controller") {
                decision.playerId shouldBe game.player2Id
            }
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.isInHand(2, "Swamp") shouldBe true
            game.isInHand(1, "Island") shouldBe false
        }
    }
}
