package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe

/** Screeching Sliver — All Slivers have "{T}: Target player mills a card." */
class ScreechingSliverScenarioTest : ScenarioTestBase() {
    init {
        test("another Sliver uses the granted ability to mill the target player") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Screeching Sliver")
                .withCardOnBattlefield(1, "Metallic Sliver")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .withCardInLibrary(2, "Island")
                .build()

            val granted = cardRegistry.getCard("Screeching Sliver")!!.staticAbilities
                .filterIsInstance<GrantActivatedAbility>().single().ability.id
            val metallic = game.findPermanent("Metallic Sliver")!!

            game.execute(
                ActivateAbility(game.player1Id, metallic, granted, targets = listOf(ChosenTarget.Player(game.player2Id)))
            ).error shouldBe null
            game.resolveStack()

            game.graveyardSize(2) shouldBe 1
            game.librarySize(2) shouldBe 1
            game.librarySize(1) shouldBe 1
        }
    }
}
