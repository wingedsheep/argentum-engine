package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Premature Burial — {1}{B} Sorcery.
 * "Destroy target nonblack creature that entered since your last turn ended."
 *
 * "Since your last turn ended" spans every turn after the caster's most recent finished turn, the
 * current one included; a creature that entered during the caster's own previous turn, or before
 * the game's first turn, is out of reach.
 */
class PrematureBurialScenarioTest : ScenarioTestBase() {

    private fun TestGame.burialTargets(playerNumber: Int): List<EntityId> =
        getLegalActions(playerNumber)
            .filter {
                (it.action as? CastSpell)?.let { a -> state.getEntity(a.cardId)?.get<CardComponent>()?.name } ==
                    "Premature Burial"
            }
            .single()
            .validTargets.orEmpty()

    /** Ends the current turn and stops in the next turn's precombat main phase. */
    private fun TestGame.passToNextMainPhase() {
        passUntilPhase(Phase.ENDING, Step.END)
        passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
    }

    /**
     * Turn 1 (player 1): Savannah Lions enters. Turn 2 (player 2): Centaur Courser and Black
     * Creature enter. Hill Giant was on the battlefield before the game began.
     */
    private fun playThroughTurnTwo(): TestGame {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardsInHand(1, "Savannah Lions", 2)
            .withCardInHand(1, "Premature Burial")
            .withLandsOnBattlefield(1, "Plains", 2)
            .withLandsOnBattlefield(1, "Swamp", 2)
            .withCardInHand(2, "Centaur Courser")
            .withCardInHand(2, "Black Creature")
            .withCardInHand(2, "Premature Burial")
            .withLandsOnBattlefield(2, "Forest", 3)
            .withLandsOnBattlefield(2, "Swamp", 3)
            .withCardOnBattlefield(2, "Hill Giant")
            .apply { repeat(4) { withCardInLibrary(1, "Plains"); withCardInLibrary(2, "Forest") } }
            .withTurnNumber(1)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        game.castSpell(1, "Savannah Lions").error shouldBe null
        game.resolveStack()
        game.passToNextMainPhase()
        game.castSpell(2, "Black Creature").error shouldBe null
        game.resolveStack()
        game.castSpell(2, "Centaur Courser").error shouldBe null
        game.resolveStack()
        game.passToNextMainPhase()
        return game
    }

    init {
        test("reaches creatures that entered after the caster's last turn ended, this turn included") {
            val game = playThroughTurnTwo()
            val firstLions = game.findPermanent("Savannah Lions")!!
            game.castSpell(1, "Savannah Lions").error shouldBe null
            game.resolveStack()
            val secondLions = game.findAllPermanents("Savannah Lions").single { it != firstLions }
            val courser = game.findPermanent("Centaur Courser")!!

            withClue("Courser entered on the opponent's turn, the second Lions this turn; the first Lions " +
                "entered during my last turn, Hill Giant before the game began, Black Creature is black") {
                game.burialTargets(1) shouldContainExactlyInAnyOrder listOf(courser, secondLions)
            }
            withClue("the engine rejects a target the enumerator didn't offer") {
                game.castSpell(1, "Premature Burial", firstLions).error shouldNotBe null
            }

            game.castSpell(1, "Premature Burial", courser).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Centaur Courser") shouldBe true
        }

        test("\"your\" is the caster's: the opponent's last turn ended earlier than mine") {
            val game = playThroughTurnTwo()
            val firstLions = game.findPermanent("Savannah Lions")!!
            game.castSpell(1, "Savannah Lions").error shouldBe null
            game.resolveStack()
            val secondLions = game.findAllPermanents("Savannah Lions").single { it != firstLions }
            game.passToNextMainPhase()

            withClue("turn 4: player 2's last turn was turn 2, so only turn 3's Lions entered since") {
                game.burialTargets(2) shouldContainExactlyInAnyOrder listOf(secondLions)
            }
        }
    }
}
