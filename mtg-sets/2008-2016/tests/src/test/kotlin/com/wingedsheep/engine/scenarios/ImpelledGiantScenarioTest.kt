package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.ImpelledGiant
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Impelled Giant (EVE #58) — {4}{R}{R} Creature — Giant Warrior 3/3.
 *
 *   Trample
 *   Tap an untapped red creature you control other than this creature: This creature gets +X/+0
 *   until end of turn, where X is the power of the creature tapped this way.
 *
 * Ruling (2008-08-01): the tapped creature's power is checked as the ability resolves; if it has
 * left the battlefield, its power as it last existed there is used.
 */
class ImpelledGiantScenarioTest : ScenarioTestBase() {

    private val abilityId = ImpelledGiant.activatedAbilities.first().id

    init {
        test("tapping a red creature pumps the Giant by that creature's power") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Impelled Giant")
                .withCardOnBattlefield(1, "Hill Giant") // red 3/3
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Impelled Giant")!!
            val hillGiant = game.findPermanent("Hill Giant")!!
            val result = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = giant,
                    abilityId = abilityId,
                    costPayment = AdditionalCostPayment(tappedPermanents = listOf(hillGiant)),
                )
            )
            withClue("activation should succeed: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            game.state.projectedState.getPower(giant) shouldBe 6
            game.state.projectedState.getToughness(giant) shouldBe 3
        }

        test("a tapped creature pumped and then removed in response counts with its last-known power") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Impelled Giant")
                .withCardOnBattlefield(1, "Hill Giant") // red 3/3
                .withCardInHand(1, "Terror")
                .withCardInHand(1, "Brute Force")
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Impelled Giant")!!
            val hillGiant = game.findPermanent("Hill Giant")!!
            val activation = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = giant,
                    abilityId = abilityId,
                    costPayment = AdditionalCostPayment(tappedPermanents = listOf(hillGiant)),
                )
            )
            withClue("activation should succeed: ${activation.error}") { activation.error shouldBe null }

            // Stack, bottom to top: the ability, Terror, Brute Force. Brute Force makes the tapped
            // Hill Giant 6/6, then Terror destroys it — its last-known power is 6, not the 3 it had
            // when it was tapped.
            val terror = game.castSpell(1, "Terror", hillGiant)
            withClue("Terror should cast: ${terror.error}") { terror.error shouldBe null }
            val pump = game.castSpell(1, "Brute Force", hillGiant)
            withClue("Brute Force should cast: ${pump.error}") { pump.error shouldBe null }
            game.resolveStack()

            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.state.projectedState.getPower(giant) shouldBe 9
        }

        test("a non-red creature can't pay the cost") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Impelled Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val giant = game.findPermanent("Impelled Giant")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val result = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = giant,
                    abilityId = abilityId,
                    costPayment = AdditionalCostPayment(tappedPermanents = listOf(bears)),
                )
            )
            result.error shouldNotBe null
            game.state.projectedState.getPower(giant) shouldBe 3
        }
    }
}
