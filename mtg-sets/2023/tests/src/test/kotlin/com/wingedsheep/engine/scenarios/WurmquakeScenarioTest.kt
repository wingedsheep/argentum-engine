package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WurmquakeScenarioTest : ScenarioTestBase() {

    init {
        test("flashback spends ten mana and corrupted makes a second Wurm") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Wurmquake")
                .withCardOnBattlefield(1, "Staff of the Storyteller")
                .withLandsOnBattlefield(1, "Forest", 10)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.state = game.state.updateEntity(game.player2Id) {
                it.with(CountersComponent(mapOf(CounterType.POISON to 3)))
            }

            game.execute(CastSpell(
                game.player1Id, game.findCardsInGraveyard(1, "Wurmquake").single(),
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.FLASHBACK
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() as? OrderTriggersDecision)?.let {
                game.submitDecision(TriggerOrderResponse(it.id, it.triggers.indices.toList())).error shouldBe null
                game.resolveStack()
            }
            val staff = game.findPermanent("Staff of the Storyteller")!!
            game.state.getEntity(staff)!!.get<CountersComponent>()?.getCount(CounterType.STORY) shouldBe 2
            val wurms = game.state.getBattlefield().filter { game.state.projectedState.hasSubtype(it, "Wurm") }
            wurms.size shouldBe 2
            wurms.forEach {
                game.state.projectedState.getPower(it) shouldBe 10
                game.state.projectedState.hasKeyword(it, Keyword.TRAMPLE) shouldBe true
            }
            game.isInExile(1, "Wurmquake") shouldBe true
        }
    }
}
