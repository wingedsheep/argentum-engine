package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class SelectionCountTest : ScenarioTestBase() {
    init {
        val negative = DynamicAmount.Subtract(DynamicAmount.Fixed(1), DynamicAmount.Fixed(3))

        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardInHand(1, "Grizzly Bears")
            .withCardInHand(1, "Island")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.select(
            mode: SelectionMode,
            showAll: Boolean = false,
            restrictions: List<SelectionRestriction> = emptyList(),
            pool: PipelineState = PipelineState(storedCollections = mapOf("pool" to state.getHand(player1Id))),
        ) =
            this@SelectionCountTest.services.effectExecutorRegistry.execute(
                state,
                SelectFromCollectionEffect(
                    from = "pool", selection = mode, storeSelected = "picked",
                    storeRemainder = "rest", showAllCards = showAll, restrictions = restrictions
                ),
                EffectContext(
                    sourceId = null, controllerId = player1Id,
                    pipeline = pool
                )
            )

        test("negative exact, optional and random counts keep every card in the original order") {
            val game = board()
            for (mode in listOf(
                SelectionMode.ChooseExactly(negative),
                SelectionMode.ChooseUpTo(negative),
                SelectionMode.Random(negative),
                SelectionMode.Random(DynamicAmount.Fixed(0))
            )) {
                val result = game.select(mode)
                result.error shouldBe null
                result.state.pendingDecision shouldBe null
                result.updatedCollections["picked"] shouldBe emptyList()
                result.updatedCollections["rest"] shouldBe game.state.getHand(game.player1Id)
                val expectedRng = if (mode is SelectionMode.Random) {
                    game.state.rng.shuffle(game.state.getHand(game.player1Id)).second
                } else game.state.rng
                result.state.rng shouldBe expectedRng
            }
        }

        test("showing the cards still allows a look with zero selectable cards") {
            val game = board()
            game.select(SelectionMode.ChooseExactly(negative), showAll = true).state.pendingDecision shouldBe null
            val result = game.select(SelectionMode.ChooseUpTo(negative), showAll = true)
            val decision = result.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            decision.minSelections shouldBe 0
            decision.maxSelections shouldBe 0
            decision.nonSelectableOptions shouldBe game.state.getHand(game.player1Id)
        }

        test("a zero-count look also shows an empty privately filtered pool") {
            val game = board()
            val pool = PipelineState(storedCollections = mapOf(
                "pool" to emptyList(),
                PipelineState.hiddenPoolKey("pool") to listOf(game.player1Id)
            ))
            val mode = SelectionMode.ChooseUpTo(DynamicAmount.Fixed(0))
            game.select(mode, pool = pool).state.pendingDecision shouldBe null
            game.select(mode, showAll = true, pool = pool).state.pendingDecision
                .shouldBeInstanceOf<SelectCardsDecision>().maxSelections shouldBe 0
        }

        test("a restriction on a hidden hand cannot disclose whether any card fits by skipping the question") {
            val game = board()
            val one = DynamicAmount.Fixed(1)
            val cap = listOf(SelectionRestriction.TotalManaValueAtMost(0))
            val onlyCreatures = scenario().withPlayers("Player", "Opponent")
                .withCardInHand(1, "Grizzly Bears").withCardInHand(1, "Grizzly Bears")
                .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            for (mode in listOf(SelectionMode.ChooseExactly(one), SelectionMode.ChooseUpTo(one), SelectionMode.ChooseAnyNumber)) {
                val empty = onlyCreatures.select(mode, restrictions = cap)
                empty.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().maxSelections shouldBe 0
                val nonempty = game.select(mode, restrictions = cap)
                nonempty.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().maxSelections shouldBe 1
            }
            onlyCreatures.select(SelectionMode.ChooseUpTo(DynamicAmount.Fixed(0)), restrictions = cap)
                .state.pendingDecision shouldBe null
        }
    }
}
