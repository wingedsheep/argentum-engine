package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sejiri Steppe (WWK #142) — Land.
 *
 *   This land enters tapped.
 *   When this land enters, target creature you control gains protection from the color of your
 *   choice until end of turn.
 *   {T}: Add {W}.
 *
 * Proves: the land enters tapped; the chosen color's protection stops a spell of that color from
 * targeting the creature; and an opponent's creature is not a legal target.
 */
class SejiriSteppeScenarioTest : ScenarioTestBase() {

    private fun base() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Sejiri Steppe")
        .withCardInHand(1, "Lightning Bolt")
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(2, "Hill Giant")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("your creature gains protection from the chosen color") {
            val game = base().build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val steppe = game.findCardsInHand(1, "Sejiri Steppe").first()

            game.execute(PlayLand(game.player1Id, steppe)).error shouldBe null
            withClue("the land enters tapped") {
                game.state.getEntity(steppe)?.get<TappedComponent>() shouldBe TappedComponent
            }
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()

            val colorDecision = game.getPendingDecision().shouldBeInstanceOf<ChooseColorDecision>()
            game.submitDecision(ColorChosenResponse(colorDecision.id, Color.RED)).error shouldBe null
            game.resolveStack()

            withClue("protection from red: Lightning Bolt can't target the creature") {
                game.castSpell(1, "Lightning Bolt", bears).error shouldNotBe null
            }
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }

        test("an opponent's creature is not a legal target") {
            val game = base().build()
            val giant = game.findPermanent("Hill Giant")!!
            val steppe = game.findCardsInHand(1, "Sejiri Steppe").first()

            game.execute(PlayLand(game.player1Id, steppe)).error shouldBe null
            game.selectTargets(listOf(giant)).error shouldNotBe null
        }
    }
}
