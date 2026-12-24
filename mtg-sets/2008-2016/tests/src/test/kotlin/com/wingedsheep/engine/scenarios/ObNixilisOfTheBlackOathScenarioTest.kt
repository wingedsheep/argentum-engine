package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.EmblemOwnedActivatedAbilityComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class ObNixilisOfTheBlackOathScenarioTest : ScenarioTestBase() {
    init {
        test("the emblem uses the same sacrificed power for its draw and life gain") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ob Nixilis of the Black Oath")
                .withCardOnBattlefield(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Swamp")
                .build()
            val walker = game.findPermanent("Ob Nixilis of the Black Oath")!!
            game.state = game.state.updateEntity(walker) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 8)) }
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Ob Nixilis of the Black Oath")!!,
                cardRegistry.getCard("Ob Nixilis of the Black Oath")!!.activatedAbilities[2].id
            )).error shouldBe null
            game.resolveStack()

            val emblem = game.state.entities.entries.single { it.value.has<EmblemOwnedActivatedAbilityComponent>() }.key
            val action = game.getLegalActions(1).mapNotNull { it.action as? ActivateAbility }.first { it.sourceId == emblem }
            val payment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent("Hill Giant")!!))
            game.execute(action.copy(costPayment = payment)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 23
            game.state.getHand(game.player1Id).size shouldBe 3
        }
    }
}
