package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.PatriciansScorn
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Patrician's Scorn {3}{W} — Instant.
 *
 * "If you've cast another white spell this turn, you may cast this spell without paying its mana
 *  cost. Destroy all enchantments."
 *
 * Pins the free-cast condition: only a *white* spell cast by you this turn unlocks it, the Scorn
 * being cast never counts for itself, a white spell still on the stack already counts (casts, not
 * resolutions), and an earlier Scorn counts for a second one.
 */
class PatriciansScornScenarioTest : FunSpec({

    /** [you] is the active player unless [yourTurn] is false. */
    fun setup(yourTurn: Boolean = true): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(PatriciansScorn))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40), startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val active = driver.activePlayer!!
        val you = if (yourTurn) active else driver.getOpponent(active)
        return Triple(driver, you, driver.getOpponent(you))
    }

    fun freeCast(player: EntityId, card: EntityId) = CastSpell(
        playerId = player,
        cardId = card,
        useAlternativeCost = true,
        alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
    )

    fun freeCastOffered(driver: GameTestDriver, player: EntityId, card: EntityId) =
        driver.legalActions(player).any { legal ->
            val action = legal.action
            action is CastSpell && action.cardId == card && action.useAlternativeCost &&
                action.alternativeCostType == AlternativeCostType.SELF_ALTERNATIVE
        }

    fun resolveStack(driver: GameTestDriver) {
        var guard = 0
        while (driver.stackSize > 0 && guard++ < 10) driver.bothPass()
    }

    test("after another white spell it is free and destroys every enchantment") {
        val (driver, you, opponent) = setup()
        val mine = driver.putPermanentOnBattlefield(you, "Test Enchantment")
        val theirs = driver.putPermanentOnBattlefield(opponent, "Test Enchantment")
        val scorn = driver.putCardInHand(you, "Patrician's Scorn")

        // The Lions are still on the stack: having cast the spell is enough.
        val lions = driver.putCardInHand(you, "Savannah Lions")
        driver.giveMana(you, Color.WHITE, 1)
        driver.castSpell(you, lions).error shouldBe null

        freeCastOffered(driver, you, scorn) shouldBe true
        driver.submit(freeCast(you, scorn)).error shouldBe null
        resolveStack(driver)

        driver.state.getBattlefield().contains(mine) shouldBe false
        driver.state.getBattlefield().contains(theirs) shouldBe false
        driver.findPermanent(you, "Savannah Lions") shouldNotBe null
        driver.getGraveyardCardNames(you).count { it == "Patrician's Scorn" } shouldBe 1
    }

    test("it doesn't count itself: with no other white spell only the mana cost works") {
        val (driver, you, opponent) = setup()
        val theirs = driver.putPermanentOnBattlefield(opponent, "Test Enchantment")
        val scorn = driver.putCardInHand(you, "Patrician's Scorn")

        freeCastOffered(driver, you, scorn) shouldBe false
        driver.submit(freeCast(you, scorn)).error shouldNotBe null

        driver.giveMana(you, Color.WHITE, 4)
        driver.castSpell(you, scorn).error shouldBe null
        resolveStack(driver)
        driver.state.getBattlefield().contains(theirs) shouldBe false
    }

    test("a non-white spell doesn't unlock it") {
        val (driver, you, _) = setup()
        val scorn = driver.putCardInHand(you, "Patrician's Scorn")

        val elves = driver.putCardInHand(you, "Llanowar Elves")
        driver.giveMana(you, Color.GREEN, 1)
        driver.castSpell(you, elves).error shouldBe null
        resolveStack(driver)

        freeCastOffered(driver, you, scorn) shouldBe false
        driver.submit(freeCast(you, scorn)).error shouldNotBe null
    }

    test("a white spell an opponent cast doesn't unlock it") {
        val (driver, you, opponent) = setup(yourTurn = false)
        driver.activePlayer shouldBe opponent
        val scorn = driver.putCardInHand(you, "Patrician's Scorn")

        val enchantment = driver.putCardInHand(opponent, "Test Enchantment")
        driver.giveMana(opponent, Color.WHITE, 2)
        driver.castSpell(opponent, enchantment).error shouldBe null
        driver.passPriority(opponent)

        driver.priorityPlayer shouldBe you
        freeCastOffered(driver, you, scorn) shouldBe false
        driver.submit(freeCast(you, scorn)).error shouldNotBe null
    }

    test("a Scorn paid for unlocks a second Scorn the same turn") {
        val (driver, you, _) = setup()
        val first = driver.putCardInHand(you, "Patrician's Scorn")
        val second = driver.putCardInHand(you, "Patrician's Scorn")

        driver.giveMana(you, Color.WHITE, 4)
        driver.castSpell(you, first).error shouldBe null
        resolveStack(driver)

        freeCastOffered(driver, you, second) shouldBe true
        driver.submit(freeCast(you, second)).error shouldBe null
        resolveStack(driver)
        driver.getGraveyardCardNames(you).count { it == "Patrician's Scorn" } shouldBe 2
    }
})
