package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class ArensonsAuraScenarioTest : ScenarioTestBase() {
    init {
        test("sacrifices itself to destroy an opposing enchantment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Arenson's Aura")
                .withCardOnBattlefield(2, "Crusade")
                .withLandsOnBattlefield(1, "Plains", 1)
                .build()

            val ability = cardRegistry.getCard("Arenson's Aura")!!.script.activatedAbilities.first()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Arenson's Aura")!!, ability.id,
                targets = listOf(ChosenTarget.Permanent(game.findPermanent("Crusade")!!)),
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(game.findPermanent("Arenson's Aura")!!))
            )).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Arenson's Aura") shouldBe true
            game.isInGraveyard(2, "Crusade") shouldBe true
        }
    }
}
