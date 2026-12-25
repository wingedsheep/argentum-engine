package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ArterialAlchemyScenarioTest : ScenarioTestBase() {
    init {
        test("a Blood token becomes Equipment and gives the equipped creature two power") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Arterial Alchemy")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .build()
            game.castSpell(1, "Arterial Alchemy").error shouldBe null
            game.resolveStack()

            val blood = game.findPermanent("Blood")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasSubtype(blood, "Equipment") shouldBe true
            val equip = game.getLegalActions(1).single {
                (it.action as? ActivateAbility)?.sourceId == blood && it.description.startsWith("Equip")
            }
            equip.manaCostString shouldBe "{2}"
            game.execute((equip.action as ActivateAbility).copy(targets = listOf(ChosenTarget.Permanent(bears)))).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.getToughness(bears) shouldBe 2
        }
    }
}
