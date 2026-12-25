package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class CoffinQueenScenarioTest : ScenarioTestBase() {
    init {
        test("the reanimated creature leaves when the Queen untaps") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Coffin Queen")
                .withCardOnBattlefield(1, "Aphetto Alchemist")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInGraveyard(2, "Hill Giant")
                .build()
            val giant = game.findCardsInGraveyard(2, "Hill Giant").single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Coffin Queen")!!,
                cardRegistry.getCard("Coffin Queen")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Card(giant, game.player2Id, Zone.GRAVEYARD))
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(giant) shouldBe game.player1Id
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Aphetto Alchemist")!!,
                cardRegistry.getCard("Aphetto Alchemist")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Coffin Queen")!!))
            )).error shouldBe null
            game.resolveStack()
            game.isInExile(2, "Hill Giant") shouldBe true
        }
    }
}
