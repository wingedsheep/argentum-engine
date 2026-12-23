package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class BaronSengirScenarioTest : ScenarioTestBase() {
    init {
        test("the Baron can protect another Vampire but cannot target himself") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Baron Sengir")
                .withCardOnBattlefield(1, "Sengir Vampire")
                .withCardsInHand(1, "Lightning Bolt", 2)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .build()
            val baron = game.findPermanent("Baron Sengir")!!
            val vampire = game.findPermanent("Sengir Vampire")!!
            fun shield(creature: EntityId) = game.execute(ActivateAbility(
                game.player1Id, baron, cardRegistry.getCard("Baron Sengir")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(creature))
            ))
            shield(baron).error shouldNotBe null
            shield(vampire).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", vampire).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", vampire).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Sengir Vampire") shouldBe true
            game.state.getEntity(vampire)!!.has<TappedComponent>() shouldBe true
        }
    }
}
