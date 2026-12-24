package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SkullbriarTheWalkingGraveScenarioTest : ScenarioTestBase() {
    init {
        val skullbriar = "Skullbriar, the Walking Grave"

        listOf(false, true).forEach { jailer ->
            test("counters persist through death and depend on abilities in the graveyard (Yixlid Jailer = $jailer)") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, skullbriar)
                    .withCardOnBattlefield(2, if (jailer) "Yixlid Jailer" else "Grizzly Bears")
                    .withCardInHand(1, "Battlegrowth")
                    .withCardInHand(1, "Lightning Bolt")
                    .withCardInHand(1, "Unearth")
                    .withCardInHand(1, "Unsummon")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withLandsOnBattlefield(1, "Swamp", 1)
                    .withLandsOnBattlefield(1, "Island", 1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val id = game.findPermanent(skullbriar)!!
                fun counters() = game.state.getEntity(id)?.get<CountersComponent>()
                    ?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

                game.castSpell(1, "Battlegrowth", id).error shouldBe null
                game.resolveStack()
                game.castSpell(1, "Lightning Bolt", id).error shouldBe null
                game.resolveStack()
                game.findPermanent(skullbriar) shouldBe null
                counters() shouldBe 1

                game.castSpellTargetingGraveyardCard(1, "Unearth", 1, skullbriar).error shouldBe null
                game.resolveStack()
                game.state.projectedState.getPower(id) shouldBe (if (jailer) 1 else 2)
                game.castSpell(1, "Unsummon", id).error shouldBe null
                game.resolveStack()
                counters() shouldBe 0
            }
        }
    }
}
