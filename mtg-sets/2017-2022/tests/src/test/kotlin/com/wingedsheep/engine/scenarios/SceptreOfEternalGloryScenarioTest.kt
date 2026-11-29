package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.`40k`.cards.SceptreOfEternalGlory
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Sceptre of Eternal Glory (40K #166) — "{T}: Add three mana of any one color. Activate only if
 * you control three or more lands with the same name."
 *
 * Pins that the restriction counts the largest group of *same-named* lands — three lands with
 * different names don't unlock it, three Swamps do.
 */
class SceptreOfEternalGloryScenarioTest : ScenarioTestBase() {

    private val threeManaAbility = SceptreOfEternalGlory.activatedAbilities[1].id

    private fun board(vararg lands: Pair<String, Int>): TestGame {
        var b = scenario()
            .withPlayers("Alice", "Bob")
            .withCardOnBattlefield(1, "Sceptre of Eternal Glory")
        lands.forEach { (name, n) -> b = b.withLandsOnBattlefield(1, name, n) }
        return b.withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
    }

    private fun TestGame.activateThree() = execute(
        ActivateAbility(
            playerId = player1Id,
            sourceId = findPermanent("Sceptre of Eternal Glory")!!,
            abilityId = threeManaAbility,
            manaColorChoice = Color.BLACK,
        )
    )

    init {
        context("Sceptre of Eternal Glory") {
            test("three Swamps unlock three mana of one color") {
                val game = board("Swamp" to 3)
                game.activateThree().error shouldBe null
                game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>()?.black shouldBe 3
            }

            test("three differently named lands don't") {
                val game = board("Swamp" to 2, "Mountain" to 1, "Forest" to 1)
                game.activateThree().error shouldNotBe null
                game.state.getEntity(game.player1Id)?.get<ManaPoolComponent>()?.black shouldBe 0
            }
        }
    }
}
