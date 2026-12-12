package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe

/** Petrified Plating — Suspend on an Aura: its target is chosen when it is finally cast, not when it is suspended. */
class PetrifiedPlatingScenarioTest : ScenarioTestBase() {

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
        test("suspended for {G}, it is cast onto a creature two upkeeps later") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Petrified Plating")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardsInLibraries(8)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val card = game.findCardsInHand(1, "Petrified Plating").single()
            game.execute(SuspendCardFromHand(game.player1Id, card)).error shouldBe null
            game.isInExile(1, "Petrified Plating") shouldBe true
            game.timeCounters(card) shouldBe 2
            game.nextOwnUpkeep()
            game.timeCounters(card) shouldBe 1
            game.nextOwnUpkeep()
            game.answerYesNo(true).error shouldBe null
            game.selectTargets(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.getToughness(bears) shouldBe 4
        }
    }
}
