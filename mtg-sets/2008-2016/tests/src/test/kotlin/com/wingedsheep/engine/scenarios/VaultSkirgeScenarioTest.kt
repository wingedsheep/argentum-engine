package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Vault Skirge (NPH #76) — {1}{B/P} Artifact Creature — Phyrexian Imp, 1/1.
 *
 *   ({B/P} can be paid with either {B} or 2 life.)
 *   Flying
 *   Lifelink (Damage dealt by this creature also causes you to gain that much life.)
 */
class VaultSkirgeScenarioTest : ScenarioTestBase() {
    init {
        context("Vault Skirge") {
            test("casts for its mana cost as a 1/1 with flying, lifelink") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Vault Skirge")
                    .withLandsOnBattlefield(1, "Swamp", 2)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Vault Skirge")
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()

                val creature = game.findPermanent("Vault Skirge")!!
                val projected = game.state.projectedState
                projected.getPower(creature) shouldBe 1
                projected.getToughness(creature) shouldBe 1
                projected.hasKeyword(creature, Keyword.FLYING) shouldBe true
                projected.hasKeyword(creature, Keyword.LIFELINK) shouldBe true
            }
        }
    }
}
