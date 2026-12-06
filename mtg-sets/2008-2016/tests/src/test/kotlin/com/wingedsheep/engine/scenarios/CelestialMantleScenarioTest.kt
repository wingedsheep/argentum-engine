package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Celestial Mantle (ZEN #6) — "Enchanted creature gets +3/+3. Whenever enchanted creature deals
 * combat damage to a player, double its controller's life total."
 *
 * "Its controller" is the enchanted creature's controller, not the Aura's (2009-10-01 ruling): the
 * script reads it as `Player.ControllerOf(EffectTarget.DamageSource)`, so an Aura cast on an
 * opponent's creature doubles that opponent's life.
 */
class CelestialMantleScenarioTest : ScenarioTestBase() {

    init {
        test("enchanted creature hitting the opponent doubles its controller's life total") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Grizzly Bears")     // 2/2, 5/5 with the Mantle
                .withCardAttachedTo(1, "Celestial Mantle", "Grizzly Bears")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            withClue("The +3/+3 Bears dealt 5") {
                game.getLifeTotal(2) shouldBe 15
            }
            withClue("The Bears' controller's life doubled from 20") {
                game.getLifeTotal(1) shouldBe 40
            }
        }

        test("Mantle on an opponent's creature doubles that opponent's life, not the Aura controller's") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Grizzly Bears")     // the opponent's creature
                .withCardAttachedTo(1, "Celestial Mantle", "Grizzly Bears")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Island")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            withClue("The Aura's controller took 5 and was not doubled") {
                game.getLifeTotal(1) shouldBe 15
            }
            withClue("The enchanted creature's controller doubled from 20") {
                game.getLifeTotal(2) shouldBe 40
            }
        }
    }
}
