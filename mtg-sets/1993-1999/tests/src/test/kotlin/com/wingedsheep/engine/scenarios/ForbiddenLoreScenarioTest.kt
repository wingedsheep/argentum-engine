package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe

class ForbiddenLoreScenarioTest : ScenarioTestBase() {
    init {
        test("enchanted land taps to pump another creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Forest")
                .withCardAttachedTo(1, "Forbidden Lore", "Forest")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()

            val land = game.findPermanent("Forest")!!
            val grant = cardRegistry.getCard("Forbidden Lore")!!.script.staticAbilities.filterIsInstance<GrantActivatedAbility>().single()
            game.execute(ActivateAbility(
                game.player1Id, land, grant.ability.id,
                targets = listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.state.getEntity(land)!!.has<TappedComponent>() shouldBe true
            val bear = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bear) shouldBe 4
            game.state.projectedState.getToughness(bear) shouldBe 3
        }
    }
}
