package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.legalactions.TargetInfo
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.GameRng
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "{X}, {T}, Sacrifice this artifact: X target creatures can't be blocked this turn" (Runed Arch):
 * the number of targets is X, so the AI announces both together.
 */
class ExactXActivationAiTest : ScenarioTestBase() {

    private fun board(lands: Int) = scenario()
        .withPlayers()
        .withCardOnBattlefield(1, "Runed Arch")
        .withLandsOnBattlefield(1, "Forest", lands)
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardOnBattlefield(2, "Hill Giant")
        .withLifeTotal(2, 4)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.archOffer() = LegalActionEnumerator.create(cardRegistry).enumerate(state, player1Id)
        .single { offer ->
            (offer.action as? ActivateAbility)
                ?.let { state.getEntity(it.sourceId)?.get<CardComponent>()?.name == "Runed Arch" } == true
        }

    init {
        test("the AI makes both attackers unblockable for the win, announcing X = 2") {
            val game = board(lands = 2)

            val chosen = AIPlayer.create(cardRegistry, game.player1Id).chooseAction(game.state)
                .shouldBeInstanceOf<ActivateAbility>()
            chosen.xValue shouldBe 2
            chosen.targets.size shouldBe 2
            withClue("the activation it chose is legal") { game.execute(chosen).error shouldBe null }
        }

        test("with no mana for X a committed caller gets X = 0 and no targets, which is legal") {
            val binders = listOf<(GameState, LegalAction) -> LegalAction>(
                XCostSelection::bindBestX,
                { state, offer -> XCostSelection.sampleX(state, offer, GameRng(1)).first },
            )
            for (bind in binders) {
                val game = board(lands = 0)
                val bound = bind(game.state, game.archOffer())
                (bound.action as ActivateAbility).xValue shouldBe 0
                val aimed = TargetSelection.fillHeuristically(
                    game.state, bound, game.player1Id, fillPartialRequirements = true
                ) as ActivateAbility
                aimed.targets.shouldBeEmpty()
                game.execute(aimed).error shouldBe null
            }
        }

        test("a target cap of 0 takes nothing only when the cap is X itself") {
            val game = board(lands = 0)
            val bears = game.findAllPermanents("Grizzly Bears")
            fun picks(capIsX: Boolean) = TargetSelection.pick(
                game.state,
                TargetInfo(
                    index = 0, description = "", minTargets = 0, maxTargets = 0,
                    validTargets = bears, xConstrainsCount = capIsX,
                ),
                bears,
            ) { 0.0 }

            picks(capIsX = true).shouldBeEmpty()
            withClue("\"up to twice X\" (Erebos's Intervention) reads 0 until X is known") {
                picks(capIsX = false).size shouldBe 1
            }
        }

        test("with no mana for X there is no X worth simulating") {
            val game = board(lands = 0)
            XCostSelection.expandToX(game.state, game.archOffer()).shouldBeEmpty()
        }
    }
}
