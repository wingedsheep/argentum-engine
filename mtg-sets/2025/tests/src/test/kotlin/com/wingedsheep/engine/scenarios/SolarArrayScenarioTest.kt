package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eoc.cards.SolarArray
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SolarArrayScenarioTest : ScenarioTestBase() {
    init {
        test("only the next artifact spell gains sunburst, using all colors spent on it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Solar Array")
                .withCardInHand(1, "Gold Myr")
                .withCardInHand(1, "Bonesplitter")
                .withLandsOnBattlefield(1, "Forest", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Solar Array")!!,
                SolarArray.activatedAbilities.single().id, manaColorChoice = Color.WHITE
            )).error shouldBe null
            for (card in listOf("Gold Myr", "Bonesplitter")) {
                game.castSpell(1, card).error shouldBe null
                if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
                game.resolveStack()
            }
            val myr = game.findPermanent("Gold Myr")!!
            game.state.projectedState.getPower(myr) shouldBe 3
            val equipment = game.findPermanent("Bonesplitter")!!
            (game.state.getEntity(equipment)!!.get<CountersComponent>()?.getCount(CounterType.CHARGE) ?: 0) shouldBe 0
        }
    }
}
