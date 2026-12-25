package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import io.kotest.matchers.shouldBe

class SevenOfNineTertiaryAdjunctScenarioTest : ScenarioTestBase() {
    init {
        test("a nonland discard creates a new targeting window, a land discard does not") {
            for (discard in listOf("Grizzly Bears", "Island")) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Seven of Nine, Tertiary Adjunct")
                    .withCardOnBattlefield(1, "Starship Enterprise")
                    .withCardInHand(1, "Grizzly Bears")
                    .withCardInLibrary(1, "Island")
                    .build()

                val source = game.findPermanent("Seven of Nine, Tertiary Adjunct")!!
                val ship = game.findPermanent("Starship Enterprise")!!
                val ability = cardRegistry.getCard("Seven of Nine, Tertiary Adjunct")!!.activatedAbilities.single()
                game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
                game.resolveStack()
                game.selectCards(game.findCardsInHand(1, discard)).error shouldBe null
                game.resolveStack()
                game.isInGraveyard(1, discard) shouldBe true
                game.handSize(1) shouldBe 1

                val nonland = discard == "Grizzly Bears"
                game.hasPendingDecision() shouldBe nonland
                if (nonland) {
                    game.selectTargets(listOf(ship)).error shouldBe null
                    game.state.stack.size shouldBe 1
                    game.resolveStack()
                }
                val counters = game.state.getEntity(ship)?.get<CountersComponent>()
                (counters?.getCount(CounterType.CHARGE) ?: 0) shouldBe (if (nonland) 2 else 0)
            }
        }
    }
}
