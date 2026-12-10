package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.InkDissolver
import com.wingedsheep.mtg.sets.definitions.mor.cards.NightshadeSchemers
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Nightshade Schemers — kinship. Pins the reveal-gated payoff: a top card sharing a creature type
 * can be revealed to make each opponent lose 2 life, the reveal is optional, a card sharing no type
 * drains nothing, and the looked-at card stays on top of the library either way.
 */
class NightshadeSchemersScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(NightshadeSchemers, InkDissolver))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 20, "Plains" to 20), skipMulligans = true, startingPlayer = 0)
        return driver
    }

    fun topOfLibrary(driver: GameTestDriver, player: EntityId): EntityId? =
        driver.state.getZone(ZoneKey(player, Zone.LIBRARY)).firstOrNull()

    /**
     * Put the Schemers out with [topCard] on top of your library, advance to your next upkeep and
     * resolve the kinship trigger. Returns the top card id.
     */
    fun runKinship(driver: GameTestDriver, topCard: String, look: Boolean, reveal: Boolean): EntityId {
        val you = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.putCreatureOnBattlefield(you, "Nightshade Schemers")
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
        return top
    }

    test("a top card sharing a creature type can be revealed to make each opponent lose 2 life") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        // Ink Dissolver is a Merfolk Wizard; the Schemers are a Faerie Wizard — they share Wizard.
        val top = runKinship(driver, "Ink Dissolver", look = true, reveal = true)

        driver.getLifeTotal(opponent) shouldBe 18
        driver.getLifeTotal(you) shouldBe 20
        withClue("the revealed card stays on top of the library") {
            topOfLibrary(driver, you) shouldBe top
        }
    }

    test("the reveal is optional even when the card shares a creature type") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val top = runKinship(driver, "Ink Dissolver", look = true, reveal = false)

        driver.getLifeTotal(driver.getOpponent(you)) shouldBe 20
        topOfLibrary(driver, you) shouldBe top
    }

    test("a top card sharing no creature type drains nothing") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        // Savannah Lions is a Cat — no type in common, so it can't be revealed.
        val top = runKinship(driver, "Savannah Lions", look = true, reveal = true)

        driver.getLifeTotal(driver.getOpponent(you)) shouldBe 20
        topOfLibrary(driver, you) shouldBe top
    }

    test("declining to look drains nothing") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val top = runKinship(driver, "Ink Dissolver", look = false, reveal = true)

        driver.getLifeTotal(driver.getOpponent(you)) shouldBe 20
        topOfLibrary(driver, you) shouldBe top
    }
})
