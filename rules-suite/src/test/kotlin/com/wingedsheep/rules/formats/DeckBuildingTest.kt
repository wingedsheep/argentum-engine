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

    section("Two commanders") {
        pair("partner", legend("One", KeywordAbility.partner()), legend("Two", KeywordAbility.partner()))
        pair("partner—a shared quality", legend("One", KeywordAbility.partnerNamed("Survivors")), legend("Two", KeywordAbility.partnerNamed("Survivors")))
        pair("partner with a named card", legend("One", KeywordAbility.partnerWith("Two")), legend("Two", KeywordAbility.partnerWith("One")))
        pair("choose a Background", legend("One", KeywordAbility.chooseABackground()), permanent("Legendary Enchantment — Background", name = "Two"))
        pair("Doctor's companion", legend("One", KeywordAbility.doctorsCompanion()), legend("Two", type = "Legendary Creature — Time Lord Doctor"))
        rule("702.124f", "partner abilities of different kinds don't go together") {
            CommanderEligibility.canPair(legend("One", KeywordAbility.partner()), legend("Two", KeywordAbility.partnerNamed("Survivors"))) shouldBe false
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
