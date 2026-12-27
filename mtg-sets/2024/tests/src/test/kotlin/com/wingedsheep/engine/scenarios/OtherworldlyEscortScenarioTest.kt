package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import io.kotest.matchers.shouldBe

class OtherworldlyEscortScenarioTest : ScenarioTestBase() {

    init {
        test("the first death returns a Spirit Detective with four charge counters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Otherworldly Escort")
                .withCardInHand(1, "Wrath of God")
                .withLandsOnBattlefield(1, "Plains", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Wrath of God").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val detective = game.findPermanent("Otherworldly Escort")!!
            game.state.projectedState.hasSubtype(detective, "Spirit") shouldBe true
            game.state.projectedState.hasSubtype(detective, "Human") shouldBe false
            game.state.getEntity(detective)!!.get<CountersComponent>()!!.getCount(CounterType.CHARGE) shouldBe 4
        }

        test("it returns as a Spirit Detective, not as a Human that changes afterwards") {
            fun greeting(subtype: String, counter: CounterType) = card("Greeter of $subtype") {
                manaCost = "{1}"
                typeLine = "Artifact"
                replacementEffect(EntersWithCounters(
                    counterType = counter,
                    count = 1,
                    appliesTo = EventPattern.ZoneChangeEvent(GameObjectFilter.Creature.withSubtype(subtype), to = Zone.BATTLEFIELD)
                ))
            }
            cardRegistry.register(greeting("Spirit", CounterType.PLUS_ONE_PLUS_ONE))
            cardRegistry.register(greeting("Human", CounterType.STUN))
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Otherworldly Escort")
                .withCardOnBattlefield(1, "Greeter of Spirit")
                .withCardOnBattlefield(1, "Greeter of Human")
                .withCardInHand(1, "Wrath of God")
                .withLandsOnBattlefield(1, "Plains", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Wrath of God").error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()

            val counters = game.state.getEntity(game.findPermanent("Otherworldly Escort")!!)!!.get<CountersComponent>()!!
            listOf(CounterType.CHARGE, CounterType.PLUS_ONE_PLUS_ONE, CounterType.STUN).map(counters::getCount) shouldBe listOf(4, 1, 0)
        }
    }
}
