package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Morsel Theft (MOR #68, {2}{B}{B}, Kindred Sorcery — Rogue).
 *
 *   Prowl {1}{B}
 *   Target player loses 3 life and you gain 3 life. If this spell's prowl cost was paid, draw a card.
 */
class MorselTheftScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Morsel Theft")
        .withCardOnBattlefield(1, "Prickly Boggart")
        .withLandsOnBattlefield(1, "Swamp", 4)
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Swamp")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun ScenarioTestBase.TestGame.rogueConnects() {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Prickly Boggart" to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        declareNoBlockers().error shouldBe null
        passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
        getLifeTotal(2) shouldBe 19
    }

    init {
        test("a Kindred Rogue spell: prowled after a Rogue connects, it drains 3 and draws a card") {
            val game = board()
            game.getLegalActions(1).firstOrNull { it.actionType == "CastWithProwl" } shouldBe null
            game.rogueConnects()
            game.getLegalActions(1).firstOrNull { it.actionType == "CastWithProwl" } shouldNotBe null
            val handBefore = game.handSize(1)

            game.execute(
                CastSpell(
                    game.player1Id, game.findCardsInHand(1, "Morsel Theft").first(),
                    targets = listOf(com.wingedsheep.engine.state.components.stack.ChosenTarget.Player(game.player2Id)),
                    useAlternativeCost = true, alternativeCostType = AlternativeCostType.PROWL,
                )
            ).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 16
            game.getLifeTotal(1) shouldBe 23
            game.handSize(1) shouldBe handBefore // Morsel Theft left, the drawn card arrived
        }

        test("cast for its mana cost, it drains without drawing") {
            val game = board()
            game.rogueConnects()
            val handBefore = game.handSize(1)
            game.castSpellTargetingPlayer(1, "Morsel Theft", 2).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 16
            game.getLifeTotal(1) shouldBe 23
            game.handSize(1) shouldBe handBefore - 1
        }
    }
}
