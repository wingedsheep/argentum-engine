package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Endure (EVE #5) — {3}{W}{W} Instant.
 *
 *   Prevent all damage that would be dealt to you and permanents you control this turn.
 */
class EndureScenarioTest : ScenarioTestBase() {

    init {
        test("prevents damage to you and your permanents, but not to an opponent's creature") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Endure")
                .withCardsInHand(1, "Lightning Bolt", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val endure = game.findCardsInHand(1, "Endure").single()
            game.execute(
                CastSpell(
                    game.player1Id, endure, emptyList(),
                    paymentStrategy = PaymentStrategy.Explicit(game.findPermanents("Plains")),
                )
            ).error shouldBe null
            game.resolveStack()

            val bears = game.findPermanent("Grizzly Bears")!!
            val lions = game.findPermanent("Savannah Lions")!!

            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.resolveStack()
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 1).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", lions).error shouldBe null
            game.resolveStack()

            withClue("your creature and your life total are shielded") {
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.getLifeTotal(1) shouldBe 20
            }
            withClue("the opponent's creature is not") {
                game.isInGraveyard(2, "Savannah Lions") shouldBe true
            }
        }
    }
}
