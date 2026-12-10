package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.WaterspoutWeavers
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Waterspout Weavers — kinship. Pins the reveal-gated payoff: a top card sharing a creature type can
 * be revealed so each creature you control gains flying (and only yours), the reveal is optional, a
 * card sharing no type grants nothing, and the looked-at card stays on top of the library either way.
 */
class WaterspoutWeaversScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(WaterspoutWeavers))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 20, "Plains" to 20), skipMulligans = true, startingPlayer = 0)
        return driver
    }

    fun topOfLibrary(driver: GameTestDriver, player: EntityId): EntityId? =
        driver.state.getZone(ZoneKey(player, Zone.LIBRARY)).firstOrNull()

    data class Board(val weavers: EntityId, val ally: EntityId, val enemy: EntityId)

    /**
     * Put the Weavers, a second creature of yours and an opposing creature out with [topCard] on top
     * of your library, advance to your next upkeep and resolve the kinship trigger.
     */
    fun runKinship(driver: GameTestDriver, topCard: String, look: Boolean, reveal: Boolean): Board {
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val weavers = driver.putCreatureOnBattlefield(you, "Waterspout Weavers")
        val ally = driver.putCreatureOnBattlefield(you, "Savannah Lions")
        val enemy = driver.putCreatureOnBattlefield(opponent, "Savannah Lions")
        val top = driver.putCardOnTopOfLibrary(you, topCard)

        driver.passPriorityUntil(Step.UPKEEP, you)
        var guard = 0
        while (guard++ < 16 && (driver.state.stack.isNotEmpty() || driver.pendingDecision != null)) {
            when (val decision = driver.pendingDecision) {
                null -> driver.bothPass()
                is YesNoDecision -> driver.submitYesNo(you, look)
                is SelectCardsDecision -> {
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
        return Board(weavers, ally, enemy)
    }

    fun assertFlying(driver: GameTestDriver, board: Board, granted: Boolean) {
        val projected = driver.state.projectedState
        withClue("Weavers") { projected.hasKeyword(board.weavers, Keyword.FLYING) shouldBe granted }
        withClue("your other creature") { projected.hasKeyword(board.ally, Keyword.FLYING) shouldBe granted }
        withClue("the opponent's creature never gains flying") {
            projected.hasKeyword(board.enemy, Keyword.FLYING) shouldBe false
        }
    }

    test("a top card sharing a creature type can be revealed to give each creature you control flying") {
        val driver = createDriver()
        // Island Walker is a Merfolk; the Weavers are a Merfolk Wizard — they share Merfolk.
        val board = runKinship(driver, "Island Walker", look = true, reveal = true)
        assertFlying(driver, board, granted = true)
    }

    test("the reveal is optional even when the card shares a creature type") {
        val driver = createDriver()
        val board = runKinship(driver, "Island Walker", look = true, reveal = false)
        assertFlying(driver, board, granted = false)
    }

    test("a top card sharing no creature type grants nothing") {
        val driver = createDriver()
        // Savannah Lions is a Cat — no type in common, so it can't be revealed.
        val board = runKinship(driver, "Savannah Lions", look = true, reveal = true)
        assertFlying(driver, board, granted = false)
    }

    test("declining to look grants nothing") {
        val driver = createDriver()
        val board = runKinship(driver, "Island Walker", look = false, reveal = true)
        assertFlying(driver, board, granted = false)
    }
})
