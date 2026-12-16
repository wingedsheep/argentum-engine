package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Aspect of Mongoose — enchanted creature has shroud; when the Aura is put into a graveyard from the
 * battlefield, it returns to its owner's hand.
 */
class AspectOfMongooseScenarioTest : ScenarioTestBase() {
    init {
        test("grants shroud, and comes back to hand when the Aura itself is destroyed") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Aspect of Mongoose", "Grizzly Bears")
                .withCardInHand(1, "Disenchant")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasKeyword(bears, Keyword.SHROUD) shouldBe true

            val aura = game.findPermanent("Aspect of Mongoose")!!
            game.castSpell(1, "Disenchant", aura).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Aspect of Mongoose") shouldBe true
            game.isInGraveyard(1, "Aspect of Mongoose") shouldBe false
        }
    }
}
