package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class FeldonOfTheThirdPathScenarioTest : ScenarioTestBase() {
    init {
        test("the temporary artifact copy has haste and leaves the original card untouched") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Feldon of the Third Path")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInGraveyard(1, "Hill Giant")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Feldon of the Third Path")!!,
                cardRegistry.getCard("Feldon of the Third Path")!!.activatedAbilities[0].id,
                targets = listOf(ChosenTarget.Card(game.findCardsInGraveyard(1, "Hill Giant").single(), game.player1Id, Zone.GRAVEYARD))
            )).error shouldBe null
            game.resolveStack()

            val token = game.findPermanent("Hill Giant")!!
            game.state.projectedState.hasType(token, "ARTIFACT") shouldBe true
            game.state.projectedState.hasKeyword(token, Keyword.HASTE) shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isOnBattlefield("Hill Giant") shouldBe false
            game.findCardsInGraveyard(1, "Hill Giant").size shouldBe 1
        }
    }
}
