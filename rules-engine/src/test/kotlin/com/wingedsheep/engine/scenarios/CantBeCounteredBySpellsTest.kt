package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CounterEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * [com.wingedsheep.sdk.scripting.effects.GrantSpellsCantBeCounteredEffect] with a `counteredBy`
 * filter — "spells you control can't be countered by blue or black spells this turn" (Autumn's
 * Veil). Only a counter whose source is a *spell* matching the filter is stopped: a counterspell of
 * another colour still counters, and the grant reaches spells cast after it resolved.
 */
class CantBeCounteredBySpellsTest : FunSpec({

    val veil = card("Test Blue Veil") {
        manaCost = "{G}"
        typeLine = "Instant"
        spell {
            effect = Effects.GrantSpellsCantBeCountered(
                spellFilter = GameObjectFilter.Any,
                counteredBy = GameObjectFilter.Any.withColor(Color.BLUE)
            )
        }
    }

    val whiteCounterspell = CardDefinition.instant(
        name = "White Counterspell",
        manaCost = ManaCost.parse("{W}{W}"),
        oracleText = "Counter target spell.",
        script = CardScript.spell(
            effect = CounterEffect(),
            TargetObject(filter = TargetFilter.SpellOnStack)
        )
    )

    val bear = CardDefinition.creature(
        name = "Veiled Bear",
        manaCost = ManaCost.parse("{1}{G}"),
        subtypes = setOf(Subtype("Bear")),
        power = 2,
        toughness = 2
    )

    fun setUp(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(veil, whiteCounterspell, bear))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40))
        val active = driver.activePlayer!!
        val opponent = driver.getOpponent(active)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val veilCard = driver.putCardInHand(active, "Test Blue Veil")
        driver.giveMana(active, Color.GREEN, 1)
        driver.castSpell(active, veilCard)
        driver.bothPass()
        return Triple(driver, active, opponent)
    }

    /** [active] casts the bear; [opponent] answers with [counterName] paid by [color]. */
    fun castBearIntoCounter(driver: GameTestDriver, active: EntityId, opponent: EntityId, counterName: String, color: Color) {
        val bearCard = driver.putCardInHand(active, "Veiled Bear")
        val counter = driver.putCardInHand(opponent, counterName)
        driver.giveMana(active, Color.GREEN, 2)
        driver.castSpell(active, bearCard)
        driver.passPriority(active)
        driver.giveMana(opponent, color, 2)
        val top = driver.getTopOfStack()!!
        driver.submit(
            CastSpell(opponent, counter, listOf(ChosenTarget.Spell(top)), paymentStrategy = PaymentStrategy.FromPool)
        ).error shouldBe null
        driver.stackSize shouldBe 2
        driver.bothPass() // the counterspell resolves
    }

    test("a spell matching counteredBy resolves but doesn't counter") {
        val (driver, active, opponent) = setUp()
        castBearIntoCounter(driver, active, opponent, "Counterspell", Color.BLUE)

        driver.getTopOfStackName() shouldBe "Veiled Bear"
        driver.bothPass()
        driver.findPermanent(active, "Veiled Bear") shouldNotBe null
    }

    test("a counterspell outside counteredBy still counters") {
        val (driver, active, opponent) = setUp()
        castBearIntoCounter(driver, active, opponent, "White Counterspell", Color.WHITE)

        driver.stackSize shouldBe 0
        driver.findPermanent(active, "Veiled Bear") shouldBe null
    }
})
