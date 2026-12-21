package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Spell Burst (TSP #79) — {X}{U} Instant.
 * "Buyback {3}. Counter target spell with mana value X."
 *
 * The first card combining {X} with buyback: X is announced before targets, the target must have
 * mana value exactly X, and the buyback {3} is paid on top without feeding X.
 */
class SpellBurstScenarioTest : ScenarioTestBase() {

    /** Player 1 has cast Grizzly Bears (mana value 2); player 2 holds priority with [islands] Islands. */
    private fun bearsOnStack(islands: Int): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Grizzly Bears")
            .withLandsOnBattlefield(1, "Forest", 2)
            .withCardInHand(2, "Spell Burst")
            .withLandsOnBattlefield(2, "Island", islands)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        game.castSpell(1, "Grizzly Bears").error shouldBe null
        game.passPriority().error shouldBe null
        game.state.priorityPlayerId shouldBe game.player2Id
        return game
    }

    private fun TestGame.castBurst(xValue: Int, buyback: Boolean): ExecutionResult {
        val burst = findCardsInHand(2, "Spell Burst").first()
        val bears = state.stack.first { state.getEntity(it)?.get<CardComponent>()?.name == "Grizzly Bears" }
        return execute(
            CastSpell(
                player2Id,
                burst,
                targets = listOf(ChosenTarget.Spell(bears)),
                xValue = xValue,
                declaredCostSlot = if (buyback) ChoiceSlot.BOUGHT_BACK else null,
            )
        )
    }

    init {
        test("X=2 with buyback counters a mana value 2 spell and returns Spell Burst to hand") {
            val game = bearsOnStack(islands = 6)

            game.castBurst(xValue = 2, buyback = true).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.findPermanent("Grizzly Bears") shouldBe null
            game.isInHand(2, "Spell Burst") shouldBe true
            game.isInGraveyard(2, "Spell Burst") shouldBe false
            withClue("{2}{U} plus buyback {3}: all six Islands are tapped") {
                game.findPermanents("Island").all { game.state.getEntity(it)?.has<TappedComponent>() == true } shouldBe true
            }
        }

        test("without buyback Spell Burst goes to the graveyard") {
            val game = bearsOnStack(islands = 3)

            game.castBurst(xValue = 2, buyback = false).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Spell Burst") shouldBe true
        }

        test("a spell whose mana value isn't X is not a legal target") {
            val game = bearsOnStack(islands = 7)

            game.castBurst(xValue = 3, buyback = true).error shouldNotBe null
            game.isInHand(2, "Spell Burst") shouldBe true
            game.state.stack.size shouldBe 1
        }
    }
}
