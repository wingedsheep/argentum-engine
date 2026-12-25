package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class GerrardsHourglassPendantScenarioTest : ScenarioTestBase() {

    init {
        test("recovers only cards put in the graveyard from play this turn and returns them tapped") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Gerrard's Hourglass Pendant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Grizzly Bears")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            val source = game.findPermanent("Gerrard's Hourglass Pendant")!!
            val ability = cardRegistry.getCard("Gerrard's Hourglass Pendant")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.resolveStack()

            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.getEntity(bear)!!.has<TappedComponent>() shouldBe true
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isInExile(1, "Gerrard's Hourglass Pendant") shouldBe true
        }
    }
}
