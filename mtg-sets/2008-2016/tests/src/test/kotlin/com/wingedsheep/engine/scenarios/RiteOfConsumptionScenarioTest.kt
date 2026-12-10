package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Rite of Consumption (SHM) — As an additional cost, sacrifice a creature. Deals damage equal to the
 * sacrificed creature's power to target player or planeswalker; you gain life equal to the damage
 * dealt this way.
 */
class RiteOfConsumptionScenarioTest : ScenarioTestBase() {
    init {
        test("damage and life gain use the sacrificed creature's last-known (anthem-boosted) power") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Rite of Consumption")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "Glorious Anthem")
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val spell = game.findCardsInHand(1, "Rite of Consumption").single()
            val giant = game.findPermanent("Hill Giant")!!

            val result = game.execute(
                CastSpell(
                    game.player1Id,
                    spell,
                    listOf(ChosenTarget.Player(game.player2Id)),
                    additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(giant)),
                )
            )
            withClue("cast should succeed: ${result.error}") { result.error shouldBe null }
            withClue("the sacrificed Giant is already in the graveyard") {
                game.isInGraveyard(1, "Hill Giant") shouldBe true
            }
            game.resolveStack()

            withClue("4 damage (3 base + 1 anthem, as it last existed) and 4 life gained") {
                game.getLifeTotal(2) shouldBe 16
                game.getLifeTotal(1) shouldBe 24
            }
        }
    }
}
