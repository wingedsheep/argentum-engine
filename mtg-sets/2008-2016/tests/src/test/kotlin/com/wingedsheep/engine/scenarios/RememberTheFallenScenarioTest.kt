package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Remember the Fallen (NPH #21) — {2}{W} Sorcery.
 *
 *   Choose one or both —
 *   • Return target creature card from your graveyard to your hand.
 *   • Return target artifact card from your graveyard to your hand.
 */
class RememberTheFallenScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("P1", "P2")
        .withCardInHand(1, "Remember the Fallen")
        .withLandsOnBattlefield(1, "Plains", 3)
        .withCardInGraveyard(1, "Grizzly Bears")
        .withCardInGraveyard(1, "Darksteel Relic")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.cast(modes: List<Int>, modeTargets: List<List<ChosenTarget>>) = execute(
        CastSpell(
            playerId = player1Id,
            cardId = findCardsInHand(1, "Remember the Fallen").single(),
            targets = modeTargets.flatten(),
            chosenModes = modes,
            modeTargetsOrdered = modeTargets,
        )
    )

    init {
        test("choosing both returns a creature card and an artifact card") {
            val game = board()
            val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            val relic = game.findCardsInGraveyard(1, "Darksteel Relic").single()

            game.cast(
                modes = listOf(0, 1),
                modeTargets = listOf(
                    listOf(ChosenTarget.Card(bears, game.player1Id, Zone.GRAVEYARD)),
                    listOf(ChosenTarget.Card(relic, game.player1Id, Zone.GRAVEYARD)),
                ),
            ).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInHand(1, "Darksteel Relic") shouldBe true
        }

        test("the artifact mode can't take a non-artifact creature card") {
            val game = board()
            val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()

            withClue("Grizzly Bears is not an artifact card") {
                game.cast(
                    modes = listOf(1),
                    modeTargets = listOf(listOf(ChosenTarget.Card(bears, game.player1Id, Zone.GRAVEYARD))),
                ).error shouldNotBe null
            }
        }
    }
}
