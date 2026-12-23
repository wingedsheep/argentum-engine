package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe

class HotSpringsScenarioTest : ScenarioTestBase() {
    init {
        test("enchanted land taps to protect a player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forest")
                .withCardAttachedTo(1, "Hot Springs", "Forest")
                .withCardOnBattlefield(1, "Mountain")
                .withCardInHand(1, "Lightning Bolt")
                .build()

            val land = game.findPermanent("Forest")!!
            val grant = cardRegistry.getCard("Hot Springs")!!.script.staticAbilities.filterIsInstance<GrantActivatedAbility>().single()
            game.execute(ActivateAbility(
                game.player1Id, land, grant.ability.id,
                targets = listOf(ChosenTarget.Player(game.player1Id))
            )).error shouldBe null
            game.resolveStack()
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 18
        }
    }
}
