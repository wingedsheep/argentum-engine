package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SamiteAlchemistScenarioTest : ScenarioTestBase() {
    init {
        test("only the protected creature stays tapped through our next untap step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Samite Alchemist")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .withCardInLibrary(2, "Swamp")
                .build()
            val alchemist = game.findPermanent("Samite Alchemist")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val ability = cardRegistry.getCard("Samite Alchemist")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, alchemist, ability.id, listOf(ChosenTarget.Permanent(bears))
            )).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player1Id
            game.state.getEntity(alchemist)!!.has<TappedComponent>() shouldBe false
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
        }
    }
}
