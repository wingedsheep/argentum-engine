package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Steel of the Godhead (SHM #150) — {2}{W/U} Enchantment — Aura.
 *
 *   Enchant creature
 *   As long as enchanted creature is white, it gets +1/+1 and has lifelink.
 *   As long as enchanted creature is blue, it gets +1/+1 and can't be blocked.
 *
 * Pins each colour clause on its own and that an off-colour creature gets nothing.
 */
class SteelOfTheGodheadScenarioTest : ScenarioTestBase() {

    private fun TestGame.finishCombatDamage() {
        passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
        resolveStack()
        if (state.pendingDecision != null) {
            submitDefaultCombatDamage()
            resolveStack()
        }
    }

    private fun enchanted(host: String): TestGame = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, host, summoningSickness = false)
        .withCardAttachedTo(1, "Steel of the Godhead", host)
        .withCardOnBattlefield(2, "Hill Giant")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        test("a white creature gets +1/+1 and lifelink, but can still be blocked") {
            // Savannah Lions (test stub): 1/1 white.
            val game = enchanted("Savannah Lions")
            val lions = game.findPermanent("Savannah Lions")!!
            val projected = game.state.projectedState
            projected.getPower(lions) shouldBe 2
            projected.getToughness(lions) shouldBe 2
            projected.hasKeyword(lions, Keyword.LIFELINK) shouldBe true

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Savannah Lions" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            withClue("the white clause grants no evasion") {
                game.declareBlockers(mapOf("Hill Giant" to listOf("Savannah Lions"))).error shouldBe null
            }
        }

        test("lifelink: the white creature's combat damage gains its controller life") {
            val game = enchanted("Savannah Lions")
            val myLife = game.getLifeTotal(1)
            val theirLife = game.getLifeTotal(2)

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Savannah Lions" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(emptyMap()).error shouldBe null
            game.finishCombatDamage()

            game.getLifeTotal(2) shouldBe theirLife - 2
            game.getLifeTotal(1) shouldBe myLife + 2
        }

        test("a blue creature gets +1/+1 and can't be blocked, without lifelink") {
            // Coral Merfolk: 2/1 blue.
            val game = enchanted("Coral Merfolk")
            val merfolk = game.findPermanent("Coral Merfolk")!!
            val projected = game.state.projectedState
            projected.getPower(merfolk) shouldBe 3
            projected.getToughness(merfolk) shouldBe 2
            projected.hasKeyword(merfolk, Keyword.LIFELINK) shouldBe false

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Coral Merfolk" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Coral Merfolk"))).error shouldNotBe null
        }

        test("a creature that is neither white nor blue gets nothing") {
            val game = enchanted("Grizzly Bears")
            val bears = game.findPermanent("Grizzly Bears")!!
            val projected = game.state.projectedState
            projected.getPower(bears) shouldBe 2
            projected.getToughness(bears) shouldBe 2
            projected.hasKeyword(bears, Keyword.LIFELINK) shouldBe false

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null
        }

        test("a white and blue creature gets both bonuses") {
            // Judge's Familiar: 1/1 white-and-blue flier.
            val game = enchanted("Judge's Familiar")
            val familiar = game.findPermanent("Judge's Familiar")!!
            val projected = game.state.projectedState
            projected.getPower(familiar) shouldBe 3
            projected.getToughness(familiar) shouldBe 3
            projected.hasKeyword(familiar, Keyword.LIFELINK) shouldBe true
        }
    }
}
