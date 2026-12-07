package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.hop.cards.WhiplashTrap
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Whiplash Trap {3}{U}{U} — Instant — Trap.
 *
 * "If an opponent had two or more creatures enter the battlefield under their control this turn,
 *  you may pay {U} rather than pay this spell's mana cost. Return two target creatures to their
 *  owners' hands."
 *
 * Pins the trap threshold over the opponent's creature entry log: two creatures entering under an
 * opponent's control unlock {U}; one doesn't, and neither do two entering under your own control.
 * Ruling: the cheap cast may target any two creatures, not just ones that entered.
 */
class WhiplashTrapScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(WhiplashTrap))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20, startingPlayer = 1)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun cheapTrap(you: EntityId, trap: EntityId, targets: List<EntityId>) = CastSpell(
        playerId = you,
        cardId = trap,
        targets = targets.map { ChosenTarget.Permanent(it) },
        useAlternativeCost = true,
        alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
    )

    fun castCreature(driver: GameTestDriver, caster: EntityId, name: String, color: Color): EntityId {
        val card = driver.putCardInHand(caster, name)
        driver.giveMana(caster, color, 1)
        driver.castSpell(caster, card).error shouldBe null
        driver.bothPass()
        return driver.findPermanent(caster, name)!!
    }

    test("two creatures entering under an opponent's control let it cost {U}, and it bounces two creatures") {
        val driver = createDriver()
        val opponent = driver.activePlayer!!
        val you = driver.getOpponent(opponent)

        castCreature(driver, opponent, "Llanowar Elves", Color.GREEN)
        val lions = castCreature(driver, opponent, "Savannah Lions", Color.WHITE)
        // The ruling: any two creatures may be targeted, not just ones that entered this turn.
        val courser = driver.putCreatureOnBattlefield(you, "Centaur Courser")
        driver.passPriority(opponent)

        val trap = driver.putCardInHand(you, "Whiplash Trap")
        driver.giveMana(you, Color.BLUE, 1)
        driver.submit(cheapTrap(you, trap, listOf(lions, courser))).error shouldBe null
        while (driver.stackSize > 0) driver.bothPass()

        driver.findPermanent(opponent, "Savannah Lions") shouldBe null
        driver.findPermanent(you, "Centaur Courser") shouldBe null
        (driver.findCardInHand(opponent, "Savannah Lions") != null) shouldBe true
        (driver.findCardInHand(you, "Centaur Courser") != null) shouldBe true
        driver.findPermanent(opponent, "Llanowar Elves") shouldNotBe null
    }

    test("one creature entering doesn't unlock {U}, but the mana cost still works") {
        val driver = createDriver()
        val opponent = driver.activePlayer!!
        val you = driver.getOpponent(opponent)

        val lions = castCreature(driver, opponent, "Savannah Lions", Color.WHITE)
        val courser = driver.putCreatureOnBattlefield(you, "Centaur Courser")
        driver.passPriority(opponent)

        val trap = driver.putCardInHand(you, "Whiplash Trap")
        driver.giveMana(you, Color.BLUE, 1)
        driver.submit(cheapTrap(you, trap, listOf(lions, courser))).error shouldNotBe null

        driver.giveMana(you, Color.BLUE, 4)
        driver.castSpellWithTargets(
            you, trap, listOf(ChosenTarget.Permanent(lions), ChosenTarget.Permanent(courser))
        ).error shouldBe null
        while (driver.stackSize > 0) driver.bothPass()
        driver.findPermanent(opponent, "Savannah Lions") shouldBe null
        driver.findPermanent(you, "Centaur Courser") shouldBe null
    }

    test("two creatures entering under your own control don't unlock {U}") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)

        val elves = castCreature(driver, you, "Llanowar Elves", Color.GREEN)
        val lions = castCreature(driver, you, "Savannah Lions", Color.WHITE)

        val trap = driver.putCardInHand(you, "Whiplash Trap")
        driver.giveMana(you, Color.BLUE, 1)
        driver.submit(cheapTrap(you, trap, listOf(elves, lions))).error shouldNotBe null
    }
})
