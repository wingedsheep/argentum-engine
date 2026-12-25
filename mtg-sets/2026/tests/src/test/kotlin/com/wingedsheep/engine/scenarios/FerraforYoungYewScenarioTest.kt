package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class FerraforYoungYewScenarioTest : ScenarioTestBase() {

    init {
        test("doubles every kind on a creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Ferrafor, Young Yew")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val subject = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(subject) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1, CounterType.CHARGE to 2)))
            }
            val source = game.findPermanent("Ferrafor, Young Yew")!!
            val ability = cardRegistry.getCard("Ferrafor, Young Yew")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(game.player1Id, source, ability.id, listOf(ChosenTarget.Permanent(subject)))).error shouldBe null
            game.resolveStack()
            val counters = game.state.getEntity(subject)!!.get<CountersComponent>()!!
            counters.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 2
            counters.getCount(CounterType.CHARGE) shouldBe 4
        }

        test("creates Saprolings for all kinds on the targeted player’s creatures") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Ferrafor, Young Yew")
                .withLandsOnBattlefield(1, "Forest", 7)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val subject = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(subject) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1, CounterType.CHARGE to 2)))
            }
            game.castSpell(1, "Ferrafor, Young Yew").error shouldBe null
            if (game.state.pendingDecision is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.findPermanents("Saproling Token").size shouldBe 3
        }
    }
}
