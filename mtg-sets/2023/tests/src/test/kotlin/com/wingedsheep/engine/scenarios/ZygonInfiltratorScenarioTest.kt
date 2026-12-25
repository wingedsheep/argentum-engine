package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ZygonInfiltratorScenarioTest : ScenarioTestBase() {
    init {
        for (leaves in listOf(true, false)) {
            val ending = if (leaves) "leaves" else "untaps after its stun counter is removed"
            test("the copied identity expires when the tapped creature $ending") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Zygon Infiltrator")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .apply {
                        repeat(3) {
                            withCardInLibrary(1, "Island")
                            withCardInLibrary(2, "Mountain")
                        }
                    }
                    .withCardInHand(1, "Unsummon")
                    .withLandsOnBattlefield(1, "Island", 4)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val infiltrator = game.findPermanent("Zygon Infiltrator")!!
                val giant = game.findPermanent("Hill Giant")!!
                game.execute(ActivateAbility(
                    game.player1Id, infiltrator, cardRegistry.getCard("Zygon Infiltrator")!!.activatedAbilities.first().id,
                    listOf(ChosenTarget.Permanent(giant))
                )).error shouldBe null
                game.resolveStack()
                // The copy changes the card's identity in layer 1. getName returns only a layer 3 override.
                fun identity() = game.state.getEntity(infiltrator)!!.get<CardComponent>()!!.name
                identity() shouldBe "Hill Giant"
                game.state.projectedState.getToughness(infiltrator) shouldBe 3
                game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe true
                game.state.getEntity(giant)!!.get<CountersComponent>()!!.getCount(CounterType.STUN) shouldBe 1
                if (leaves) {
                    game.castSpell(1, "Unsummon", giant).error shouldBe null
                    game.resolveStack()
                } else {
                    fun nextTurn() {
                        game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                        game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    }
                    nextTurn()
                    game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe true
                    (game.state.getEntity(giant)!!.get<CountersComponent>()?.getCount(CounterType.STUN) ?: 0) shouldBe 0
                    identity() shouldBe "Hill Giant"
                    nextTurn()
                    nextTurn()
                    game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe false
                }
                identity() shouldBe "Zygon Infiltrator"
                game.state.projectedState.getToughness(infiltrator) shouldBe 2
            }
        }
    }
}
