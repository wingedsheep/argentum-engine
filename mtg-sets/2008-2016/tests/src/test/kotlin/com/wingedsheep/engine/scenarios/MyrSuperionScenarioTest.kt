package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Myr Superion (NPH #146) — {2} Artifact Creature — Myr 5/6.
 *
 *   Spend only mana produced by creatures to cast this spell.
 *
 * Alloy Myr is an artifact creature, so its mana counts; Forests never do.
 */
class MyrSuperionScenarioTest : ScenarioTestBase() {
    init {
        fun board(vararg mana: String) = scenario()
            .withPlayers("Player1", "Player2")
            .apply { mana.forEach { withCardOnBattlefield(1, it) } }
            .withCardInHand(1, "Myr Superion")
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        context("Myr Superion") {
            test("Llanowar Elves and Alloy Myr pay for it; the Forests stay untapped") {
                val game = board("Llanowar Elves", "Alloy Myr", "Forest", "Forest")
                game.castSpell(1, "Myr Superion").error shouldBe null
                game.resolveStack()
                game.isOnBattlefield("Myr Superion") shouldBe true
                game.findPermanents("Forest").forEach {
                    game.state.getEntity(it)?.has<TappedComponent>() shouldBe false
                }
            }

            test("lands can't pay for it, however many") {
                val game = board("Llanowar Elves", "Forest", "Forest", "Forest")
                game.castSpell(1, "Myr Superion").error shouldNotBe null
                game.isOnBattlefield("Myr Superion") shouldBe false
            }
        }
    }
}
