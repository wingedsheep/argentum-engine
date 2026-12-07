package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Valakut, the Molten Pinnacle (Zendikar #228) — Land:
 *   This land enters tapped.
 *   Whenever a Mountain you control enters, if you control at least five other Mountains, you may
 *   have this land deal 3 damage to any target.
 *   {T}: Add {R}.
 *
 * "Other" is relative to the Mountain that entered: the sixth Mountain triggers it, the fifth
 * doesn't, and the intervening "if" is rechecked on resolution.
 */
class ValakutTheMoltenPinnacleScenarioTest : ScenarioTestBase() {

    private fun gameWithMountains(mountainsAlready: Int) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Valakut, the Molten Pinnacle")
        .withLandsOnBattlefield(1, "Mountain", mountainsAlready)
        .withCardInHand(1, "Mountain")
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun ScenarioTestBase.TestGame.playMountainTargetingOpponent(): Boolean {
        val mountain = findCardsInHand(1, "Mountain").first()
        execute(PlayLand(player1Id, mountain)).error shouldBe null
        val pending = getPendingDecision()
        if (pending is ChooseTargetsDecision) {
            selectTargets(listOf(player2Id)).error shouldBe null
            return true
        }
        return state.stack.isNotEmpty()
    }

    init {
        test("a Mountain entering alongside five other Mountains deals 3 damage to any target") {
            val game = gameWithMountains(5)
            game.playMountainTargetingOpponent() shouldBe true

            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            withClue("Valakut deals 3 damage to the opponent") {
                game.getLifeTotal(2) shouldBe 17
            }
        }

        test("the damage is optional") {
            val game = gameWithMountains(5)
            game.playMountainTargetingOpponent() shouldBe true

            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 20
        }

        test("with only four other Mountains the ability doesn't trigger") {
            val game = gameWithMountains(4)
            game.playMountainTargetingOpponent() shouldBe false
            game.state.stack.isEmpty() shouldBe true
            game.getLifeTotal(2) shouldBe 20
        }

        test("the intervening if is rechecked on resolution") {
            val game = gameWithMountains(5)
            val entering = game.findCardsInHand(1, "Mountain").first()
            game.playMountainTargetingOpponent() shouldBe true
            game.state.stack.size shouldBe 1

            // One of the five other Mountains leaves in response: only four others remain.
            val other = game.findPermanents("Mountain").first { it != entering }
            game.state = game.state.moveToZone(
                other,
                ZoneKey(game.player1Id, Zone.BATTLEFIELD),
                ZoneKey(game.player1Id, Zone.GRAVEYARD)
            )
            game.resolveStack()

            withClue("the ability does nothing — no may prompt, no damage") {
                (game.getPendingDecision() == null) shouldBe true
                game.state.stack.isEmpty() shouldBe true
                game.getLifeTotal(2) shouldBe 20
            }
        }

        test("the entering Mountain leaving before resolution still leaves five other Mountains") {
            val game = gameWithMountains(5)
            val entering = game.findCardsInHand(1, "Mountain").first()
            game.playMountainTargetingOpponent() shouldBe true

            game.state = game.state.moveToZone(
                entering,
                ZoneKey(game.player1Id, Zone.BATTLEFIELD),
                ZoneKey(game.player1Id, Zone.GRAVEYARD)
            )
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 17
        }
    }
}
