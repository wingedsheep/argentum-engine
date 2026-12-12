package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * The per-player tally: `StorePlayerEffect.times` records a player that many times (duplicates
 * kept), and `DynamicAmount.TallyInCollection` counts one player's entries. Without `times` a
 * record stays set-like (once per player); with it, the collection is a multiset that loop
 * aggregates carry forward.
 */
class PlayerTallyTest : FunSpec({

    // Each player notes themselves once per card in their hand; then each player gains life equal to
    // their own count.
    val handTally = card("Hand Tally") {
        manaCost = "{W}"
        typeLine = "Sorcery"
        oracleText = "Each player notes a tally equal to the number of cards in their hand. " +
            "Each player gains 1 life for each tally they noted."
        spell {
            effect = Effects.Pipeline {
                val (noted) = forEachPlayerCollecting(Player.Each) {
                    listOf(storePlayer(times = DynamicAmount.AggregateZone(Player.You, Zone.HAND)))
                }
                forEachPlayer(Player.Each) { run(Effects.GainLife(DynamicAmounts.tallyIn(noted))) }
            }
        }
    }

    // A record of zero entries: the collection stays empty, so "if anyone was noted" is false.
    val zeroTally = card("Zero Tally") {
        manaCost = "{W}"
        typeLine = "Sorcery"
        oracleText = "Note yourself zero times. If anyone was noted, gain 5 life."
        spell {
            effect = Effects.Pipeline {
                val noted = storePlayer(times = DynamicAmount.Fixed(0))
                run(Effects.If(Conditions.CollectionContainsMatch(noted), Effects.GainLife(5)))
            }
        }
    }

    // Recorded three times: the tally counts three, where a plain record would count once.
    val tripleTally = card("Triple Tally") {
        manaCost = "{W}"
        typeLine = "Sorcery"
        oracleText = "Note yourself three times. Gain 1 life for each time you were noted."
        spell {
            effect = Effects.Pipeline {
                val noted = storePlayer(times = DynamicAmount.Fixed(3))
                run(Effects.GainLife(DynamicAmounts.tallyIn(noted)))
            }
        }
    }

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(handTally, zeroTally, tripleTally))
        initMirrorMatch(deck = Deck.of("Plains" to 20), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("each player's count reads only their own entries") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val spell = d.putCardInHand(me, "Hand Tally")
        d.putCardInHand(opponent, "Grizzly Bears")
        d.giveMana(me, Color.WHITE, 1)
        val myHand = d.getHandSize(me) - 1 // the spell leaves the hand when cast
        val theirHand = d.getHandSize(opponent)

        d.castSpell(me, spell)
        d.bothPass()

        withClue("a tally of hand size, read per player") {
            d.getLifeTotal(me) shouldBe 20 + myHand
            d.getLifeTotal(opponent) shouldBe 20 + theirHand
        }
    }

    test("a tally of zero records nothing") {
        val d = driver()
        val me = d.activePlayer!!
        val spell = d.putCardInHand(me, "Zero Tally")
        d.giveMana(me, Color.WHITE, 1)

        d.castSpell(me, spell)
        d.bothPass()

        d.getLifeTotal(me) shouldBe 20
    }

    test("a tally keeps the player once per unit") {
        val d = driver()
        val me = d.activePlayer!!
        val spell = d.putCardInHand(me, "Triple Tally")
        d.giveMana(me, Color.WHITE, 1)

        d.castSpell(me, spell)
        d.bothPass()

        d.getLifeTotal(me) shouldBe 23
    }
})
