package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.m10.cards.CudgelTroll
import io.kotest.matchers.shouldBe

class RetributionOfTheMeekScenarioTest : ScenarioTestBase() {

    init {
        test("destroys on both sides through regeneration while sparing small and indestructible creatures") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Retribution of the Meek")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardOnBattlefield(1, "Cudgel Troll")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardOnBattlefield(2, "Zetalpa, Primal Dawn")
                .build()

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Cudgel Troll")!!,
                    abilityId = CudgelTroll.activatedAbilities.single().id
                )
            ).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Retribution of the Meek").error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Cudgel Troll") shouldBe true
            game.isInGraveyard(2, "Craw Wurm") shouldBe true
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.isOnBattlefield("Zetalpa, Primal Dawn") shouldBe true
        }
    }
}
