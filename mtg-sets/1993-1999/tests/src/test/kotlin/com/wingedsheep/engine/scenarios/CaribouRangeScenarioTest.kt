package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe

class CaribouRangeScenarioTest : ScenarioTestBase() {
    init {
        test("the enchanted land makes the token and the aura sacrifices it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forest")
                .withCardAttachedTo(1, "Caribou Range", "Forest")
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()

            val land = game.findPermanent("Forest")!!
            val grant = cardRegistry.getCard("Caribou Range")!!.script.staticAbilities.filterIsInstance<GrantActivatedAbility>().single()
            game.execute(ActivateAbility(
                game.player1Id, land, grant.ability.id
            )).error shouldBe null
            game.resolveStack()
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
            val ability = cardRegistry.getCard("Caribou Range")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Caribou Range")!!, ability.id,
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent("Caribou Token")!!))
            )).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Caribou Token") shouldBe false
            game.getLifeTotal(1) shouldBe 21
        }
    }
}
