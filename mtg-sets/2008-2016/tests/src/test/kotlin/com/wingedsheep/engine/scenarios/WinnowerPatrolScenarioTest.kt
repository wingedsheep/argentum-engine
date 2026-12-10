package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.WinnowerPatrol
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Winnower Patrol — kinship. Pins the reveal-gated payoff: a top card sharing a creature type can be revealed
 * for a +1/+1 counter, the reveal is optional, a card sharing no type adds no counter, and the looked-at card
 * stays on top of the library either way.
 */
class WinnowerPatrolScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(WinnowerPatrol))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 20, "Plains" to 20), skipMulligans = true, startingPlayer = 0)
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
        val creature = driver.putCreatureOnBattlefield(you, "Winnower Patrol")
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
        projected.getPower(creature) shouldBe (if (pumped) 4 else 3)
        projected.getToughness(creature) shouldBe (if (pumped) 3 else 2)
    }

    test("a top card sharing a creature type can be revealed for a +1/+1 counter") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        // Llanowar Elves is an Elf Druid; the Patrol is an Elf Warrior — they share Elf.
        val (creature, top) = runKinship(driver, "Llanowar Elves", look = true, reveal = true)

        assertStats(driver, creature, pumped = true)
        withClue("the revealed card stays on top of the library") {
            topOfLibrary(driver, you) shouldBe top
        }
    }

    test("the reveal is optional even when the card shares a creature type") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val (creature, top) = runKinship(driver, "Llanowar Elves", look = true, reveal = false)

        assertStats(driver, creature, pumped = false)
        topOfLibrary(driver, you) shouldBe top
    }

    test("a top card sharing no creature type adds no counter") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        // Savannah Lions is a Cat — no type in common, so it can't be revealed.
        val (creature, top) = runKinship(driver, "Savannah Lions", look = true, reveal = true)

        assertStats(driver, creature, pumped = false)
        topOfLibrary(driver, you) shouldBe top
    }

    test("declining to look adds no counter") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val (creature, top) = runKinship(driver, "Llanowar Elves", look = false, reveal = true)

        assertStats(driver, creature, pumped = false)
        topOfLibrary(driver, you) shouldBe top
    }
})
