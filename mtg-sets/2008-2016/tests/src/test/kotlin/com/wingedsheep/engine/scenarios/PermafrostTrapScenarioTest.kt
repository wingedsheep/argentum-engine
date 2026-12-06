package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.PermafrostTrap
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Permafrost Trap {2}{U}{U} — Instant — Trap.
 *
 * "If an opponent had a green creature enter the battlefield under their control this turn, you may
 *  pay {U} rather than pay this spell's mana cost. Tap up to two target creatures. Those creatures
 *  don't untap during their controller's next untap step."
 *
 * Pins the trap condition over the filtered entry log: a green creature entering under an
 * opponent's control unlocks {U} — even after it has died (the entry is history) — while a
 * non-green creature, or a green one entering under your own control, does not. Ruling: the {U}
 * cast needn't target the creature that entered.
 */
class PermafrostTrapScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(PermafrostTrap))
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

    test("a green creature entering under an opponent's control lets it cost {U}, and it taps two creatures") {
        val driver = createDriver()
        val opponent = driver.activePlayer!!
        val you = driver.getOpponent(opponent)

        castCreature(driver, opponent, "Llanowar Elves", Color.GREEN)
        // The ruling: the cheap cast needn't target the creature that entered.
        val lions = driver.putCreatureOnBattlefield(opponent, "Savannah Lions")
        val courser = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")
        driver.passPriority(opponent)

        val trap = driver.putCardInHand(you, "Permafrost Trap")
        driver.giveMana(you, Color.BLUE, 1)
        driver.submit(cheapTrap(you, trap, listOf(lions, courser))).error shouldBe null
        while (driver.stackSize > 0) driver.bothPass()

        driver.isTapped(lions) shouldBe true
        driver.isTapped(courser) shouldBe true
        driver.getGraveyardCardNames(you) shouldBe listOf("Permafrost Trap")
    }

    test("the entry still counts after the green creature has died") {
        val driver = createDriver()
        val opponent = driver.activePlayer!!
        val you = driver.getOpponent(opponent)

        val elves = castCreature(driver, opponent, "Llanowar Elves", Color.GREEN)
        val bolt = driver.putCardInHand(opponent, "Lightning Bolt")
        driver.giveMana(opponent, Color.RED, 1)
        driver.castSpell(opponent, bolt, targets = listOf(elves)).error shouldBe null
        driver.bothPass()
        driver.findPermanent(opponent, "Llanowar Elves") shouldBe null
        val lions = driver.putCreatureOnBattlefield(opponent, "Savannah Lions")
        driver.passPriority(opponent)

        val trap = driver.putCardInHand(you, "Permafrost Trap")
        driver.giveMana(you, Color.BLUE, 1)
        driver.submit(cheapTrap(you, trap, listOf(lions))).error shouldBe null
        while (driver.stackSize > 0) driver.bothPass()

        driver.isTapped(lions) shouldBe true
    }

    test("a non-green creature entering doesn't unlock {U}, but the mana cost still works") {
        val driver = createDriver()
        val opponent = driver.activePlayer!!
        val you = driver.getOpponent(opponent)

        val lions = castCreature(driver, opponent, "Savannah Lions", Color.WHITE)
        driver.passPriority(opponent)

        val trap = driver.putCardInHand(you, "Permafrost Trap")
        driver.giveMana(you, Color.BLUE, 1)
        driver.submit(cheapTrap(you, trap, listOf(lions))).error shouldNotBe null

        driver.giveMana(you, Color.BLUE, 3)
        driver.castSpellWithTargets(you, trap, listOf(ChosenTarget.Permanent(lions))).error shouldBe null
        while (driver.stackSize > 0) driver.bothPass()
        driver.isTapped(lions) shouldBe true
    }

    test("a green creature entering under your own control doesn't unlock {U}") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)

        castCreature(driver, you, "Llanowar Elves", Color.GREEN)
        val lions = driver.putCreatureOnBattlefield(opponent, "Savannah Lions")

        val trap = driver.putCardInHand(you, "Permafrost Trap")
        driver.giveMana(you, Color.BLUE, 1)
        driver.submit(cheapTrap(you, trap, listOf(lions))).error shouldNotBe null
    }
})
