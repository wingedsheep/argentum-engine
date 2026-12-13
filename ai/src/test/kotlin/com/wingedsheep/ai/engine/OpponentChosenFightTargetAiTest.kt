package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The AI answering for the other player's "target creature of an opponent's choice they control"
 * (Magus of the Arena): it sends the creature that wins the fight, not the one it would lose.
 */
class OpponentChosenFightTargetAiTest : ScenarioTestBase() {

    init {
        test("asked which creature fights Hill Giant, the AI sends Craw Wurm and keeps Grizzly Bears home") {
            val game = scenario()
                .withPlayers()
                .withTurnNumber(8)
                .withCardOnBattlefield(1, "Magus of the Arena", summoningSickness = false)
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.execute(
                ActivateAbility(
                    game.player1Id, game.findPermanent("Magus of the Arena")!!,
                    cardRegistry.getCard("Magus of the Arena")!!.activatedAbilities.single().id,
                    targets = listOf(ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!))
                )
            ).error shouldBe null

            val question = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            val answer = AIPlayer.create(cardRegistry, game.player2Id, AiProfile.LIVE)
                .respondToDecision(game.state, question).shouldBeInstanceOf<TargetsResponse>()
            answer.selectedTargets.values.flatten() shouldBe listOf(game.findPermanent("Craw Wurm")!!)
        }
    }
}
