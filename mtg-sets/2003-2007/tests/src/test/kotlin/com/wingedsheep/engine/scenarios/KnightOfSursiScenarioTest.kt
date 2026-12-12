package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/** Knight of Sursi — Flanking shrinks the blocker; suspend 3 costs a single {W}. */
class KnightOfSursiScenarioTest : ScenarioTestBase() {

    private fun ScenarioBuilder.withCardsInLibraries(n: Int): ScenarioBuilder {
        repeat(n) { withCardInLibrary(1, "Island").withCardInLibrary(2, "Island") }
        return this
    }

    private fun TestGame.timeCounters(id: EntityId) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    /** Player 1's next upkeep, with its triggers resolved as far as the first decision. */
    private fun TestGame.nextOwnUpkeep() {
        do {
            passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
        } while (state.activePlayerId != player1Id)
        resolveStack()
    }

    init {
        test("suspended for {W}, it arrives three upkeeps later with haste") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Knight of Sursi")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardsInLibraries(8)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val card = game.findCardsInHand(1, "Knight of Sursi").single()
            game.execute(SuspendCardFromHand(game.player1Id, card)).error shouldBe null
            game.isInExile(1, "Knight of Sursi") shouldBe true
            game.timeCounters(card) shouldBe 3
            game.nextOwnUpkeep()
            game.timeCounters(card) shouldBe 2
            game.nextOwnUpkeep()
            game.timeCounters(card) shouldBe 1
            game.nextOwnUpkeep()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            val knight = game.findPermanent("Knight of Sursi")!!
            game.state.projectedState.hasKeyword(knight, Keyword.HASTE) shouldBe true
        }

        test("a flyer without flanking that blocks it gets -1/-1") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Knight of Sursi")
                .withCardOnBattlefield(2, "Wind Drake")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Knight of Sursi" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wind Drake" to listOf("Knight of Sursi"))).error shouldBe null
            game.resolveStack()
            val drake = game.findPermanent("Wind Drake")!!
            game.state.projectedState.getPower(drake) shouldBe 1
            game.state.projectedState.getToughness(drake) shouldBe 1
        }
    }
}
