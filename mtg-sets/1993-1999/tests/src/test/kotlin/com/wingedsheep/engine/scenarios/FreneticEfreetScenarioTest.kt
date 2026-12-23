package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

class FreneticEfreetScenarioTest : ScenarioTestBase() {
    init {
        test("once a won flip phases it out, a later lost flip can't sacrifice it") {
            var phasedOut = 0
            // Enough seeds that both results of the second flip follow a won first flip.
            for (seed in 1L..24L) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Frenetic Efreet")
                    .withRngSeed(seed)
                    .build()
                val efreet = game.findPermanent("Frenetic Efreet")!!
                val ability = cardRegistry.getCard("Frenetic Efreet")!!.script.activatedAbilities.single().id
                repeat(2) { game.execute(ActivateAbility(game.player1Id, efreet, ability)).error shouldBe null }
                repeat(2) { game.passPriority().error shouldBe null }
                if (game.state.getEntity(efreet)!!.get<PhasedOutComponent>() == null) continue
                phasedOut++
                game.resolveStack()
                game.state.getZone(ZoneKey(game.player1Id, Zone.BATTLEFIELD)) shouldContain efreet
            }
            phasedOut shouldBeGreaterThan 4
        }
    }
}
