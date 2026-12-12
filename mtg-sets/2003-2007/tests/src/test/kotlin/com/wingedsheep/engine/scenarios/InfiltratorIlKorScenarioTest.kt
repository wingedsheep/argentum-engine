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
import io.kotest.matchers.shouldNotBe

/** Infiltrator il-Kor — Shadow makes it unblockable by ordinary creatures; suspend makes it cheap. */
class InfiltratorIlKorScenarioTest : ScenarioTestBase() {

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
        test("suspended for {1}{U}, it arrives two upkeeps later with haste") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Infiltrator il-Kor")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardsInLibraries(8)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val card = game.findCardsInHand(1, "Infiltrator il-Kor").single()
            game.execute(SuspendCardFromHand(game.player1Id, card)).error shouldBe null
            game.isInExile(1, "Infiltrator il-Kor") shouldBe true
            game.timeCounters(card) shouldBe 2
            game.nextOwnUpkeep()
            game.timeCounters(card) shouldBe 1
            game.nextOwnUpkeep()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            val rogue = game.findPermanent("Infiltrator il-Kor")!!
            game.state.projectedState.hasKeyword(rogue, Keyword.HASTE) shouldBe true
        }

        test("a creature without shadow can't block it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Infiltrator il-Kor")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Infiltrator il-Kor" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Infiltrator il-Kor"))).error shouldNotBe null
        }
    }
}
