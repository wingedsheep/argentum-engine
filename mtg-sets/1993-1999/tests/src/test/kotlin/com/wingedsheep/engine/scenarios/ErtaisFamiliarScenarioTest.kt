package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ErtaisFamiliarScenarioTest : ScenarioTestBase() {
    init {
        test("the phase-out trigger mills three even though the Familiar is absent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Ertai's Familiar")
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(2, "Swamp")
                .withCardInLibrary(2, "Mountain")
                .build()
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.isOnBattlefield("Ertai's Familiar") shouldBe false
            game.state.getGraveyard(game.player2Id).size shouldBe 3
        }

        test("leaving play mills three without phasing out") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ertai's Familiar")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Mountain")
                .build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Ertai's Familiar")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Ertai's Familiar") shouldBe true
            game.state.getLibrary(game.player1Id).size shouldBe 0
        }

        test("the activated protection stops an explicit phase-out as well") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ertai's Familiar")
                .withCardOnBattlefield(1, "Vodalian Illusionist")
                .withLandsOnBattlefield(1, "Island", 3)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Ertai's Familiar")!!,
                cardRegistry.getCard("Ertai's Familiar")!!.activatedAbilities.single().id
            )).error shouldBe null
            game.resolveStack()
            val familiar = game.findPermanent("Ertai's Familiar")!!
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Vodalian Illusionist")!!,
                cardRegistry.getCard("Vodalian Illusionist")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(familiar))
            )).error shouldBe null
            game.resolveStack()
            game.findPermanent("Ertai's Familiar") shouldBe familiar
        }
    }
}
