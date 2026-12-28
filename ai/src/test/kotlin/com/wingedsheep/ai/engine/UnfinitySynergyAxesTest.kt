package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.DeckSynergy
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.definitions.unf.UnfinitySet
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan

class UnfinitySynergyAxesTest : FunSpec({
    val cards = UnfinitySet.cards.associateBy { it.name }
    fun axes(name: String) = SynergyAxes.of(cards.getValue(name))

    test("dice spells and equipment feed other rolls' observers, modifiers and turn counts") {
        for (name in listOf("Circuits Act", "Strength-Testing Hammer", "Boing!", "Centaur of Attention")) {
            withClue(name) {
                axes(name).feeds shouldContain SynergyAxis.DICE
                axes(name).rewards shouldNotContain SynergyAxis.DICE
            }
        }
        for (name in listOf("Priority Boarding", "Monitor Monitor", "Eelectrocute", "Resolute Veggiesaur")) {
            withClue(name) { axes(name).rewards shouldContain SynergyAxis.DICE }
        }
        axes("Xenosquirrels").feeds shouldNotContain SynergyAxis.DICE
    }

    test("opening an Attraction enables visit turns while a visit roll wants one already open") {
        val opener = axes("Seasoned Buttoneer")
        opener.feeds shouldContain SynergyAxis.ATTRACTIONS
        opener.feeds shouldContain SynergyAxis.DICE
        opener.rewards shouldNotContain SynergyAxis.ATTRACTIONS
        val visit = axes("Line Cutter")
        visit.feeds shouldContain SynergyAxis.DICE
        visit.feeds shouldNotContain SynergyAxis.ATTRACTIONS
        for (name in listOf("Line Cutter", "Motion Sickness", "The Most Dangerous Gamer", "Discourtesy Clerk", "Black Hole")) {
            withClue(name) { axes(name).rewards shouldContain SynergyAxis.ATTRACTIONS }
        }
        axes("\"Lifetime\" Pass Holder").rewards shouldNotContain SynergyAxis.DICE
        axes("Down for Repairs").rewards shouldNotContain SynergyAxis.ATTRACTIONS
        axes("Balloon Stand").rewards shouldNotContain SynergyAxis.ATTRACTIONS
    }

    test("sticker placement and sticker kicker feed placement triggers and board counts") {
        for (name in listOf("Ticketomaton", "Wicker Picker", "Pin Collection", "Command Performance")) {
            withClue(name) { axes(name).feeds shouldContain SynergyAxis.STICKERS }
        }
        for (name in listOf("Goblin Airbrusher", "Big Winner", "Roxi, Publicist to the Stars", "Clandestine Chameleon")) {
            withClue(name) { axes(name).rewards shouldContain SynergyAxis.STICKERS }
        }
        // Tickets alone don't place a sticker. An instruction specific to this object
        // does not reward stickers placed on other cards.
        axes("Ticket Turbotubes").feeds shouldNotContain SynergyAxis.STICKERS
        axes("Make a _____ Splash").rewards shouldNotContain SynergyAxis.STICKERS
        axes("Pin Collection").rewards shouldNotContain SynergyAxis.STICKERS
    }

    test("the chosen sector can supply +1/+1 counters") {
        axes("Space Beleren").feeds shouldContain SynergyAxis.PLUS_COUNTERS
    }

    test("each pairing improves a deck over its unsupported payoff") {
        for ((payoff, feeder) in listOf(
            "Priority Boarding" to "Boing!",
            "Line Cutter" to "Seasoned Buttoneer",
            "Big Winner" to "Ticketomaton",
        )) {
            withClue(payoff) {
                val reward = axes(payoff)
                val supported = DeckSynergy.fedShare(reward, DeckSynergy.counts(listOf(reward, axes(feeder))))
                supported shouldBeGreaterThan DeckSynergy.fedShare(reward, DeckSynergy.counts(listOf(reward)))
            }
        }
    }
})
