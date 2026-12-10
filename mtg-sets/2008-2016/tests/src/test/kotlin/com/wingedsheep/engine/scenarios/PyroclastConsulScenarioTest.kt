package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.PyroclastConsul
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Pyroclast Consul — kinship. Pins the reveal-gated sweep: a top card sharing a creature type can be
 * revealed so the Consul deals 2 damage to each creature (itself included), the reveal is optional,
 * a card sharing no type deals nothing, and the looked-at card stays on top of the library.
 */
class PyroclastConsulScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(PyroclastConsul))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 20, "Plains" to 20), skipMulligans = true, startingPlayer = 0)
        return driver
    }

    fun topOfLibrary(driver: GameTestDriver, player: EntityId): EntityId? =
        driver.state.getZone(ZoneKey(player, Zone.LIBRARY)).firstOrNull()

    fun damageOn(driver: GameTestDriver, entity: EntityId): Int =
        driver.state.getEntity(entity)?.get<DamageComponent>()?.amount ?: 0

    data class Board(val consul: EntityId, val lions: EntityId, val top: EntityId)

    /**
     * Put the Consul out (and an opposing Savannah Lions) with [topCard] on top of your library,
     * advance to your next upkeep and resolve the kinship trigger.
     */
    fun runKinship(driver: GameTestDriver, topCard: String, look: Boolean, reveal: Boolean): Board {
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val consul = driver.putCreatureOnBattlefield(you, "Pyroclast Consul")
        val lions = driver.putCreatureOnBattlefield(opponent, "Savannah Lions")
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
        return Board(consul, lions, top)
    }

    test("revealing a card sharing a creature type deals 2 damage to each creature, the Consul included") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        // Force of Nature is an Elemental; the Consul is an Elemental Shaman — they share Elemental.
        val board = runKinship(driver, "Force of Nature", look = true, reveal = true)

        withClue("the opposing 2/1 dies") {
            driver.findPermanent(opponent, "Savannah Lions") shouldBe null
            driver.getGraveyardCardNames(opponent).contains("Savannah Lions") shouldBe true
        }
        withClue("the Consul deals 2 damage to itself and survives as a 3/3") {
            damageOn(driver, board.consul) shouldBe 2
        }
        withClue("the revealed card stays on top of the library") {
            topOfLibrary(driver, you) shouldBe board.top
        }
    }

    test("the reveal is optional even when the card shares a creature type") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val board = runKinship(driver, "Force of Nature", look = true, reveal = false)

        driver.findPermanent(driver.getOpponent(you), "Savannah Lions") shouldBe board.lions
        damageOn(driver, board.consul) shouldBe 0
        topOfLibrary(driver, you) shouldBe board.top
    }

    test("a top card sharing no creature type deals no damage") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        // Savannah Lions is a Cat — no type in common, so it can't be revealed.
        val board = runKinship(driver, "Savannah Lions", look = true, reveal = true)

        driver.findPermanent(driver.getOpponent(you), "Savannah Lions") shouldBe board.lions
        damageOn(driver, board.consul) shouldBe 0
        topOfLibrary(driver, you) shouldBe board.top
    }
})
