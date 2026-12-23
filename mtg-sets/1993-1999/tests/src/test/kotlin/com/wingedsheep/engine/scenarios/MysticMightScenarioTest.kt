package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.matchers.shouldBe

class MysticMightScenarioTest : ScenarioTestBase() {
    init {
        test("the enchanted land can tap to pump a creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Island")
                .withCardAttachedTo(1, "Mystic Might", "Island")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()
            val island = game.findPermanent("Island")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val ability = cardRegistry.getCard("Mystic Might")!!.script.staticAbilities
                .filterIsInstance<GrantActivatedAbility>().single().ability
            game.execute(ActivateAbility(
                game.player1Id, island, ability.id, targets = listOf(ChosenTarget.Permanent(bears))
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.getEntity(island)!!.has<TappedComponent>() shouldBe true
        }
    }
}
