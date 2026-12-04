package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.IgnoreStaticEffect
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Leonin Arbiter (SOM #14) — {1}{W} Creature — Cat Cleric 2/2.
 *
 *   Players can't search libraries. Any player may pay {2} for that player to ignore this effect
 *   until end of turn.
 *
 * The special action's rules matrix lives in the engine's `IgnoreStaticEffectSpecialActionTest`;
 * this pins the card: an opponent's Arbiter stops Rampant Growth until its caster pays {2}.
 */
class LeoninArbiterScenarioTest : ScenarioTestBase() {

    private fun game() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(2, "Leonin Arbiter")
        .withCardInHand(1, "Rampant Growth")
        .withLandsOnBattlefield(1, "Forest", 4)
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("without paying, Rampant Growth finds no land") {
            val game = game()
            val librarySize = game.librarySize(1)
            game.castSpell(1, "Rampant Growth").error shouldBe null
            game.resolveStack()
            withClue("no search, so nothing to choose") { game.hasPendingDecision() shouldBe false }
            game.librarySize(1) shouldBe librarySize
        }

        test("after paying {2}, its caster searches as usual") {
            val game = game()
            val arbiter = game.findPermanent("Leonin Arbiter")!!
            val offer = game.getLegalActions(1).single { it.actionType == "IgnoreStaticEffect" }
            offer.description shouldBe "Pay {2}: ignore Leonin Arbiter's effect this turn"
            game.execute(IgnoreStaticEffect(game.player1Id, arbiter)).error shouldBe null

            game.castSpell(1, "Rampant Growth").error shouldBe null
            game.resolveStack()
            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
        }
    }
}
