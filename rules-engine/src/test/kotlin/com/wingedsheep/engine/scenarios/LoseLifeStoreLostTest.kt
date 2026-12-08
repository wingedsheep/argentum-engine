package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ModifyLifeLoss
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

/**
 * `LoseLife(storeLostAs = …)`: the total life *actually* lost by every losing player is published
 * as a pipeline number a later step of the same resolution reads ("for each 1 life lost this way").
 */
class LoseLifeStoreLostTest : ScenarioTestBase() {
    /** Each player loses 2 life; you gain life equal to the life lost this way. */
    private val probe = card("Store Lost Probe") {
        manaCost = "{0}"; typeLine = "Instant"
        spell {
            effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.Each), storeLostAs = "lost") then
                Effects.GainLife(DynamicAmounts.storedNumber("lost"), EffectTarget.Controller)
        }
    }
    private val doubleLoss = card("Double Opponent Loss Probe") {
        manaCost = "{0}"; typeLine = "Enchantment"
        replacementEffect(ModifyLifeLoss(multiplier = 2, appliesTo = EventPattern.LifeLossEvent(Player.EachOpponent)))
    }

    private fun castProbe(vararg onBattlefield: String): TestGame {
        val b = scenario().withPlayers()
            .withCardInHand(1, probe.name)
            .withCardInLibrary(1, "Forest").withCardInLibrary(2, "Forest")
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        onBattlefield.forEach { b.withCardOnBattlefield(1, it) }
        val g = b.build()
        g.castSpell(1, probe.name).error shouldBe null
        g.resolveStack()
        return g
    }

    init {
        listOf(probe, doubleLoss).forEach { cardRegistry.register(it) }

        test("the stored amount is the sum of every player's loss") {
            val g = castProbe()
            g.getLifeTotal(2) shouldBe 18
            // 20 - 2 + 4
            g.getLifeTotal(1) shouldBe 22
        }

        test("the stored amount is the life actually lost after replacement") {
            val g = castProbe(doubleLoss.name)
            g.getLifeTotal(2) shouldBe 16
            // You lost 2, the opponent lost a doubled 4: 20 - 2 + 6
            g.getLifeTotal(1) shouldBe 24
        }
    }
}
