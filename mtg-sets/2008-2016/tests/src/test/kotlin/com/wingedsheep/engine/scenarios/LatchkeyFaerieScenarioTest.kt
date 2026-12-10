package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Latchkey Faerie (MOR #39, {3}{U}, 3/1 Faerie Rogue).
 *
 *   Flying
 *   Prowl {2}{U}
 *   When this creature enters, if its prowl cost was paid, draw a card.
 */
class LatchkeyFaerieScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Latchkey Faerie")
        .withCardOnBattlefield(1, "Prickly Boggart")
        .withLandsOnBattlefield(1, "Island", 4)
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun ScenarioTestBase.TestGame.prowlOffer() =
        getLegalActions(1).firstOrNull { it.actionType == "CastWithProwl" }

    private fun ScenarioTestBase.TestGame.goblinRogueConnects() {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Prickly Boggart" to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        declareNoBlockers().error shouldBe null
        passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
        getLifeTotal(2) shouldBe 19
    }

    init {
        test("no prowl before a Faerie or Rogue has dealt combat damage") {
            val game = board()
            game.prowlOffer() shouldBe null
        }

        test("prowled for {2}{U} after Prickly Boggart connects, it draws a card") {
            val game = board()
            game.goblinRogueConnects()
            game.prowlOffer() shouldNotBe null
            val handBefore = game.handSize(1)

            game.execute(
                CastSpell(
                    game.player1Id, game.findCardsInHand(1, "Latchkey Faerie").first(),
                    useAlternativeCost = true, alternativeCostType = AlternativeCostType.PROWL,
                )
            ).error shouldBe null
            game.resolveStack()

            game.findPermanent("Latchkey Faerie") shouldNotBe null
            game.handSize(1) shouldBe handBefore // the Faerie left, the drawn card arrived
        }

        test("cast for its mana cost, it draws nothing") {
            val game = board()
            game.goblinRogueConnects()
            val handBefore = game.handSize(1)
            game.castSpell(1, "Latchkey Faerie").error shouldBe null
            game.resolveStack()

            game.findPermanent("Latchkey Faerie") shouldNotBe null
            game.handSize(1) shouldBe handBefore - 1
        }
    }
}
