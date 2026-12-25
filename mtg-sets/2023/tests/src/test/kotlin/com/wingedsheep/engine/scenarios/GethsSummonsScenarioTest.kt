package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class GethsSummonsScenarioTest : ScenarioTestBase() {

    init {
        test("the poisoned graveyard qualifies only at cast time and permits one card per owner") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Geth's Summons")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val own = ChosenTarget.Card(game.findCardsInGraveyard(1, "Grizzly Bears").single(), game.player1Id, Zone.GRAVEYARD)
            val other = ChosenTarget.Card(game.findCardsInGraveyard(2, "Hill Giant").single(), game.player2Id, Zone.GRAVEYARD)
            val spell = game.findCardsInHand(1, "Geth's Summons").single()
            (game.execute(CastSpell(game.player1Id, spell, targets = listOf(other))).error != null) shouldBe true
            game.state = game.state.updateEntity(game.player2Id) {
                it.with(CountersComponent(mapOf(CounterType.POISON to 3)))
            }

            game.execute(CastSpell(game.player1Id, spell, targets = listOf(own, other))).error shouldBe null
            game.state = game.state.updateEntity(game.player2Id) { it.without<CountersComponent>() }
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.state.projectedState.getController(game.findPermanent("Hill Giant")!!) shouldBe game.player1Id
        }
    }
}
