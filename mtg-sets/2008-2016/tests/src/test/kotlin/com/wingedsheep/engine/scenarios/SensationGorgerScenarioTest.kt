package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.SensationGorger
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Sensation Gorger — kinship. Pins the reveal-gated payoff: a top card sharing a creature type can be
 * revealed so each player discards their hand and then draws four (the revealed card among your
 * four), the reveal is optional, a card sharing no type does nothing, and without a reveal the
 * looked-at card stays on top of the library.
 */
class SensationGorgerScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(SensationGorger))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 20, "Plains" to 20), skipMulligans = true, startingPlayer = 0)
        return driver
    }

    fun topOfLibrary(driver: GameTestDriver, player: EntityId): EntityId? =
        driver.state.getZone(ZoneKey(player, Zone.LIBRARY)).firstOrNull()

    data class Outcome(
        val you: EntityId,
        val opponent: EntityId,
        val top: EntityId,
        val yourHandBefore: List<EntityId>,
        val opponentHandBefore: List<EntityId>,
    )

    /**
     * Put the Gorger out with [topCard] on top of your library, advance to your next upkeep and
     * resolve the kinship trigger, recording both hands as the trigger starts resolving.
     */
    fun runKinship(driver: GameTestDriver, topCard: String, look: Boolean, reveal: Boolean): Outcome {
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.putCreatureOnBattlefield(you, "Sensation Gorger")
        val top = driver.putCardOnTopOfLibrary(you, topCard)

        driver.passPriorityUntil(Step.UPKEEP, you)
        val yourHandBefore = driver.getHand(you)
        val opponentHandBefore = driver.getHand(opponent)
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
        return Outcome(you, opponent, top, yourHandBefore, opponentHandBefore)
    }

    fun assertNoWheel(driver: GameTestDriver, outcome: Outcome) {
        driver.getHand(outcome.you) shouldBe outcome.yourHandBefore
        driver.getHand(outcome.opponent) shouldBe outcome.opponentHandBefore
        withClue("the looked-at card stays on top of the library") {
            topOfLibrary(driver, outcome.you) shouldBe outcome.top
        }
    }

    test("a top card sharing a creature type can be revealed so each player wheels into four cards") {
        val driver = createDriver()
        // Test Goblin Scout is a Goblin Scout; the Gorger is a Goblin Shaman — they share Goblin.
        val outcome = runKinship(driver, "Test Goblin Scout", look = true, reveal = true)

        withClue("each player discarded their old hand") {
            driver.getGraveyard(outcome.you) shouldContainAll outcome.yourHandBefore
            driver.getGraveyard(outcome.opponent) shouldContainAll outcome.opponentHandBefore
        }
        withClue("then each player drew four") {
            driver.getHandSize(outcome.you) shouldBe 4
            driver.getHandSize(outcome.opponent) shouldBe 4
        }
        withClue("the revealed card was among the four you drew") {
            driver.getHand(outcome.you) shouldContain outcome.top
            driver.state.getZone(ZoneKey(outcome.you, Zone.LIBRARY)) shouldNotContain outcome.top
        }
    }

    test("the reveal is optional even when the card shares a creature type") {
        val driver = createDriver()
        val outcome = runKinship(driver, "Test Goblin Scout", look = true, reveal = false)
        assertNoWheel(driver, outcome)
    }

    test("a top card sharing no creature type does nothing") {
        val driver = createDriver()
        // Savannah Lions is a Cat — no type in common, so it can't be revealed.
        val outcome = runKinship(driver, "Savannah Lions", look = true, reveal = true)
        assertNoWheel(driver, outcome)
    }

    test("declining to look does nothing") {
        val driver = createDriver()
        val outcome = runKinship(driver, "Test Goblin Scout", look = false, reveal = true)
        assertNoWheel(driver, outcome)
    }
})
