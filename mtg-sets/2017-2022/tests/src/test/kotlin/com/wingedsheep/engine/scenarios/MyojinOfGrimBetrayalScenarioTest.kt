package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.nec.cards.MyojinOfGrimBetrayal
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class MyojinOfGrimBetrayalScenarioTest : ScenarioTestBase() {

    init {
        test("returns a creature that died this turn under your control and skips older graves") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Myojin of Grim Betrayal")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Shock")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInGraveyard(2, "Centaur Courser")
                .build()
            val spirit = game.findPermanent("Myojin of Grim Betrayal")!!
            game.state = game.state.updateEntity(spirit) {
                it.with(CountersComponent().withAdded(CounterType.INDESTRUCTIBLE, 1))
            }
            game.castSpell(1, "Shock", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.execute(ActivateAbility(
                game.player1Id, spirit, MyojinOfGrimBetrayal.activatedAbilities.single().id
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getController(game.findPermanent("Grizzly Bears")!!) shouldBe game.player1Id
            game.isInGraveyard(2, "Centaur Courser") shouldBe true
            game.isInGraveyard(1, "Shock") shouldBe true
        }
    }
}
