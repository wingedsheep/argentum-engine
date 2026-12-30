package com.wingedsheep.rules.formats

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** The rules about building a deck that the engine knows: who may lead one, together with whom, and with what companion. */
class DeckBuildingTest : RulesTest({

    fun legend(name: String, vararg partner: KeywordAbility, type: String = "Legendary Creature — Hero") =
        creature(2, 2, type = type, name = name) { partner.forEach { keywordAbility(it) } }

    /** [first] and [second] can lead a deck together, and [first] can't with a legend without a partner ability. */
    fun Section.pair(words: String, first: CardDefinition, second: CardDefinition) = rule("702.124a", words) {
        listOf(first, second).forEach(::register)
        CommanderEligibility.canPair(first, second) shouldBe true
        CommanderEligibility.canPair(first, legend("Loner")) shouldBe false
    }

    keyword(Keyword.PARTNER) {
        pair("partner", legend("One", KeywordAbility.partner()), legend("Two", KeywordAbility.partner()))
        pair("partner—a shared quality", legend("One", KeywordAbility.partnerNamed("Survivors")), legend("Two", KeywordAbility.partnerNamed("Survivors")))
        pair("partner with a named card", legend("One", KeywordAbility.partnerWith("Two")), legend("Two", KeywordAbility.partnerWith("One")))
        pair("choose a Background", legend("One", KeywordAbility.chooseABackground()), permanent("Legendary Enchantment — Background", name = "Two"))
        pair("Doctor's companion", legend("One", KeywordAbility.doctorsCompanion()), legend("Two", type = "Legendary Creature — Time Lord Doctor"))
        rule("702.124f", "partner abilities of different kinds don't go together") {
            CommanderEligibility.canPair(legend("One", KeywordAbility.partner()), legend("Two", KeywordAbility.partnerNamed("Survivors"))) shouldBe false
        }
        rule("702.124a", "both must be able to lead a deck, and they must be different cards") {
            val one = legend("One", KeywordAbility.partner())
            CommanderEligibility.canPair(one, one) shouldBe false
            CommanderEligibility.canPair(one, legend("Two", KeywordAbility.partner(), type = "Creature — Hero")) shouldBe false
        }
        rule("702.124c", "a deck they lead has the colors of both") {
            val pair = listOf("{R}", "{U}").map { creature(2, 2, cost = it, type = "Legendary Creature — Hero") { keywordAbility(KeywordAbility.partner()) } }
            CommanderEligibility.identityOf(pair) shouldBe setOf(Color.RED, Color.BLUE)
        }
        rule("903.13f", "a Commander Masters draft gives commanders of one or fewer colors partner") {
            fun commander(cost: String, type: String = "Legendary Creature — Hero") = creature(2, 2, cost = cost, type = type)
            val (red, blue) = commander("{R}") to commander("{U}")
            CommanderEligibility.canPair(red, blue) shouldBe false
            CommanderEligibility.canPair(red, blue, monoColoredPartners = true) shouldBe true
            CommanderEligibility.canPair(red, commander("{0}"), monoColoredPartners = true) shouldBe true
            CommanderEligibility.canPair(red, commander("{W}{U}"), monoColoredPartners = true) shouldBe false
            CommanderEligibility.canPair(red, commander("{U}", "Creature — Hero"), monoColoredPartners = true) shouldBe false
        }
    }

    section("Who can be a commander") {
        fun ship(type: String, stats: CreatureStats?) = permanent(type).copy(creatureStats = stats)
        rule("903.3", "a legendary creature, Vehicle, or Spacecraft with power and toughness can lead a deck") {
            val box = CreatureStats(6, 7)
            listOf(
                legend("Hero"),
                ship("Legendary Artifact — Vehicle", box),
                ship("Legendary Artifact — Spacecraft", box),
                ship("Legendary Artifact — Spacecraft", null),
                ship("Artifact — Vehicle", box),
                ship("Artifact — Spacecraft", box),
                ship("Legendary Artifact", null),
            ).map(CommanderEligibility::isLegalCommander) shouldBe listOf(true, true, true, false, false, false, false)
        }
    }

    section("A commander's own rules for its deck") {
        fun Game.leader(rule: CommanderDeckRule) = creature(2, 2, type = "Legendary Creature — Hero") { commanderDeckRule = rule }.also { register(it) }
        rule("903.5b", "a creature type may be of any color, and a changeling has every type") {
            val rule = leader(CommanderDeckRule(offIdentity = Filter.BasicLand or Filter.Any.withSubtype("Angel"))).script.commanderDeckRule!!
            val cards = listOf(creature(4, 4, type = "Creature — Angel"), creature(1, 1, Keyword.CHANGELING), land("Basic Land — Swamp"), creature(1, 1), land())
            cards.map(rule::ignoresIdentity) shouldBe listOf(true, true, true, false, false)
        }
        rule("903.5a", "a deck of any size isn't a deck of any color") {
            val angels = Filter.Any.withSubtype("Angel")
            listOf(CommanderDeckRule(noMaximumSize = true), CommanderDeckRule(noMaximumSize = true, offIdentity = angels), CommanderDeckRule(offIdentity = angels))
                .map { CommanderEligibility.identityException(leader(it)) } shouldBe listOf(null, "RELAXED", "RELAXED")
        }
    }

    section("A companion") {
        val bear = creature(2, 2, cost = "{2}")
        val giant = creature(5, 5, cost = "{5}")
        fun companion(condition: CompanionCondition) = creature(3, 3) { keywordAbility(KeywordAbility.companion(condition)) }

        /** A deck of [fits] may have a companion with [condition]; one of [breaks] may not. */
        fun Section.asks(words: String, condition: CompanionCondition, fits: List<CardDefinition>, breaks: List<CardDefinition>) = rule("702.139a", words) {
            val friend = companion(condition).also(::register)
            CompanionEligibility.conditionError(friend, fits, minimumDeckSize = 2) shouldBe null
            CompanionEligibility.conditionError(friend, breaks, minimumDeckSize = 2) shouldNotBe null
        }
        asks("something of every card", CompanionCondition.EachCard(Filter.Any.manaValueAtMost(2)), listOf(bear), listOf(bear, giant))
        asks("a bigger deck", CompanionCondition.DeckSizeAboveMinimum(1), listOf(bear, bear, bear), listOf(bear, bear))
        asks("a card type in common", CompanionCondition.ShareACardType(Filter.Nonland), listOf(bear, giant, land()), listOf(bear, spell(gainLife())))
        asks("no two alike", CompanionCondition.DistinctNames(Filter.Nonland), listOf(bear, giant), listOf(bear, bear))
        rule("702.139c", "comes to hand once, for {3}, when you could cast a sorcery", companion = companion(CompanionCondition.DistinctNames(Filter.Creature))) {
            val friend = obj(state.getZone(you.id, Zone.SIDEBOARD).single())
            illegal { you.takes("{2}") { PutCompanionIntoHand(it, friend.id) } }
            you.takes("{3}") { PutCompanionIntoHand(it, friend.id) }
            friend.zone shouldBe Zone.HAND
        }
    }
})
