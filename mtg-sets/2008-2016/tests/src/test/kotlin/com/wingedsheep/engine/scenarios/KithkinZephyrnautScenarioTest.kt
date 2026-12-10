package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.KithkinZephyrnaut
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Kithkin Zephyrnaut — kinship. Pins the reveal-gated payoff: a top card sharing a creature type can be revealed
 * for the pump, the reveal is optional, a card sharing no type pumps nothing, and the looked-at card
 * stays on top of the library either way.
 */
class KithkinZephyrnautScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(KithkinZephyrnaut))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 20, "Plains" to 20), skipMulligans = true, startingPlayer = 0)
        return driver
    }

    fun topOfLibrary(driver: GameTestDriver, player: EntityId): EntityId? =
        driver.state.getZone(ZoneKey(player, Zone.LIBRARY)).firstOrNull()

    /**
     * Put the creature out with [topCard] on top of your library, advance to your next upkeep and
     * resolve the kinship trigger. Returns (creature id, top card id).
     */
    fun runKinship(driver: GameTestDriver, topCard: String, look: Boolean, reveal: Boolean): Pair<EntityId, EntityId> {
        val you = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val creature = driver.putCreatureOnBattlefield(you, "Kithkin Zephyrnaut")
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
        return creature to top
    }

    fun assertStats(driver: GameTestDriver, creature: EntityId, pumped: Boolean) {
        val projected = driver.state.projectedState
        projected.getPower(creature) shouldBe (if (pumped) 4 else 2)
        projected.getToughness(creature) shouldBe (if (pumped) 4 else 2)
        projected.hasKeyword(creature, Keyword.FLYING) shouldBe pumped
        projected.hasKeyword(creature, Keyword.VIGILANCE) shouldBe pumped
    }

    test("a top card sharing a creature type can be revealed for the pump") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        // Blade of the Ninth Watch is a Human Soldier; the Zephyrnaut is a Kithkin Soldier — they share Soldier.
        val (creature, top) = runKinship(driver, "Blade of the Ninth Watch", look = true, reveal = true)

        assertStats(driver, creature, pumped = true)
        withClue("the revealed card stays on top of the library") {
            topOfLibrary(driver, you) shouldBe top
        }
    }

    test("the reveal is optional even when the card shares a creature type") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val (creature, top) = runKinship(driver, "Blade of the Ninth Watch", look = true, reveal = false)

        assertStats(driver, creature, pumped = false)
        topOfLibrary(driver, you) shouldBe top
    }

    test("a top card sharing no creature type pumps nothing") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        // Savannah Lions is a Cat — no type in common, so it can't be revealed.
        val (creature, top) = runKinship(driver, "Savannah Lions", look = true, reveal = true)

        assertStats(driver, creature, pumped = false)
        topOfLibrary(driver, you) shouldBe top
    }

    test("declining to look pumps nothing") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val (creature, top) = runKinship(driver, "Blade of the Ninth Watch", look = false, reveal = true)

        assertStats(driver, creature, pumped = false)
        topOfLibrary(driver, you) shouldBe top
    }
})
