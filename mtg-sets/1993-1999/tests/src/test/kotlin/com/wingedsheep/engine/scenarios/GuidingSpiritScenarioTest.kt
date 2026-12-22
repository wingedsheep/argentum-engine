package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class GuidingSpiritScenarioTest : ScenarioTestBase() {
    init {
        for (respond in listOf(false, true)) {
            test("only the top card of the targeted graveyard at resolution counts (respond = $respond)") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Guiding Spirit", summoningSickness = false)
                    .withCardInGraveyard(2, "Hill Giant")
                    .withCardInGraveyard(2, "Grizzly Bears")
                    .withCardInLibrary(2, "Island")
                    .withCardOnBattlefield(2, "Forest")
                    .build()
                val bears = game.findCardsInGraveyard(2, "Grizzly Bears").single()
                val library = game.state.getLibrary(game.player2Id)
                game.execute(ActivateAbility(
                    game.player1Id, game.findPermanent("Guiding Spirit")!!,
                    cardRegistry.getCard("Guiding Spirit")!!.activatedAbilities.single().id,
                    listOf(ChosenTarget.Player(game.player2Id))
                )).error shouldBe null
                if (respond) {
                    game.state = game.zones.moveToZone(game.state, game.findPermanent("Forest")!!, Zone.GRAVEYARD).state
                }
                game.resolveStack()
                game.state.getLibrary(game.player2Id) shouldBe if (respond) library else listOf(bears) + library
                game.isInGraveyard(2, "Hill Giant") shouldBe true
                game.isInGraveyard(2, "Grizzly Bears") shouldBe respond
            }
        }
    }
}
