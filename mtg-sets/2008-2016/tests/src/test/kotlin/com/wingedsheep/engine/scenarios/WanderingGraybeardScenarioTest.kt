package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.WanderingGraybeard
import com.wingedsheep.mtg.sets.definitions.usg.cards.ThunderingGiant
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Wandering Graybeard — kinship. Pins the reveal-gated payoff: a top card sharing a creature type can be revealed
 * to gain 4 life, the reveal is optional, a card sharing no type gains no life, and the looked-at card
 * stays on top of the library either way.
 */
class WanderingGraybeardScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(WanderingGraybeard, ThunderingGiant))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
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
        val creature = driver.putCreatureOnBattlefield(you, "Wandering Graybeard")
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

    fun assertLife(driver: GameTestDriver, gained: Boolean) {
        driver.getLifeTotal(driver.activePlayer!!) shouldBe (if (gained) 24 else 20)
    }

    test("a top card sharing a creature type can be revealed to gain 4 life") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        // Thundering Giant is a Giant; the Graybeard is a Giant Wizard — they share Giant.
        val (_, top) = runKinship(driver, "Thundering Giant", look = true, reveal = true)

        assertLife(driver, gained = true)
        withClue("the revealed card stays on top of the library") {
            topOfLibrary(driver, you) shouldBe top
        }
    }

    test("the reveal is optional even when the card shares a creature type") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val (_, top) = runKinship(driver, "Thundering Giant", look = true, reveal = false)

        assertLife(driver, gained = false)
        topOfLibrary(driver, you) shouldBe top
    }

    test("a top card sharing no creature type gains no life") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        // Savannah Lions is a Cat — no type in common, so it can't be revealed.
        val (_, top) = runKinship(driver, "Savannah Lions", look = true, reveal = true)

        assertLife(driver, gained = false)
        topOfLibrary(driver, you) shouldBe top
    }

    test("declining to look gains no life") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val (_, top) = runKinship(driver, "Thundering Giant", look = false, reveal = true)

        assertLife(driver, gained = false)
        topOfLibrary(driver, you) shouldBe top
    }
})
