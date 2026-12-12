package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AndurilFlameOfTheWestScenarioTest : ScenarioTestBase() {
    init {
        val sword = "Andúril, Flame of the West"
        for ((attacker, legendary) in listOf("Grizzly Bears" to false, "Isamaru, Hound of Konda" to true)) {
            test("after Andúril leaves, the Spirits check whether $attacker is legendary") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, attacker, summoningSickness = false)
                    .withCardAttachedTo(1, sword, attacker)
                    .withCardInHand(1, "Disenchant")
                    .withLandsOnBattlefield(1, "Plains", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf(attacker to 2)).error shouldBe null
                game.castSpell(1, "Disenchant", game.findPermanent(sword)!!).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield(sword) shouldBe false
                val spirits = game.state.getBattlefield().filter { game.state.projectedState.hasSubtype(it, "Spirit") }
                spirits.size shouldBe 2
                for (spirit in spirits) {
                    game.state.getEntity(spirit)?.has<TappedComponent>() shouldBe true
                    game.state.getEntity(spirit)?.has<AttackingComponent>() shouldBe legendary
                }
            }
        }
    }
}
