package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DonaldBlakeGuiseOfThorScenarioTest : ScenarioTestBase() {

    init {
        test("power-up replaces the old creature types and retains lifelink") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Donald Blake, Guise of Thor")
                .withLandsOnBattlefield(1, "Plains", 12)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Donald Blake, Guise of Thor")!!
            val ability = cardRegistry.getCard("Donald Blake, Guise of Thor")!!.script.activatedAbilities.single()
            val activate = ActivateAbility(game.player1Id, source, ability.id)
            game.execute(activate).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getSubtypes(source) shouldBe setOf("God", "Warrior", "Hero")
            projected.hasKeyword(source, Keyword.FLYING) shouldBe true
            projected.hasKeyword(source, Keyword.LIFELINK) shouldBe true
            projected.getPower(source) shouldBe 3
            (game.execute(activate).error != null) shouldBe true
        }
    }
}
