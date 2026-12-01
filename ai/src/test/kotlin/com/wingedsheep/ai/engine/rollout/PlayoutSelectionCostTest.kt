package com.wingedsheep.ai.engine.rollout

import com.wingedsheep.ai.engine.CombatAdvisor
import com.wingedsheep.ai.engine.GameSimulator
import com.wingedsheep.ai.engine.evaluation.EvaluationWeights
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActionProcessor
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.legalactions.EnumerationMode
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eoe.cards.WarmakerGunship
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.GameRng
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * A playout pays an activation's selection cost instead of submitting it unpaid.
 *
 * Off a player report (2026-12-01): the engine AI charged an already-stationed Warmaker Gunship.
 * The static evaluator scored the activation below passing; the rollouts flipped it, because the
 * playout policy sampled Station ("Tap another untapped creature you control: …") without naming
 * a creature to tap, the engine refused it, and [PlayoutEngine] answered the refusal by passing
 * priority — throwing that main phase away in whichever playouts happened to draw it.
 */
class PlayoutSelectionCostTest : ScenarioTestBase() {

    init {
        cardRegistry.register(listOf(WarmakerGunship))

        test("a sampled Station activation names the creature it taps, and the engine accepts it") {
            val game = scenario().withPlayers()
                .withRngSeed(20261201L)
                .withActivePlayer(1)
                .withCardOnBattlefield(1, "Warmaker Gunship")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .apply { repeat(8) { withCardInLibrary(1, "Mountain"); withCardInLibrary(2, "Forest") } }
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val state = game.state
            val playerId = game.player1Id
            val evaluator = EvaluationWeights.DEFAULT.toEvaluator()
            val policy = PlayoutPolicy(CombatAdvisor(GameSimulator(cardRegistry), evaluator, cardRegistry))
            val processor = ActionProcessor(services, computeUndo = false)
            val crew = state.getBattlefield(playerId).filter {
                state.getEntity(it)?.get<CardComponent>()?.name != "Warmaker Gunship"
            }

            var stationed = 0
            (1L..64L).forEach { seed ->
                val (action, _) = policy.decide(state, playerId, GameRng(seed)) {
                    services.legalActionEnumerator.enumerate(state, playerId, EnumerationMode.ACTIONS_ONLY)
                }
                if (action !is ActivateAbility) return@forEach
                stationed++
                val tapped = action.costPayment?.tappedPermanents.orEmpty()
                withClue("seed $seed") {
                    tapped shouldHaveSize 1
                    tapped.single() shouldBeIn crew
                    processor.process(state, action).result.error shouldBe null
                }
            }
            // Otherwise the loop above proved nothing about the activation.
            stationed shouldBeGreaterThan 0
        }
    }
}
