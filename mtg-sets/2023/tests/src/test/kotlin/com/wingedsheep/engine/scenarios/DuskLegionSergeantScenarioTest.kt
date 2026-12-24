package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DuskLegionSergeantScenarioTest : ScenarioTestBase() {

    init {
        test("a nontoken Vampire persists after the Sergeant has been sacrificed") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dusk Legion Sergeant")
                .withCardOnBattlefield(1, "Vampire Nighthawk")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInHand(1, "Lightning Bolt")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Dusk Legion Sergeant")!!
            val ability = cardRegistry.getCard("Dusk Legion Sergeant")!!.script.activatedAbilities[0]
            game.execute(ActivateAbility(game.player1Id, source, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Vampire Nighthawk")!!).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Dusk Legion Sergeant") shouldBe true
            game.state.projectedState.getPower(game.findPermanent("Vampire Nighthawk")!!) shouldBe 1
        }
    }
}
