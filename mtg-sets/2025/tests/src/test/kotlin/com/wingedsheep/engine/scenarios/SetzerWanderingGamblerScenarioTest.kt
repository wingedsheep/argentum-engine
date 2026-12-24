package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SetzerWanderingGamblerScenarioTest : ScenarioTestBase() {
    init {
        test("The Blackjack enters as a Vehicle and a won flip from another source creates two tapped Treasures") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Setzer, Wandering Gambler")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardOnBattlefield(1, "Edgar, King of Figaro")
                .withCardOnBattlefield(1, "The Gold Saucer")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Setzer, Wandering Gambler").error shouldBe null
            game.resolveStack()

            val ship = game.findPermanent("The Blackjack")!!
            game.state.projectedState.isCreature(ship) shouldBe false
            game.state.projectedState.hasKeyword(ship, Keyword.FLYING) shouldBe true
            val saucer = game.findPermanent("The Gold Saucer")!!
            val flip = cardRegistry.requireCard("The Gold Saucer").activatedAbilities[1]
            game.execute(ActivateAbility(game.player1Id, saucer, flip.id)).error shouldBe null
            game.resolveStack()
            val treasures = game.findPermanents("Treasure")
            treasures.size shouldBe 3
            treasures.count { game.state.getEntity(it)!!.has<TappedComponent>() } shouldBe 2
        }
    }
}
