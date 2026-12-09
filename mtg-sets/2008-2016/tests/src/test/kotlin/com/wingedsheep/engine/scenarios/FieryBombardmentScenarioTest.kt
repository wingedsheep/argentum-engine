package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Fiery Bombardment (EVE #52) — {1}{R} Enchantment.
 *
 *   Chroma — {2}, Sacrifice a creature: This enchantment deals damage to any target equal to the
 *   number of red mana symbols in the sacrificed creature's mana cost.
 */
class FieryBombardmentScenarioTest : ScenarioTestBase() {

    init {
        fun sacrificeAndHitOpponent(creature: String): Int {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Fiery Bombardment")
                .withCardOnBattlefield(1, creature)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bombardment = game.findPermanent("Fiery Bombardment")!!
            val sacrificed = game.findPermanent(creature)!!
            val abilityId = cardRegistry.requireCard("Fiery Bombardment").activatedAbilities.single().id

            val result = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = bombardment,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Player(game.player2Id)),
                    costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(sacrificed)),
                )
            )
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.isInGraveyard(1, creature) shouldBe true
            return 20 - game.getLifeTotal(2)
        }

        test("sacrificing a {2}{R}{R} creature deals 2 damage") {
            sacrificeAndHitOpponent("Gorehorn Minotaurs") shouldBe 2
        }

        test("hybrid red pips count: a {R/G}{R/G}{R/G} creature deals 3 damage") {
            sacrificeAndHitOpponent("Boggart Ram-Gang") shouldBe 3
        }

        test("a creature with no red pips deals 0 damage") {
            sacrificeAndHitOpponent("Grizzly Bears") shouldBe 0
        }
    }
}
