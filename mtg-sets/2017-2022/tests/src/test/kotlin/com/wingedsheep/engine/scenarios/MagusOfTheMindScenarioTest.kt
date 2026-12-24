package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class MagusOfTheMindScenarioTest : ScenarioTestBase() {
    init {
        test("a spell cast earlier this turn adds a second free play") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Magus of the Mind")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 3)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInLibrary(1, "Llanowar Elves")
                .withCardInLibrary(1, "Serra Angel")
                .withCardInLibrary(1, "Hill Giant")
                .build()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Magus of the Mind")!!,
                cardRegistry.getCard("Magus of the Mind")!!.activatedAbilities[0].id
            )).error shouldBe null
            game.resolveStack()

            val exiled = game.state.getExile(game.player1Id)
            exiled.size shouldBe 2
            exiled.all { game.state.getEntity(it)!!.has<PlayWithoutPayingCostComponent>() } shouldBe true
        }
    }
}
