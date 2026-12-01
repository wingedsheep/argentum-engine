package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Vital Splicer (NPH #126) — {3}{G} Creature — Phyrexian Human Artificer, 1/1.
 *
 *   When this creature enters, create a 3/3 colorless Phyrexian Golem artifact creature token.
 *   {1}: Regenerate target Golem you control.
 */
class VitalSplicerScenarioTest : ScenarioTestBase() {
    init {
        context("Vital Splicer") {
            test("creates a 3/3 Golem and {1} regenerates it through lethal damage") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Vital Splicer")
                    .withCardInHand(1, "Lightning Bolt")
                    .withLandsOnBattlefield(1, "Forest", 5)
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Vital Splicer").error shouldBe null
                game.resolveStack()
                val golem = game.findPermanents("Phyrexian Golem Token").single()

                val splicer = game.findPermanent("Vital Splicer")!!
                val abilityId = cardRegistry.getCard("Vital Splicer")!!.activatedAbilities.single().id
                val result = game.execute(
                    ActivateAbility(game.player1Id, splicer, abilityId, targets = listOf(ChosenTarget.Permanent(golem)))
                )
                withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
                if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
                game.resolveStack()

                game.castSpell(1, "Lightning Bolt", golem).error shouldBe null
                game.resolveStack()

                withClue("regenerated instead of destroyed, and tapped") {
                    game.findPermanents("Phyrexian Golem Token").single() shouldBe golem
                    game.state.getEntity(golem)?.has<TappedComponent>() shouldBe true
                }
            }

            test("can't regenerate a non-Golem") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Vital Splicer")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withActivePlayer(1)
                    .withPriorityPlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val splicer = game.findPermanent("Vital Splicer")!!
                val bears = game.findPermanent("Grizzly Bears")!!
                val abilityId = cardRegistry.getCard("Vital Splicer")!!.activatedAbilities.single().id
                val result = game.execute(
                    ActivateAbility(game.player1Id, splicer, abilityId, targets = listOf(ChosenTarget.Permanent(bears)))
                )
                (result.error != null) shouldBe true
            }
        }
    }
}
