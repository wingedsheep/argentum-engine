package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eoc.cards.MoxiteRefinery
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.DistributedCounterRemoval
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class MoxiteRefineryScenarioTest : ScenarioTestBase() {
    init {
        test("payment can combine counter kinds on one permanent but cannot split across two") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Moxite Refinery")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Plains", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val refinery = game.findPermanent("Moxite Refinery")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state = game.state.updateEntity(bears) {
                it.with(CountersComponent(mapOf(CounterType.TIME to 1, CounterType.STUN to 1)))
            }.updateEntity(refinery) {
                it.with(CountersComponent(mapOf(CounterType.CHARGE to 1)))
            }

            val offer = game.getLegalActions(1).first { (it.action as? ActivateAbility)?.sourceId == refinery }
            offer.maxAffordableX shouldBe 2
            offer.additionalCostInfo?.counterRemovalSingleObject shouldBe true

            val targets = listOf(ChosenTarget.Permanent(refinery))
            fun convert(second: DistributedCounterRemoval) = game.execute(ActivateAbility(
                game.player1Id, refinery, MoxiteRefinery.activatedAbilities.single().id,
                xValue = 2,
                targets = targets,
                chosenModes = listOf(0),
                modeTargetsOrdered = listOf(targets),
                costPayment = AdditionalCostPayment(distributedCounterRemovals = listOf(
                    DistributedCounterRemoval(bears, CounterType.TIME.printed, 1),
                    second
                ))
            ))
            convert(DistributedCounterRemoval(refinery, CounterType.CHARGE.printed, 1)).error shouldNotBe null
            game.state.getEntity(refinery)!!.has<TappedComponent>() shouldBe false
            convert(DistributedCounterRemoval(bears, CounterType.STUN.printed, 1)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bears)!!.get<CountersComponent>()?.getCount(CounterType.STUN) shouldBe 0
            game.state.getEntity(refinery)!!.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 3
        }
    }
}
