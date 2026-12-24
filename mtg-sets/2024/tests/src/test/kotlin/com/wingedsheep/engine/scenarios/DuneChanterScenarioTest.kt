package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DuneChanterScenarioTest : ScenarioTestBase() {
    init {
        test("Desert applies only to your lands in play and your land cards in other zones") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Dune Chanter")
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(2, "Mountain")
                .withCardInGraveyard(1, "Island")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Swamp")
                .withCardInHand(1, "Plains")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val projected = game.state.projectedState
            val island = game.findCardsInGraveyard(1, "Island").single()
            val creature = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            val swamp = game.findCardsInGraveyard(2, "Swamp").single()
            val plains = game.findCardsInHand(1, "Plains").single()
            projected.hasSubtype(game.findPermanent("Forest")!!, "Desert") shouldBe true
            projected.hasSubtype(game.findPermanent("Mountain")!!, "Desert") shouldBe false
            ("Desert" in projected.subtypesOf(game.state, island)) shouldBe true
            ("Desert" in projected.subtypesOf(game.state, plains)) shouldBe true
            ("Desert" in projected.subtypesOf(game.state, creature)) shouldBe false
            ("Desert" in projected.subtypesOf(game.state, swamp)) shouldBe false

            val source = game.findPermanent("Dune Chanter")!!
            val ability = cardRegistry.requireCard("Dune Chanter").activatedAbilities[0]
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            game.resolveStack()

            game.librarySize(1) shouldBe 0
            game.getLifeTotal(1) shouldBe 21
        }
    }
}
