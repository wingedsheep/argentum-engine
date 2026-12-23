package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AshenGhoulScenarioTest : ScenarioTestBase() {
    init {
        test("the third creature above the Ghoul enables a graveyard activation during upkeep") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Ashen Ghoul")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInGraveyard(1, "Llanowar Elves")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            val ghoul = game.findCardsInGraveyard(1, "Ashen Ghoul").single()
            val ability = cardRegistry.getCard("Ashen Ghoul")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, ghoul, ability.id)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Ashen Ghoul") shouldBe true
        }
    }
}
