package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class TouchOfVitaeScenarioTest : ScenarioTestBase() {
    init {
        test("the granted untap activates only once") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardInHand(1, "Touch of Vitae")
                .withLandsOnBattlefield(1, "Forest", 3)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Touch of Vitae", bear).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(bear, Keyword.HASTE) shouldBe true
            val action = game.getLegalActions(1).map { it.action }.filterIsInstance<ActivateAbility>()
                .single { it.sourceId == bear }
            game.execute(action).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bear)!!.has<TappedComponent>() shouldBe false
            (game.execute(action).error != null) shouldBe true
        }

        test("two copies grant two untaps") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardsInHand(1, "Touch of Vitae", 2)
                .withLandsOnBattlefield(1, "Forest", 6)
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            repeat(2) {
                game.castSpell(1, "Touch of Vitae", bear).error shouldBe null
                game.resolveStack()
            }
            repeat(2) {
                game.state = game.state.updateEntity(bear) { it.with(TappedComponent) }
                val action = game.getLegalActions(1).map { it.action }.filterIsInstance<ActivateAbility>()
                    .first { it.sourceId == bear }
                game.execute(action).error shouldBe null
                game.resolveStack()
                game.state.getEntity(bear)!!.has<TappedComponent>() shouldBe false
            }
            game.getLegalActions(1).map { it.action }.filterIsInstance<ActivateAbility>()
                .none { it.sourceId == bear } shouldBe true
        }
    }
}
