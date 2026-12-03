package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.som.cards.VedalkenCertarch
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Vedalken Certarch (SOM #52) — {U} Creature — Vedalken Wizard 1/1.
 *
 *   Metalcraft — {T}: Tap target artifact, creature, or land. Activate only if you control three
 *   or more artifacts.
 */
class VedalkenCertarchScenarioTest : ScenarioTestBase() {

    private fun TestGame.activateOn(targetName: String) = execute(
        ActivateAbility(
            playerId = player1Id,
            sourceId = findPermanent("Vedalken Certarch")!!,
            abilityId = VedalkenCertarch.activatedAbilities.single().id,
            targets = listOf(entityIdToChosenTarget(state, findPermanent(targetName)!!))
        )
    )

    init {
        context("Vedalken Certarch") {
            test("with metalcraft it taps a target land") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Vedalken Certarch")
                    .withCardOnBattlefield(1, "Darksteel Axe")
                    .withCardOnBattlefield(1, "Memnite")
                    .withCardOnBattlefield(1, "Myr Sire")
                    .withCardOnBattlefield(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.activateOn("Forest").error shouldBe null
                game.resolveStack()

                game.state.getEntity(game.findPermanent("Forest")!!)!!.has<TappedComponent>() shouldBe true
            }

            test("with only two artifacts it can't be activated") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Vedalken Certarch")
                    .withCardOnBattlefield(1, "Darksteel Axe")
                    .withCardOnBattlefield(1, "Memnite")
                    .withCardOnBattlefield(2, "Forest")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.activateOn("Forest").error shouldNotBe null
                game.state.getEntity(game.findPermanent("Forest")!!)!!.has<TappedComponent>() shouldBe false
            }
        }
    }
}
