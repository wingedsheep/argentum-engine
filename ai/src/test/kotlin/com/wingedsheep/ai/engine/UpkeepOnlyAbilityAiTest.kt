package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.legalactions.EnumerationMode
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.legalactions.MeaningfulActionFilter
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Auto-pass skips your own upkeep, and the AI's enumeration-free fast path skipped it with the state
 * alone, so an ability that can only be activated there — forecast on Pride of the Clouds, Eternal
 * Dragon in the graveyard — was never considered. The step now opens for those abilities, and for
 * nothing else.
 */
class UpkeepOnlyAbilityAiTest : ScenarioTestBase() {

    private fun myUpkeep(lands: Int, setUp: ScenarioBuilder.() -> Unit): TestGame {
        val builder = scenario().withPlayers()
            .withTurnNumber(9)
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.BEGINNING, Step.UPKEEP)
            .withLandsOnBattlefield(1, "Tundra", lands)
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withLandsOnBattlefield(2, "Forest", 5)
            .withCardOnBattlefield(2, "Grizzly Bears")
        repeat(20) { builder.withCardInLibrary(1, "Island").withCardInLibrary(2, "Forest") }
        builder.setUp()
        return builder.build()
    }

    private fun TestGame.choice(): GameAction =
        AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).chooseAction(state)

    private fun TestGame.serverAutoPasses(): Boolean = MeaningfulActionFilter.shouldAutoPass(
        state, player1Id,
        LegalActionEnumerator.create(cardRegistry).enumerate(state, player1Id, EnumerationMode.ACTIONS_ONLY),
        cardRegistry = cardRegistry,
    )

    private fun TestGame.fastPathPasses() =
        MeaningfulActionFilter.canAutoPassWithoutEnumerating(state, player1Id, cardRegistry)

    private fun TestGame.activated(action: GameAction) =
        state.getEntity(action.shouldBeInstanceOf<ActivateAbility>().sourceId)?.get<CardComponent>()?.name

    init {
        test("the AI forecasts in its upkeep, once, and leaves its instant alone") {
            val game = myUpkeep(lands = 5) {
                withCardInHand(1, "Pride of the Clouds")
                withCardInHand(1, "Shock")
            }
            (game.fastPathPasses() to game.serverAutoPasses()) shouldBe (false to false)
            val forecast = game.choice()
            game.activated(forecast) shouldBe "Pride of the Clouds"

            game.execute(forecast).error shouldBe null
            game.resolveStack()
            game.state.step shouldBe Step.UPKEEP
            game.serverAutoPasses() shouldBe true
            game.choice().shouldBeInstanceOf<PassPriority>()
        }

        test("and returns Eternal Dragon from its graveyard") {
            val game = myUpkeep(lands = 6) { withCardInGraveyard(1, "Eternal Dragon") }
            game.serverAutoPasses() shouldBe false
            game.activated(game.choice()) shouldBe "Eternal Dragon"
        }

        test("but keeps the mana when a better spell needs it in the main phase") {
            fun choice(lands: Int) = myUpkeep(lands) {
                withCardInHand(1, "Pride of the Clouds")
                withCardInHand(1, "Serra Angel")
            }.let { game -> game.activated(game.choice().takeIf { it !is PassPriority } ?: return@let null) }
            choice(lands = 4) shouldBe null
            choice(lands = 8) shouldBe "Pride of the Clouds"
        }

        test("a forecast it can't pay for opens nothing, not even for a castable instant") {
            val game = myUpkeep(lands = 2) {
                withCardInHand(1, "Pride of the Clouds")
                withCardInHand(1, "Shock")
            }
            game.serverAutoPasses() shouldBe true
            game.choice().shouldBeInstanceOf<PassPriority>()
        }

        test("instants and abilities for any time still pass, without enumerating") {
            val game = myUpkeep(lands = 5) {
                withCardInHand(1, "Shock")
                withCardOnBattlefield(1, "Paradox Shaper")
                withCardInGraveyard(1, "Grizzly Bears")
            }
            (game.fastPathPasses() to game.serverAutoPasses()) shouldBe (true to true)
            game.choice().shouldBeInstanceOf<PassPriority>()
        }
    }
}
