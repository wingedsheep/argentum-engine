package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.EvenTheOdds
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Even the Odds (FUT #6) — {2}{W} Instant.
 * "Cast this spell only if you control fewer creatures than each opponent.
 *  Create three 1/1 white Soldier creature tokens."
 *
 * The restriction is universal over opponents: in multiplayer you must be behind *every* opponent,
 * so one opponent who controls as few creatures as you is enough to forbid the cast — even when
 * another opponent is far ahead.
 */
class EvenTheOddsScenarioTest : FunSpec({

    fun threePlayerDriver(): Pair<GameTestDriver, List<EntityId>> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + EvenTheOdds)
        val players = driver.initMultiplayer(decks = List(3) { Deck.of("Plains" to 40) })
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to players
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (stackSize > 0 && guard++ < 12) passPriority(priorityPlayer!!)
    }

    fun GameTestDriver.canCast(playerId: EntityId, spell: EntityId): Boolean =
        legalActions(playerId).any { it.action is CastSpell && (it.action as CastSpell).cardId == spell }

    test("castable when you control fewer creatures than each opponent; makes three Soldiers") {
        val (driver, players) = threePlayerDriver()
        val (caster, opponentA, opponentB) = players
        driver.putCreatureOnBattlefield(caster, "Grizzly Bears")
        repeat(3) { driver.putCreatureOnBattlefield(opponentA, "Grizzly Bears") }
        repeat(2) { driver.putCreatureOnBattlefield(opponentB, "Grizzly Bears") }

        val spell = driver.putCardInHand(caster, "Even the Odds")
        driver.giveMana(caster, Color.WHITE, 3)

        driver.canCast(caster, spell) shouldBe true
        driver.castSpell(caster, spell).outcome shouldBe Outcome.Done
        driver.resolveStack()

        driver.getCreatures(caster).count { driver.getCardName(it) == "Soldier Token" } shouldBe 3
        driver.getCreatures(caster).size shouldBe 4
    }

    test("one opponent with as few creatures as you forbids the cast, however far ahead the other is") {
        val (driver, players) = threePlayerDriver()
        val (caster, opponentA, opponentB) = players
        driver.putCreatureOnBattlefield(caster, "Grizzly Bears")
        repeat(4) { driver.putCreatureOnBattlefield(opponentA, "Grizzly Bears") }
        driver.putCreatureOnBattlefield(opponentB, "Grizzly Bears")

        val spell = driver.putCardInHand(caster, "Even the Odds")
        driver.giveMana(caster, Color.WHITE, 3)

        driver.canCast(caster, spell) shouldBe false
        driver.castSpell(caster, spell).outcome.shouldBeInstanceOf<Outcome.Rejected>()
    }

    test("an opponent with no creatures forbids the cast even when you control none either") {
        val (driver, players) = threePlayerDriver()
        val (caster, opponentA, _) = players
        repeat(2) { driver.putCreatureOnBattlefield(opponentA, "Grizzly Bears") }

        val spell = driver.putCardInHand(caster, "Even the Odds")
        driver.giveMana(caster, Color.WHITE, 3)

        driver.canCast(caster, spell) shouldBe false
        driver.castSpell(caster, spell).outcome.shouldBeInstanceOf<Outcome.Rejected>()
    }
})
