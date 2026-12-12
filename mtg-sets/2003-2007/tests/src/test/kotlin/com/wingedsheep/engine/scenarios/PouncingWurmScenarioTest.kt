package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Pouncing Wurm (PLC #136): kicked, it enters with three +1/+1 counters and with haste.
 */
class PouncingWurmScenarioTest : ScenarioTestBase() {

    private fun TestGame.cast(kicked: Boolean) {
        val cardId = findCardsInHand(1, "Pouncing Wurm").single()
        val actions = getLegalActions(1).filter { (it.action as? CastSpell)?.cardId == cardId }
        val chosen = actions.single { it.actionType == if (kicked) "CastWithKicker" else "CastSpell" }
        execute(chosen.action).error shouldBe null
        resolveStack()
    }

    private fun board(): TestGame = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Pouncing Wurm")
        .withLandsOnBattlefield(1, "Forest", 7)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.counters(): Int =
        state.getEntity(findPermanent("Pouncing Wurm")!!)!!
            .get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    init {
        test("kicked, it enters as a 6/6 with haste") {
            val game = board()
            game.cast(kicked = true)
            val wurm = game.findPermanent("Pouncing Wurm")!!
            game.counters() shouldBe 3
            game.state.projectedState.getPower(wurm) shouldBe 6
            game.state.projectedState.getToughness(wurm) shouldBe 6
            game.state.projectedState.hasKeyword(wurm, Keyword.HASTE) shouldBe true

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Pouncing Wurm" to 2)).error shouldBe null
        }

        test("unkicked, it is a plain 3/3 without haste") {
            val game = board()
            game.cast(kicked = false)
            val wurm = game.findPermanent("Pouncing Wurm")!!
            game.counters() shouldBe 0
            game.state.projectedState.getPower(wurm) shouldBe 3
            game.state.projectedState.hasKeyword(wurm, Keyword.HASTE) shouldBe false
        }
    }
}
