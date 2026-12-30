package com.wingedsheep.assay.grammar

import com.wingedsheep.assay.syntax.ParseOutcome
import com.wingedsheep.assay.syntax.parseLine
import com.wingedsheep.assay.syntax.printLine
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The conditional static: which permanent a sentence is about, which one its pronoun is, and which of
 * the two printed orders comes back.
 *
 * The order is the part a corpus gate cannot judge — either order round-trips through its own rule — so
 * the canonical one is asserted per subject, and the negative cases pin the model shapes that no single
 * sentence says.
 */
class ConditionalStaticsTest : StringSpec({

    fun fragment(line: String): CardFragment =
        Grammar.abilityLine.parseLine(line).shouldBeInstanceOf<ParseOutcome.Accepted<CardFragment>>().value

    fun statics(line: String) = fragment(line).script.staticAbilities

    fun roundTrips(line: String) {
        Grammar.abilityLine.printLine(fragment(line)) shouldBe line
    }

    fun String.printsAs(line: String) {
        Grammar.abilityLine.printLine(fragment(this)) shouldBe line
    }

    fun prints(vararg abilities: StaticAbility): String? =
        Grammar.abilityLine.printLine(CardFragment(script = CardScript(staticAbilities = abilities.toList())))

    fun under(condition: Condition, vararg abilities: StaticAbility): List<StaticAbility> =
        abilities.map { ConditionalStaticAbility(it, condition) }

    val source = GroupFilter.source()
    val attached = GroupFilter.attachedCreature()
    val yours = GroupFilter(GameObjectFilter.Creature.youControl())

    // Skyhunter Cub, Giant Tortoise, Pelt Collector.
    "the source's own state names it in the first clause and says it in the second" {
        val equipped = Conditions.SourceMatches(GameObjectFilter.Any.equipped())
        statics("As long as ~ is equipped, it gets +1/+1 and has flying.") shouldBe
            under(equipped, ModifyStats(1, 1, source), GrantKeyword(Keyword.FLYING, source))
        statics("As long as ~ has three or more +1/+1 counters on it, it has trample.") shouldBe
            under(
                Conditions.SourceCounterCountAtLeast(CounterType.PLUS_ONE_PLUS_ONE, 3),
                GrantKeyword(Keyword.TRAMPLE, source),
            )
        "As long as ~ is equipped, it gets +1/+1 and has flying."
            .printsAs("~ gets +1/+1 and has flying as long as it's equipped.")
        roundTrips("~ gets +0/+3 as long as it's untapped.")
        roundTrips("~ can't block as long as it has a +1/+1 counter on it.")
        roundTrips("~ has hexproof as long as it entered this turn.")
    }

    // Scourge of the Nobilis, Butcher's Cleaver, Akki War Paint: after "enchanted creature is …" the
    // pronoun is the host, so the statics land on the attachment and never on the source.
    "a condition about the host makes the pronoun the host" {
        statics("As long as enchanted creature is red, it gets +1/+1.") shouldBe
            under(
                Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.RED)),
                ModifyStats(1, 1, attached),
            )
        roundTrips("As long as enchanted creature is red, it gets +1/+1 and has haste.")
        roundTrips("As long as enchanted creature is a Human, it has lifelink.")
        roundTrips("As long as enchanted creature is an Elf, it has lifelink.")
        roundTrips("As long as enchanted creature is legendary, it has hexproof.")
        roundTrips("As long as enchanted permanent is a creature, it gets +2/+1.")
    }

    "the source and the attached creature print the condition last, a group prints it first" {
        "As long as you control an artifact, ~ has flying.".printsAs("~ has flying as long as you control an artifact.")
        "As long as you control an artifact, enchanted creature gets +2/+2."
            .printsAs("Enchanted creature gets +2/+2 as long as you control an artifact.")
        "Creatures you control get +1/+1 as long as you've completed a dungeon."
            .printsAs("As long as you've completed a dungeon, creatures you control get +1/+1.")
        "Other creatures you control have haste as long as you've completed a dungeon."
            .printsAs("As long as you've completed a dungeon, other creatures you control have haste.")
        statics("As long as ~ is untapped, creatures you control get +0/+2.") shouldBe
            under(Conditions.SourceIsUntapped, ModifyStats(0, 2, yours))
        roundTrips("As long as ~ is untapped, creatures you control get +0/+2.")
    }

    // Freewind Equenaut: the quotation carries the sentence's only full stop when it comes last.
    "a granted ability is aimed at the subject and closes the sentence itself" {
        val line = "~ has \"{T}: Draw a card.\" as long as it's enchanted."
        val granted = statics(line).single().shouldBeInstanceOf<ConditionalStaticAbility>().ability
        granted.shouldBeInstanceOf<GrantActivatedAbility>().filter shouldBe source
        roundTrips(line)
        "As long as ~ is enchanted, it has \"{T}: Draw a card.\"".printsAs(line)
    }

    "your turn is a clause of its own, for every subject" {
        statics("During your turn, ~ has first strike.") shouldBe
            under(Conditions.IsYourTurn, GrantKeyword(Keyword.FIRST_STRIKE, source))
        roundTrips("During your turn, ~ has first strike.")
        roundTrips("During your turn, creatures you control get +1/+0 and have trample.")
        roundTrips("During your turn, enchanted creature has flying.")
        roundTrips("During turns other than yours, ~ gets +0/+2.")
        "As long as it's your turn, ~ has first strike.".printsAs("During your turn, ~ has first strike.")
    }

    // A cost modification has its own gate, and the SDK refuses one inside a ConditionalStaticAbility.
    "a spell cost under the turn clause stays the cost family's" {
        statics("During your turn, spells you cast cost {1} less to cast.").single()
            .shouldBeInstanceOf<ModifySpellCost>()
    }

    // Druid's Familiar, Elgaud Shieldmate: the pairing is the group's scope, not a condition.
    "a soulbond pair is a group, spelled one at a time or together" {
        statics("As long as ~ is paired with another creature, each of those creatures gets +2/+2.") shouldBe
            listOf(ModifyStats(2, 2, GroupFilter.soulbondPair()))
        roundTrips("As long as ~ is paired with another creature, each of those creatures gets +2/+2.")
        "As long as ~ is paired with another creature, both creatures have reach."
            .printsAs("As long as ~ is paired with another creature, each of those creatures has reach.")
    }

    // Erebos, God of the Dead; Xenagos, God of Revels.
    "devotion reads one colour or two" {
        roundTrips("As long as your devotion to black is less than five, ~ isn't a creature.")
        roundTrips("As long as your devotion to red and green is less than seven, ~ isn't a creature.")
    }

    "every new condition prints what it parses" {
        listOf(
            "you have no cards in hand",
            "you have seven or more cards in hand",
            "you have one or fewer cards in hand",
            "you have the city's blessing",
            "you're the monarch",
            "you have an enduring story",
            "you've completed a dungeon",
            "you've committed a crime this turn",
            "you've drawn two or more cards this turn",
            "you have 25 or more life",
            "you have 5 or less life",
            "an opponent has 10 or less life",
            "an opponent has eight or more cards in their graveyard",
            "two or more nonland permanents entered the battlefield under your control this turn",
            "you control another artifact",
            "there is a land card in your graveyard",
        ).forEach { roundTrips("~ has flying as long as $it.") }
        "~ has flying as long as there's a Lesson card in your graveyard."
            .printsAs("~ has flying as long as there is a Lesson card in your graveyard.")
    }

    "abilities one sentence cannot say together refuse to print" {
        val tapped = Conditions.SourceIsTapped
        val untapped = Conditions.SourceIsUntapped
        // Two conditions.
        prints(*(under(tapped, ModifyStats(1, 1, source)) + under(untapped, GrantKeyword(Keyword.FLYING, source))).toTypedArray()) shouldBe null
        // Two subjects.
        prints(*under(tapped, ModifyStats(1, 1, source), GrantKeyword(Keyword.FLYING, attached)).toTypedArray()) shouldBe null
        // One half gated and the other not.
        prints(ConditionalStaticAbility(ModifyStats(1, 1, source), tapped), GrantKeyword(Keyword.FLYING, source)) shouldBe null
        // The grant before the pump.
        prints(*under(tapped, GrantKeyword(Keyword.FLYING, source), ModifyStats(1, 1, source)).toTypedArray()) shouldBe null
        prints(*under(tapped, CantBeBlocked(source)).toTypedArray()) shouldBe "~ can't be blocked as long as it's tapped."
    }

    // The scope is part of the set: a pair has a battlefield group's base filter and is not one.
    "a lord sentence refuses a group with a scope of its own" {
        val pair = GroupFilter.soulbondPair()
        prints(GrantKeyword(Keyword.REACH, pair)) shouldBe
            "As long as ~ is paired with another creature, each of those creatures has reach."
        prints(GrantKeyword(Keyword.REACH, pair.copy(scope = com.wingedsheep.sdk.scripting.filters.unified.Scope.ChosenCreature))) shouldBe null
    }
})
