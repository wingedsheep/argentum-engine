package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BarbedSextantScenarioTest : ScenarioTestBase() {
    init {
        test("the sacrificed Sextant provides mana immediately and draws on the next upkeep") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Barbed Sextant")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Forest")
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Barbed Sextant")!!,
                cardRegistry.getCard("Barbed Sextant")!!.script.activatedAbilities.single().id,
                manaColorChoice = Color.BLUE
            )).error shouldBe null
            game.isInGraveyard(1, "Barbed Sextant") shouldBe true
            game.state.stack.size shouldBe 0
            game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.blue shouldBe 1
            game.handSize(1) shouldBe 0
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isInHand(1, "Forest") shouldBe true
        }
    }
}
