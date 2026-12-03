package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Viridian Claw (MBS #143) — {2} Artifact — Equipment.
 *
 * "Equipped creature gets +1/+0 and has first strike. Equip {1}"
 */
class ViridianClawScenarioTest : ScenarioTestBase() {
    init {
        test("equip {1} makes the creature 3/2 with first strike") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Viridian Claw")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val claw = game.findPermanent("Viridian Claw")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val equipId = cardRegistry.getCard("Viridian Claw")!!.script.activatedAbilities.single().id

            val equip = game.execute(
                ActivateAbility(game.player1Id, claw, equipId, targets = listOf(ChosenTarget.Permanent(bears)))
            )
            withClue("equip should activate: ${equip.error}") { equip.error shouldBe null }
            game.resolveStack()

            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getToughness(bears) shouldBe 2
            game.state.projectedState.hasKeyword(bears, Keyword.FIRST_STRIKE) shouldBe true
        }
    }
}
