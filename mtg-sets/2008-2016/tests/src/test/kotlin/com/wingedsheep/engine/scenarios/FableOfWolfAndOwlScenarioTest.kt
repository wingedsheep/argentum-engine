package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/**
 * Fable of Wolf and Owl (EVE #150) — {3}{G/U}{G/U}{G/U} Enchantment.
 *
 *   Whenever you cast a green spell, you may create a 2/2 green Wolf creature token.
 *   Whenever you cast a blue spell, you may create a 1/1 blue Bird creature token with flying.
 */
class FableOfWolfAndOwlScenarioTest : ScenarioTestBase() {

    init {
        test("a green spell makes a 2/2 Wolf, a blue spell a 1/1 flying Bird") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Fable of Wolf and Owl")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInHand(1, "Grizzly Bears")
                .withCardInHand(1, "Wind Drake")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() is YesNoDecision) shouldBe true
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            val wolf = game.findPermanents("Wolf Token").single()
            game.state.projectedState.getPower(wolf) shouldBe 2
            game.state.projectedState.getToughness(wolf) shouldBe 2
            game.findPermanents("Bird Token").shouldBeEmpty()

            game.castSpell(1, "Wind Drake").error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() is YesNoDecision) shouldBe true
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            val bird = game.findPermanents("Bird Token").single()
            game.state.projectedState.getPower(bird) shouldBe 1
            game.state.projectedState.hasKeyword(bird, Keyword.FLYING) shouldBe true
            game.findPermanents("Wolf Token").size shouldBe 1
        }

        test("declining the may creates no token") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Fable of Wolf and Owl")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInHand(1, "Llanowar Elves")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Llanowar Elves").error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Llanowar Elves") shouldBe true
            game.findPermanents("Wolf Token").shouldBeEmpty()
        }
    }
}
