package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Helix Pinnacle — {X} puts X tower counters on it, and an intervening-if upkeep trigger wins the
 * game at 100 or more.
 */
class HelixPinnacleScenarioTest : ScenarioTestBase() {

    private val pinnacleAbilityId by lazy {
        cardRegistry.getCard("Helix Pinnacle")!!.activatedAbilities.first().id
    }

    private fun towers(game: TestGame): Int =
        game.state.getEntity(game.findPermanent("Helix Pinnacle")!!)
            ?.get<CountersComponent>()?.getCount(CounterType.TOWER) ?: 0

    private fun setTowers(game: TestGame, amount: Int) {
        val pinnacle = game.findPermanent("Helix Pinnacle")!!
        game.state = game.state.updateEntity(pinnacle) { c ->
            c.with(CountersComponent().withAdded(CounterType.TOWER, amount))
        }
    }

    private fun TestGame.passToPlayerOneUpkeep() {
        passUntilPhase(Phase.ENDING, Step.END)
        passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        resolveStack()
    }

    private fun upkeepGame() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Helix Pinnacle")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(2)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("{X} puts X tower counters on it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Helix Pinnacle")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val pinnacle = game.findPermanent("Helix Pinnacle")!!

            game.execute(ActivateAbility(game.player1Id, pinnacle, pinnacleAbilityId, xValue = 3)).error shouldBe null
            game.resolveStack()

            towers(game) shouldBe 3
        }

        test("99 tower counters at upkeep doesn't trigger") {
            val game = upkeepGame()
            setTowers(game, 99)

            game.passToPlayerOneUpkeep()

            game.state.gameOver shouldBe false
            towers(game) shouldBe 99
        }

        test("100 tower counters at upkeep wins the game") {
            val game = upkeepGame()
            setTowers(game, 100)

            game.passToPlayerOneUpkeep()

            game.state.gameOver shouldBe true
            game.state.winnerId shouldBe game.player1Id
        }
    }
}
