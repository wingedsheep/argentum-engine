package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FlyingDroneScenarioTest : ScenarioTestBase() {

    init {
        test("the discount survives the other flier leaving the battlefield") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Flying Drone")
                .withCardInHand(1, "Ornithopter")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Ornithopter").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Unsummon", game.findPermanent("Ornithopter")!!).error shouldBe null
            game.resolveStack()

            val drone = game.findPermanent("Flying Drone")!!
            val ability = cardRegistry.getCard("Flying Drone")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, drone, ability.id)).error shouldBe null
            game.resolveStack()
            val forest = game.findCardsInHand(1, "Forest").single()
            game.selectCards(listOf(forest)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Forest") shouldBe true
            game.state.getEntity(drone)!!.has<TappedComponent>() shouldBe true
        }
    }
}
