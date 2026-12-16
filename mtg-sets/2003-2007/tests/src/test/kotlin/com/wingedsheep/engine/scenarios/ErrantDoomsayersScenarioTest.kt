package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/** Errant Doomsayers — {T}: Tap target creature with toughness 2 or less. */
class ErrantDoomsayersScenarioTest : ScenarioTestBase() {
    init {
        test("taps a toughness-2 creature and can't target a toughness-3 one") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Errant Doomsayers")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .build()

            val doomsayers = game.findPermanent("Errant Doomsayers")!!
            val ability = cardRegistry.getCard("Errant Doomsayers")!!.activatedAbilities.single().id
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!

            game.execute(
                ActivateAbility(game.player1Id, doomsayers, ability, targets = listOf(ChosenTarget.Permanent(giant)))
            ).error.shouldNotBeNull()

            game.execute(
                ActivateAbility(game.player1Id, doomsayers, ability, targets = listOf(ChosenTarget.Permanent(bears)))
            ).error shouldBe null
            game.resolveStack()

            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
            game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe false
        }
    }
}
