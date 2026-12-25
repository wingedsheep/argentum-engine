package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ArmMountedAnchorScenarioTest : ScenarioTestBase() {

    init {
        test("an empty hand makes equip free and the creature gets menace") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Arm-Mounted Anchor")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Arm-Mounted Anchor")!!
            val ability = cardRegistry.getCard("Arm-Mounted Anchor")!!.script.activatedAbilities.single()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.execute(ActivateAbility(
                game.player1Id, source, ability.id, targets = listOf(ChosenTarget.Permanent(bears))
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.hasKeyword(bears, Keyword.MENACE) shouldBe true
        }
    }
}
