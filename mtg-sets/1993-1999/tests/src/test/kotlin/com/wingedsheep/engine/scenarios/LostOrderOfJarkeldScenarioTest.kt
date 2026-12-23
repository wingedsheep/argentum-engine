package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class LostOrderOfJarkeldScenarioTest : ScenarioTestBase() {
    init {
        test("tracks the chosen opponent’s creatures including tokens") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lost Order of Jarkeld")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears", isToken = true)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .build()

            game.state = game.state.updateEntity(game.findPermanent("Lost Order of Jarkeld")!!) {
                it.with(
                    CastChoicesComponent(chosen = mapOf(
                        ChoiceSlot.OPPONENT to ChoiceValue.EntityChoice(game.player2Id)
                    ))
                )
            }
            val knight = game.findPermanent("Lost Order of Jarkeld")!!
            game.state.projectedState.getPower(knight) shouldBe 3
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Hill Giant")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getToughness(knight) shouldBe 2
        }
    }
}
