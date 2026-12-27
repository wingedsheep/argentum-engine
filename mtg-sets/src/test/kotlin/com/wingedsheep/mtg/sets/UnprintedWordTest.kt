package com.wingedsheep.mtg.sets

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldBeSingleton

/**
 * A text-changing effect changes only the words a card prints (CR 612.2), so changing a color word or a basic
 * land type a card doesn't print must leave its script as it was. "Protection from each color", "share a
 * color", "{U}{U} spent", "every basic land type" and "all landwalk abilities" print none, yet a script can ask
 * about the five one at a time: each then has to be marked `fixedColor` or `fixedWord`, or the five said as one
 * set. A token whose characteristics stand only in reminder text is `TokenTemplateSource.NOT_PRINTED`.
 */
class UnprintedWordTest : FunSpec({

    val faces = MtgSetCatalog.all.flatMap { it.cards }.distinctBy { it.name }
        .flatMap { listOfNotNull(it, it.backFace, it.flipSide) }

    test("a card's script holds no color word its text doesn't print") {
        faces.shouldPrint(Color.entries.map { it.displayName })
    }

    test("a card's script holds no basic land type its text doesn't print") {
        faces.shouldPrint(basicLandTypes)
    }

    test("a longer word doesn't print the color word it starts with") {
        val reducer = card("Test Reducer") {
            typeLine = "Instant"
            oracleText = "The next spell you cast costs {1} less. Then redistribute what was reduced."
            spell { effect = Effects.Destroy(target(TargetFilter.Creature.withColor(Color.RED))) }
        }
        listOf(reducer).unprinted(listOf("Red")).shouldBeSingleton()
    }
})

private val basicLandTypes = Subtype.ALL_BASIC_LAND_TYPES.toList()

private val reminder = Regex("\\([^()]*\\)")

private fun List<CardDefinition>.shouldPrint(words: List<String>) {
    val offenders = unprinted(words)
    withClue("Mark these words fixed, or say all five at once:\n${offenders.joinToString("\n")}") { offenders.shouldBeEmpty() }
}

/** Each of [words] a card doesn't print, with the first part of its script that changing the word would change. */
private fun List<CardDefinition>.unprinted(words: List<String>): List<String> = flatMap { card ->
    val text = reminder.replace((listOf(card.oracleText) + card.cardFaces.map { it.oracleText }).joinToString("\n"), "")
    val parts = card.keywordAbilities + listOfNotNull(card.creatureStats) + card.script.parts() + card.cardFaces.flatMap { it.script.parts() }
    // "nonwhite", "Forests", "swampwalk" and "plainscycling" all hold the word; "reduce" doesn't hold "red".
    words.filterNot { Regex("\\b(non-?)?$it" + if (it in basicLandTypes) "" else "\\b", RegexOption.IGNORE_CASE).containsMatchIn(text) }.mapNotNull { word ->
        parts.firstOrNull { it.applyTextReplacement(Changed(word)) != it }?.let { "${card.name}: $word in $it".take(300) }
    }
}.sorted()

/** Changes [word], a color word or a basic land type, to the next of its kind. */
private class Changed(private val word: String) : TextReplacer {
    override fun replaceCreatureType(subtype: String) =
        if (subtype.equals(word, ignoreCase = true) && word in basicLandTypes) basicLandTypes.after(word) else subtype
    override fun replaceSubtype(subtype: Subtype) = Subtype(replaceCreatureType(subtype.value))
    override fun replaceColor(color: Color) = if (color.displayName == word) Color.entries.after(color) else color
}

private fun <T> List<T>.after(item: T): T = this[(indexOf(item) + 1) % size]

private fun CardScript.parts(): List<TextReplaceable<*>> =
    triggeredAbilities + stateTriggeredAbilities + activatedAbilities + staticAbilities + replacementEffects + additionalCosts +
        targetRequirements + kickerTargetRequirements + cleaveTargetRequirements + castRestrictions + castTimeCaptures +
        sagaChapters.flatMap { listOfNotNull(it.effect, it.targetRequirement) + it.additionalTargetRequirements } +
        classLevels.flatMap { it.triggeredAbilities + it.staticAbilities + it.activatedAbilities + it.replacementEffects } +
        listOfNotNull(
            spellEffect, kickerSpellEffect, cleaveSpellEffect, overloadSpellEffect, auraTarget, auraCastTarget, selfAlternativeCost,
            cantBeCounteredIf, conditionalFlash, castManaSources, xMaximum, xDefinedByOpponent, openingHandReveal,
            beginOnBattlefield?.onlyIf, beginOnBattlefield?.then,
        )
