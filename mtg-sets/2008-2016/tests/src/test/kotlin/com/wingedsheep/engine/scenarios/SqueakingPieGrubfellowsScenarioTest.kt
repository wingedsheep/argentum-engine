package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.SqueakingPieGrubfellows
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Squeaking Pie Grubfellows — kinship. Pins the reveal-gated payoff: a top card sharing a creature type can be revealed
 * so each opponent discards a card, the reveal is optional, a card sharing no type does nothing, and the looked-at card
 * stays on top of the library either way.
 */
class SqueakingPieGrubfellowsScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(SqueakingPieGrubfellows))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 20, "Plains" to 20), skipMulligans = true, startingPlayer = 0)
        return driver
    }

    fun topOfLibrary(driver: GameTestDriver, player: EntityId): EntityId? =
        driver.state.getZone(ZoneKey(player, Zone.LIBRARY)).firstOrNull()

    data class Outcome(val top: EntityId, val opponentGraveyardGain: Int, val opponentHandLoss: Int, val opponentLibraryLoss: Int)

    /**
     * Put the creature out with [topCard] on top of your library, advance to your next upkeep and
     * resolve the kinship trigger, measuring the opponent's zones around the resolution.
     */
    fun runKinship(driver: GameTestDriver, topCard: String, look: Boolean, reveal: Boolean): Outcome {
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.putCreatureOnBattlefield(you, "Squeaking Pie Grubfellows")
        val top = driver.putCardOnTopOfLibrary(you, topCard)

        driver.passPriorityUntil(Step.UPKEEP, you)
        val graveyardBefore = driver.getGraveyard(opponent).size
        val handBefore = driver.getHandSize(opponent)
        val libraryBefore = driver.state.getZone(ZoneKey(opponent, Zone.LIBRARY)).size
        var guard = 0
        while (guard++ < 16 && (driver.state.stack.isNotEmpty() || driver.pendingDecision != null)) {
            when (val decision = driver.pendingDecision) {
                null -> driver.bothPass()
                is YesNoDecision -> driver.submitYesNo(you, look)
                is SelectCardsDecision -> if (decision.playerId == opponent) {
                    driver.submitCardSelection(opponent, decision.options.take(1))
                } else {
                    val eligible = top in decision.options && top !in decision.nonSelectableOptions
                    driver.submitCardSelection(you, if (reveal && eligible) listOf(top) else emptyList())
                }
                else -> error("unexpected decision $decision")
            }
        }
        driver.state.step shouldBe Step.UPKEEP
        withClue("the looked-at card stays on top of the library") {
            topOfLibrary(driver, you) shouldBe top
        }
        return Outcome(
            top = top,
            opponentGraveyardGain = driver.getGraveyard(opponent).size - graveyardBefore,
            opponentHandLoss = handBefore - driver.getHandSize(opponent),
            opponentLibraryLoss = libraryBefore - driver.state.getZone(ZoneKey(opponent, Zone.LIBRARY)).size,
        )
    }

    test("a top card sharing a creature type can be revealed so each opponent discards a card") {
        val driver = createDriver()
        // Test Goblin Scout is a Goblin Scout; the Grubfellows are a Goblin Shaman — they share Goblin.
        val outcome = runKinship(driver, "Test Goblin Scout", look = true, reveal = true)
        outcome.opponentHandLoss shouldBe 1
        outcome.opponentGraveyardGain shouldBe 1
    }

    test("the reveal is optional even when the card shares a creature type") {
        val driver = createDriver()
        val outcome = runKinship(driver, "Test Goblin Scout", look = true, reveal = false)
        outcome.opponentHandLoss shouldBe 0
        outcome.opponentGraveyardGain shouldBe 0
    }

    test("a top card sharing no creature type does nothing") {
        val driver = createDriver()
        // Savannah Lions is a Cat — no type in common, so it can't be revealed.
        val outcome = runKinship(driver, "Savannah Lions", look = true, reveal = true)
        outcome.opponentHandLoss shouldBe 0
        outcome.opponentGraveyardGain shouldBe 0
    }

    test("declining to look does nothing") {
        val driver = createDriver()
        val outcome = runKinship(driver, "Test Goblin Scout", look = false, reveal = true)
        outcome.opponentHandLoss shouldBe 0
        outcome.opponentGraveyardGain shouldBe 0
    }
})
