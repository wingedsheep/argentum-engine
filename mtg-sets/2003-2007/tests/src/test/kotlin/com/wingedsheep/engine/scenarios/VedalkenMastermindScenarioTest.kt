package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.`5dn`.cards.VedalkenMastermind
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Scenario tests for Vedalken Mastermind (Fifth Dawn #40).
 *
 * Oracle: "{U}, {T}: Return target permanent you control to its owner's hand."
 */
class VedalkenMastermindScenarioTest : ScenarioTestBase() {

    private val abilityId = VedalkenMastermind.activatedAbilities.first().id

    init {
        context("Vedalken Mastermind — {U}, {T}: return target permanent you control to hand") {

            fun setup(): TestGame = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Vedalken Mastermind")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            test("returns a permanent its controller controls to hand") {
                val game = setup()

                game.activate(game.findPermanent("Grizzly Bears")!!).error shouldBe null
                game.autoPayIfAsked()
                game.resolveStack()

                game.isOnBattlefield("Grizzly Bears") shouldBe false
                game.isInHand(1, "Grizzly Bears") shouldBe true
            }

            test("an opponent's permanent is not a legal target") {
                val game = setup()

                withClue("only permanents you control can be targeted") {
                    game.activate(game.findPermanent("Hill Giant")!!).error shouldNotBe null
                }
            }
        }
    }

    private fun TestGame.activate(target: EntityId) = execute(
        ActivateAbility(
            playerId = player1Id,
            sourceId = findPermanent("Vedalken Mastermind")!!,
            abilityId = abilityId,
            targets = listOf(ChosenTarget.Permanent(target))
        )
    )

    private fun TestGame.autoPayIfAsked() {
        while (getPendingDecision() is SelectManaSourcesDecision) {
            submitManaSourcesAutoPay()
        }
    }
}
