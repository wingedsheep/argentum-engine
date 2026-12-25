package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BrassInfiniscopeScenarioTest : ScenarioTestBase() {
    init {
        test("A mana activation remembers only the next X spell and rounds odd X down") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Brass Infiniscope")
                .withCardInHand(1, "Ivy Elemental")
                .withCardInHand(1, "Ivy Elemental")
                .withLandsOnBattlefield(1, "Forest", 8)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val artifact = game.findPermanent("Brass Infiniscope")!!
            val ability = cardRegistry.requireCard("Brass Infiniscope").activatedAbilities.single().id
            game.execute(ActivateAbility(game.player1Id, artifact, ability)).error shouldBe null
            game.castXSpell(1, "Ivy Elemental", 3).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 21
            game.findCardsInHand(1, "Swamp").size shouldBe 1
            game.castXSpell(1, "Ivy Elemental", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 21
            game.findCardsInHand(1, "Swamp").size shouldBe 1
        }
    }
}
