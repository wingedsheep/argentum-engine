package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SinUnendingCataclysmScenarioTest : ScenarioTestBase() {
    init {
        test("Choose multiple permanents and double only the counters actually removed") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Sin, Unending Cataclysm")
                .withLandsOnBattlefield(1, "Forest", 6)
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Ornithopter")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            val thopter = game.findPermanent("Ornithopter")!!
            for (id in listOf(bear, giant, thopter)) {
                game.state = game.state.updateEntity(id) {
                    it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 2, CounterType.STUN to 1)))
                }
            }
            game.castSpell(1, "Sin, Unending Cataclysm").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bear, thopter)).error shouldBe null
            game.resolveStack()
            val projected = game.state.projectedState
            projected.getPower(bear) shouldBe 2
            projected.getPower(giant) shouldBe 5
            projected.getPower(thopter) shouldBe 0
            projected.getPower(game.findPermanent("Sin, Unending Cataclysm")!!) shouldBe 17
        }
    }
}
