package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.DistributeDecision
import com.wingedsheep.engine.core.DistributionResponse
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.handlers.effects.AnnouncedDivision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Angel of Salvation — "When this creature enters, prevent the next 5 damage that would be dealt
 * this turn to any number of targets, divided as you choose." Flashed in after blocks, the shields
 * are divided as the trigger goes on the stack and each spends itself on its own target's damage.
 */
class AngelOfSalvationScenarioTest : ScenarioTestBase() {

    private fun attackedBoard(): TestGame {
        val game = scenario().withPlayers()
            .withCardInHand(1, "Angel of Salvation")
            .withLandsOnBattlefield(1, "Plains", 8)
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(2, "Hill Giant")
            .withCardOnBattlefield(2, "Craw Wurm")
            .withActivePlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf("Hill Giant" to 1, "Craw Wurm" to 1)).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hill Giant"))).error shouldBe null
        game.passPriority() // the active player passes first (CR 509.2)
        game.castSpell(1, "Angel of Salvation").error shouldBe null
        game.resolveStack()
        return game
    }

    init {
        test("the shields are divided as the trigger goes on the stack and save each target") {
            val game = attackedBoard()
            val bears = game.findPermanent("Grizzly Bears")!!

            val targets = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.submitDecision(TargetsResponse(targets.id, mapOf(0 to listOf(bears, game.player1Id)))).error shouldBe null

            val divide = game.getPendingDecision().shouldBeInstanceOf<DistributeDecision>()
            divide.context.phase shouldBe DecisionPhase.CASTING
            divide.totalAmount shouldBe 5
            divide.minPerTarget shouldBe 1
            divide.preventsDamage shouldBe true
            game.submitDecision(DistributionResponse(divide.id, mapOf(bears to 2, game.player1Id to 3))).error shouldBe null

            withClue("both players see the split on the stack, as prevention rather than damage") {
                val view = stateTransformer.transform(game.state, game.player2Id).cards.getValue(game.state.stack.single())
                view.damageDistribution shouldBe mapOf(bears to 2, game.player1Id to 3)
                view.damageDistributionUnit shouldBe AnnouncedDivision.PREVENTION_UNIT
            }

            game.resolveStack()
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            // Hill Giant's 3 lose 2 to the Bears' shield; Craw Wurm's 6 lose 3 to ours.
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.getLifeTotal(1) shouldBe 17
        }

        test("no targets is a legal choice for any number of targets") {
            val game = attackedBoard()
            val targets = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.submitDecision(TargetsResponse(targets.id, mapOf(0 to emptyList()))).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.getLifeTotal(1) shouldBe 14
        }
    }
}
