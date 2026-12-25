package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.wth.cards.MindStone
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WreckHunterScenarioTest : ScenarioTestBase() {
    init {
        test("earlier graveyard cards do not count toward the Powerstones") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Wreck Hunter")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardOnBattlefield(1, "Mind Stone")
                .withCardInGraveyard(1, "Ornithopter")
                .withCardInLibrary(1, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val stone = game.findPermanent("Mind Stone")!!
            game.execute(ActivateAbility(game.player1Id, stone, MindStone.activatedAbilities.last().id)).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Wreck Hunter").error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(game.player1Id)).error shouldBe null
            game.resolveStack()
            val token = game.findPermanents("Powerstone").single()
            game.state.getEntity(token)!!.has<TappedComponent>() shouldBe true
        }
    }
}
