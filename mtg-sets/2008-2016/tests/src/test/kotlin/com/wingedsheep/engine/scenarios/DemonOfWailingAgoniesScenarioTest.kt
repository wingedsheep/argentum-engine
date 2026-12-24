package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DemonOfWailingAgoniesScenarioTest : ScenarioTestBase() {
    init {
        test("the lieutenant trigger survives the loss of its commander after combat damage") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Demon of Wailing Agonies")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            val commander = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(commander) { it.with(CommanderComponent(ownerId = game.player1Id)) }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Demon of Wailing Agonies" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.state = game.state.updateEntity(commander) { it.without<CommanderComponent>() }
            game.resolveStack()
            if (game.getPendingDecision() is SelectCardsDecision) {
                game.selectCards(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
                game.resolveStack()
            }
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.getLifeTotal(2) shouldBe 14
        }
    }
}
