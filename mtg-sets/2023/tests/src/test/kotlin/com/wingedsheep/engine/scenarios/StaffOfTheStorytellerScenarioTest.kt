package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class StaffOfTheStorytellerScenarioTest : ScenarioTestBase() {

    init {
        test("one story counter per creation even when two tokens enter together") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Staff of the Storyteller")
                .withCardInHand(1, "Raise the Alarm")
                .withLandsOnBattlefield(1, "Plains", 5)
                .apply { repeat(10) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Staff of the Storyteller").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val staff = game.findPermanent("Staff of the Storyteller")!!
            fun stories() = game.state.getEntity(staff)?.get<CountersComponent>()?.getCount(CounterType.STORY)
            stories() shouldBe 1
            game.castSpell(1, "Raise the Alarm").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            stories() shouldBe 2

            val ability = cardRegistry.getCard("Staff of the Storyteller")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, staff, ability.id)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            stories() shouldBe 1
            game.handSize(1) shouldBe 1
        }
    }
}
