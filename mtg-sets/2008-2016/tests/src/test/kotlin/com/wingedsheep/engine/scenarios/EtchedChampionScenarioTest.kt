package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Etched Champion (SOM #154) — {3} Artifact Creature — Soldier 2/2.
 *
 *   Metalcraft — This creature has protection from each color as long as you control three or
 *   more artifacts.
 *
 * Five metalcraft-gated `GrantProtection` statics on the source: the gate must switch the
 * protection on with the third artifact (the Champion counting itself) and leave it off below.
 */
class EtchedChampionScenarioTest : ScenarioTestBase() {

    private fun board(otherArtifacts: Int): TestGame {
        var builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Etched Champion")
        repeat(otherArtifacts) { builder = builder.withCardOnBattlefield(1, "Memnite") }
        return builder
            .withCardInHand(2, "Shock")
            .withLandsOnBattlefield(2, "Mountain", 1)
            .withCardInLibrary(1, "Plains")
            .withCardInLibrary(2, "Mountain")
            .withActivePlayer(2)
            .withPriorityPlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
    }

    init {
        test("with metalcraft, a colored spell can't target it") {
            val game = board(otherArtifacts = 2)
            val champion = game.findPermanent("Etched Champion")!!

            game.castSpell(2, "Shock", champion).error shouldNotBe null
            game.findPermanent("Etched Champion") shouldBe champion
        }

        test("without metalcraft, it has no protection") {
            val game = board(otherArtifacts = 1)
            val champion = game.findPermanent("Etched Champion")!!

            game.castSpell(2, "Shock", champion).error shouldBe null
            game.resolveStack()

            game.findPermanent("Etched Champion") shouldBe null
        }
    }
}
