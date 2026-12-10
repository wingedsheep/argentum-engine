package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Runes of the Deus (SHM #215) — {4}{R/G} Enchantment — Aura.
 *
 *   Enchant creature
 *   As long as enchanted creature is red, it gets +1/+1 and has double strike.
 *   As long as enchanted creature is green, it gets +1/+1 and has trample.
 *
 * Pins each colour clause on its own and that an off-colour creature gets nothing.
 */
class RunesOfTheDeusScenarioTest : ScenarioTestBase() {

    private fun TestGame.finishCombatDamage() {
        passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
        resolveStack()
        if (state.pendingDecision != null) {
            submitDefaultCombatDamage()
            resolveStack()
        }
    }

    private fun enchanted(host: String, blocker: String = "Savannah Lions"): TestGame = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, host, summoningSickness = false)
        .withCardAttachedTo(1, "Runes of the Deus", host)
        .withCardOnBattlefield(2, blocker)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("a red creature gets +1/+1 and double strike, dealing its damage twice") {
            // Hill Giant: 3/3 red.
            val game = enchanted("Hill Giant")
            val giant = game.findPermanent("Hill Giant")!!
            val projected = game.state.projectedState
            projected.getPower(giant) shouldBe 4
            projected.getToughness(giant) shouldBe 4
            projected.hasKeyword(giant, Keyword.DOUBLE_STRIKE) shouldBe true
            projected.hasKeyword(giant, Keyword.TRAMPLE) shouldBe false

            val theirLife = game.getLifeTotal(2)
            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(emptyMap()).error shouldBe null
            game.finishCombatDamage()

            game.getLifeTotal(2) shouldBe theirLife - 8
        }

        test("a green creature gets +1/+1 and trample, assigning excess damage to the player") {
            // Grizzly Bears: 2/2 green, becomes 3/3 trample; Savannah Lions (1/1 test stub) blocks.
            val game = enchanted("Grizzly Bears")
            val bears = game.findPermanent("Grizzly Bears")!!
            val projected = game.state.projectedState
            projected.getPower(bears) shouldBe 3
            projected.getToughness(bears) shouldBe 3
            projected.hasKeyword(bears, Keyword.TRAMPLE) shouldBe true
            projected.hasKeyword(bears, Keyword.DOUBLE_STRIKE) shouldBe false

            val theirLife = game.getLifeTotal(2)
            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Savannah Lions" to listOf("Grizzly Bears"))).error shouldBe null
            game.finishCombatDamage()

            game.getLifeTotal(2) shouldBe theirLife - 2
            game.findPermanent("Savannah Lions") shouldBe null
        }

        test("a creature that is neither red nor green gets nothing") {
            // Savannah Lions (test stub): 1/1 white.
            val game = enchanted("Savannah Lions", blocker = "Grizzly Bears")
            val lions = game.findPermanent("Savannah Lions")!!
            val projected = game.state.projectedState
            projected.getPower(lions) shouldBe 1
            projected.getToughness(lions) shouldBe 1
            projected.hasKeyword(lions, Keyword.DOUBLE_STRIKE) shouldBe false
            projected.hasKeyword(lions, Keyword.TRAMPLE) shouldBe false
        }

        test("a red and green creature gets both bonuses") {
            // Burning-Tree Emissary: 2/2 red-and-green.
            val game = enchanted("Burning-Tree Emissary")
            val emissary = game.findPermanent("Burning-Tree Emissary")!!
            val projected = game.state.projectedState
            projected.getPower(emissary) shouldBe 4
            projected.getToughness(emissary) shouldBe 4
            projected.hasKeyword(emissary, Keyword.DOUBLE_STRIKE) shouldBe true
            projected.hasKeyword(emissary, Keyword.TRAMPLE) shouldBe true
        }
    }
}
