package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import io.kotest.matchers.shouldBe

class GristTheHungerTideScenarioTest : ScenarioTestBase() {

    init {
        test("the Insect characteristics end as the spell becomes a planeswalker") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Grist, the Hunger Tide")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val grist = game.findCardsInHand(1, "Grist, the Hunger Tide").single()
            val inHand = game.state.getEntity(grist)!!.get<CardComponent>()!!
            inHand.typeLine.isCreature shouldBe true
            inHand.typeLine.hasSubtype(Subtype("Insect")) shouldBe true
            inHand.baseStats!!.basePower shouldBe 1
            game.castSpell(1, "Grist, the Hunger Tide").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val permanent = game.findPermanent("Grist, the Hunger Tide")!!
            game.state.projectedState.isPlaneswalker(permanent) shouldBe true
            game.state.projectedState.isCreature(permanent) shouldBe false
            game.state.getEntity(permanent)!!.get<CountersComponent>()!!.getCount(CounterType.LOYALTY) shouldBe 3
        }
    }
}
