package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Flame Jab (EVE #53) — {R} Sorcery: 1 damage to any target. Retrace: cast it from the graveyard by
 * discarding a land card in addition to its other costs; it goes back to the graveyard afterwards.
 */
class FlameJabScenarioTest : ScenarioTestBase() {
    init {
        test("retraced by discarding a land card, deals 1 damage and returns to the graveyard") {
            val game = scenario().withPlayers("P1", "P2")
                .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInGraveyard(1, "Flame Jab")
                .withCardInHand(1, "Mountain")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val jab = game.findCardsInGraveyard(1, "Flame Jab").single()
            val land = game.findCardsInHand(1, "Mountain").single()

            val cast = game.getLegalActions(1).single { (it.action as? CastSpell)?.cardId == jab }
            cast.additionalCostInfo shouldNotBe null
            game.execute(
                (cast.action as CastSpell).copy(
                    targets = listOf(ChosenTarget.Player(game.player2Id)),
                    additionalCostPayment = AdditionalCostPayment(discardedCards = listOf(land))
                )
            ).error shouldBe null
            game.isInGraveyard(1, "Mountain") shouldBe true
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 19
            game.isInGraveyard(1, "Flame Jab") shouldBe true
        }

        test("a nonland card can't pay retrace, so there is no graveyard cast") {
            val game = scenario().withPlayers("P1", "P2")
                .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInGraveyard(1, "Flame Jab")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            val jab = game.findCardsInGraveyard(1, "Flame Jab").single()
            val bears = game.findCardsInHand(1, "Grizzly Bears").single()

            game.getLegalActions(1).filter { it.isAffordable && (it.action as? CastSpell)?.cardId == jab }.size shouldBe 0
            game.execute(
                CastSpell(
                    game.player1Id, jab,
                    targets = listOf(ChosenTarget.Player(game.player2Id)),
                    additionalCostPayment = AdditionalCostPayment(discardedCards = listOf(bears))
                )
            ).error shouldNotBe null
            game.isInHand(1, "Grizzly Bears") shouldBe true
        }
    }
}
