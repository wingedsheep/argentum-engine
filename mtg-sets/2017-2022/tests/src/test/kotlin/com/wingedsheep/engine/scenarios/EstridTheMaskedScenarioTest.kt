package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class EstridTheMaskedScenarioTest : ScenarioTestBase() {
    init {
        test("the Mask replaces destruction of its enchanted permanent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Estrid, the Masked")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val creature = game.findPermanent("Grizzly Bears")!!
            val estrid = game.findPermanent("Estrid, the Masked")!!
            game.state = game.state.updateEntity(estrid) {
                it.with(CountersComponent().withAdded(CounterType.LOYALTY, 3))
            }
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Estrid, the Masked")!!,
                cardRegistry.getCard("Estrid, the Masked")!!.activatedAbilities[1].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()

            val mask = game.findPermanent("Mask")!!
            game.state.getEntity(mask)!!.get<AttachedToComponent>()!!.targetId shouldBe creature
            game.state.projectedState.hasKeyword(mask, Keyword.UMBRA_ARMOR) shouldBe true
            game.castSpell(1, "Lightning Bolt", creature).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Mask") shouldBe false
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}
