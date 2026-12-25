package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.IgnoreStaticEffect
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class EnragingLicidScenarioTest : ScenarioTestBase() {
    init {
        test("only the controller can end the Aura effect and it ends without using the stack") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Enraging Licid")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            val licid = game.findPermanent("Enraging Licid")!!
            val bear = game.findPermanent("Grizzly Bears")!!
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Enraging Licid")!!,
                cardRegistry.getCard("Enraging Licid")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(bear, Keyword.HASTE) shouldBe true
            game.state.projectedState.isCreature(licid) shouldBe false
            game.execute(IgnoreStaticEffect(game.player1Id, licid)).error shouldBe null
            game.state.stack.isEmpty() shouldBe true
            game.state.projectedState.isCreature(licid) shouldBe true
            game.state.projectedState.hasKeyword(bear, Keyword.HASTE) shouldBe false
            game.state.getEntity(licid)!!.has<TappedComponent>() shouldBe true
        }
    }
}
