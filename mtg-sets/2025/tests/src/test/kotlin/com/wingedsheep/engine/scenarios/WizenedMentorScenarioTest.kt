package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WizenedMentorScenarioTest : ScenarioTestBase() {

    init {
        test("two opposing activations in one turn make just one Zombie") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Wizened Mentor")
                .withCardOnBattlefield(2, "Granite Gargoyle")
                .withLandsOnBattlefield(2, "Mountain", 2)
                .withActivePlayer(2)
                .withPriorityPlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val gargoyle = game.findPermanent("Granite Gargoyle")!!
            val ability = cardRegistry.getCard("Granite Gargoyle")!!.script.activatedAbilities.single()
            repeat(2) {
                game.execute(ActivateAbility(game.player2Id, gargoyle, ability.id)).error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            }
            game.findPermanents("Zombie Token").size shouldBe 1
        }
    }
}
