package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class WandOfTheWorldsoulScenarioTest : ScenarioTestBase() {

    init {
        test("granting convoke makes the next spell trigger a convoke observer even when paid with mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Wand of the Worldsoul")
                .withCardOnBattlefield(1, "Saint Traft and Rem Karolus", tapped = true)
                .withCardInHand(1, "Ornithopter")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val wand = game.findPermanent("Wand of the Worldsoul")!!
            val ability = cardRegistry.getCard("Wand of the Worldsoul")!!.script.activatedAbilities.last()
            game.execute(ActivateAbility(game.player1Id, wand, ability.id)).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Ornithopter").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val saint = game.findPermanent("Saint Traft and Rem Karolus")!!
            game.state.getEntity(saint)!!.has<TappedComponent>() shouldBe false
            game.state.pendingNextSpellKeywords.isEmpty() shouldBe true
        }
    }
}
