package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Eternity Vessel (ZEN #200) — {6} Artifact
 * "This artifact enters with X charge counters on it, where X is your life total.
 *  Landfall — Whenever a land you control enters, you may have your life total become the number of
 *  charge counters on this artifact."
 *
 * Proves the enters-with replacement reads the controller's life total as the artifact enters, and that
 * the landfall trigger later sets the life total back to the counter count (or does nothing when declined).
 */
class EternityVesselScenarioTest : ScenarioTestBase() {

    private fun castVesselThenDropLife(): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withLifeTotal(1, 17)
            .withLandsOnBattlefield(1, "Wastes", 6)
            .withCardInHand(1, "Eternity Vessel")
            .withCardInHand(1, "Forest")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        val cast = game.castSpell(1, "Eternity Vessel")
        withClue("casting should succeed: ${cast.error}") { cast.error shouldBe null }
        game.resolveStack()

        val vessel = game.findPermanent("Eternity Vessel")
        vessel shouldNotBe null
        withClue("enters with charge counters equal to the life total as it entered") {
            game.state.getEntity(vessel!!)?.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 17
        }

        // Life drops to 5 after it entered; the counters don't follow.
        game.state = game.state.updateEntity(game.player1Id) { it.with(LifeTotalComponent(5)) }
        game.getLifeTotal(1) shouldBe 5
        return game
    }

    private fun playForest(game: TestGame) {
        val forest = game.state.getHand(game.player1Id).first { id ->
            game.state.getEntity(id)?.get<CardComponent>()?.name == "Forest"
        }
        val played = game.execute(PlayLand(game.player1Id, forest))
        withClue("playing the land should succeed: ${played.error}") { played.error shouldBe null }
    }

    init {
        context("Eternity Vessel") {

            test("landfall sets the life total to the number of charge counters") {
                val game = castVesselThenDropLife()
                playForest(game)
                game.resolveStack()
                withClue("the 'may' prompt is offered") { game.hasPendingDecision() shouldBe true }
                game.answerYesNo(true)
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 17
            }

            test("declining the landfall trigger leaves the life total unchanged") {
                val game = castVesselThenDropLife()
                playForest(game)
                game.resolveStack()
                game.answerYesNo(false)
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 5
            }
        }
    }
}
