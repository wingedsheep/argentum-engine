package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.AshcoatBear
import com.wingedsheep.mtg.sets.definitions.tsp.cards.OpalGuardian
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Opal Guardian (TSP #30): "When an opponent casts a creature spell, if this permanent is an
 * enchantment, this enchantment becomes a 3/4 Gargoyle creature with flying and protection from red."
 *
 * The opponent is the active player throughout, so they can cast creature spells at sorcery speed.
 */
class OpalGuardianScenarioTest : FunSpec({

    class Setup(val driver: GameTestDriver, val me: EntityId, val opponent: EntityId, val guardian: EntityId)

    fun setup(): Setup {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(OpalGuardian, AshcoatBear))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val opponent = driver.activePlayer!!
        val me = driver.getOpponent(opponent)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val guardian = driver.putPermanentOnBattlefield(me, "Opal Guardian")
        return Setup(driver, me, opponent, guardian)
    }

    fun Setup.opponentCastsLions() {
        val lions = driver.putCardInHand(opponent, "Savannah Lions")
        driver.giveMana(opponent, Color.WHITE, 1)
        driver.castSpell(opponent, lions).error shouldBe null
    }

    fun Setup.shouldBeGargoyle() {
        val projected = driver.state.projectedState
        projected.isCreature(guardian) shouldBe true
        projected.hasType(guardian, "ENCHANTMENT") shouldBe false
        projected.getSubtypes(guardian) shouldBe setOf("Gargoyle")
        projected.getPower(guardian) shouldBe 3
        projected.getToughness(guardian) shouldBe 4
        projected.getColors(guardian) shouldBe setOf("WHITE")
        projected.hasKeyword(guardian, Keyword.FLYING) shouldBe true
        projected.hasKeyword(guardian, "PROTECTION_FROM_RED") shouldBe true
    }

    test("an opponent's creature spell turns it into a Gargoyle for good, and it is no longer an enchantment") {
        val s = setup()
        s.opponentCastsLions()
        withClue("the trigger sits above the Lions") {
            s.driver.state.stack.size shouldBe 2
        }
        s.driver.bothPass()
        s.shouldBeGargoyle()

        s.driver.bothPass()
        s.driver.passPriorityUntil(Step.PRECOMBAT_MAIN, s.me)
        withClue("the effect doesn't wear off") { s.shouldBeGargoyle() }
    }

    test("a face-down creature spell triggers it") {
        val s = setup()
        val morph = s.driver.putCardInHand(s.opponent, "Morph Test Creature")
        s.driver.giveColorlessMana(s.opponent, 3)
        s.driver.submitSuccess(
            CastSpell(
                playerId = s.opponent,
                cardId = morph,
                castFaceDown = true,
                paymentStrategy = PaymentStrategy.FromPool,
            )
        )
        s.driver.state.stack.size shouldBe 2
        s.driver.bothPass()
        s.shouldBeGargoyle()
    }

    test("an opponent's noncreature spell and your own creature spell don't trigger it") {
        val s = setup()
        val bolt = s.driver.putCardInHand(s.opponent, "Lightning Bolt")
        s.driver.giveMana(s.opponent, Color.RED, 1)
        s.driver.castSpell(s.opponent, bolt, listOf(s.me)).error shouldBe null
        s.driver.state.stack.size shouldBe 1

        val bear = s.driver.putCardInHand(s.me, "Ashcoat Bear")
        s.driver.giveMana(s.me, Color.GREEN, 2)
        s.driver.passPriority(s.opponent)
        s.driver.castSpell(s.me, bear).error shouldBe null
        withClue("only the Bolt and the Bear are on the stack") {
            s.driver.state.stack.size shouldBe 2
        }
        s.driver.state.projectedState.isCreature(s.guardian) shouldBe false
    }

    test("with two triggers on the stack the second does nothing, and later creature spells don't trigger it") {
        val s = setup()
        s.opponentCastsLions()
        val bear = s.driver.putCardInHand(s.opponent, "Ashcoat Bear")
        s.driver.giveMana(s.opponent, Color.GREEN, 2)
        s.driver.castSpell(s.opponent, bear).error shouldBe null
        withClue("Lions, first trigger, Bear, second trigger") {
            s.driver.state.stack.size shouldBe 4
        }

        s.driver.bothPass()
        s.shouldBeGargoyle()
        val effectsAfterFirst = s.driver.state.floatingEffects.size

        s.driver.bothPass() // Ashcoat Bear
        s.driver.bothPass() // the other trigger, whose condition is now false
        s.driver.state.stack.size shouldBe 1
        withClue("the other trigger added no effects") {
            s.driver.state.floatingEffects.size shouldBe effectsAfterFirst
        }
        s.shouldBeGargoyle()

        s.driver.bothPass() // Savannah Lions
        s.opponentCastsLions()
        withClue("it is no longer an enchantment, so nothing triggers") {
            s.driver.state.stack.size shouldBe 1
        }
    }

    test("the Gargoyle can't be targeted by red spells but dies to a black one") {
        val s = setup()
        s.opponentCastsLions()
        s.driver.bothPass()
        s.driver.bothPass()

        val bolt = s.driver.putCardInHand(s.opponent, "Lightning Bolt")
        s.driver.giveMana(s.opponent, Color.RED, 1)
        s.driver.castSpell(s.opponent, bolt, listOf(s.guardian)).error shouldNotBe null

        val blade = s.driver.putCardInHand(s.opponent, "Doom Blade")
        s.driver.giveMana(s.opponent, Color.BLACK, 2)
        s.driver.castSpell(s.opponent, blade, listOf(s.guardian)).error shouldBe null
        s.driver.bothPass()
        s.driver.assertInGraveyard(s.me, "Opal Guardian")
    }
})
