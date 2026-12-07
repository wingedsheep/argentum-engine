package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Bant Sureblade — {G/U}{W} 2/1.
 *
 * As long as you control another multicolored permanent, it gets +1/+1 and has first strike.
 * Itself (multicolored) doesn't count, nor do monocolored permanents or an opponent's
 * multicolored permanent.
 */
class BantSurebladeScenarioTest : ScenarioTestBase() {
    init {
        test("itself, a monocolored permanent and an opponent's multicolored permanent don't enable the bonus") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Bant Sureblade")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Gloryscale Viashino")
                .build()
            val sureblade = game.findPermanent("Bant Sureblade")!!
            game.state.projectedState.getPower(sureblade) shouldBe 2
            game.state.projectedState.getToughness(sureblade) shouldBe 1
            game.state.projectedState.hasKeyword(sureblade, Keyword.FIRST_STRIKE) shouldBe false
        }

        test("another multicolored permanent you control grants +1/+1 and first strike until it leaves") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Bant Sureblade")
                .withCardOnBattlefield(1, "Gloryscale Viashino")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val sureblade = game.findPermanent("Bant Sureblade")!!
            game.state.projectedState.getPower(sureblade) shouldBe 3
            game.state.projectedState.getToughness(sureblade) shouldBe 2
            game.state.projectedState.hasKeyword(sureblade, Keyword.FIRST_STRIKE) shouldBe true

            game.castSpell(1, "Unsummon", targetId = game.findPermanent("Gloryscale Viashino")!!).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Gloryscale Viashino") shouldBe false
            game.state.projectedState.getPower(sureblade) shouldBe 2
            game.state.projectedState.getToughness(sureblade) shouldBe 1
            game.state.projectedState.hasKeyword(sureblade, Keyword.FIRST_STRIKE) shouldBe false
        }
    }
}
