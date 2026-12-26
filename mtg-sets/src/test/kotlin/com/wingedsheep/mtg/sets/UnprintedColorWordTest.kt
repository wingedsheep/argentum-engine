package com.wingedsheep.mtg.sets

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty

/**
 * A text-changing effect changes only the words a card prints (CR 612.2), so changing a color word a card
 * doesn't print must leave its script as it was. "Protection from each color", "share a color" and "{U}{U}
 * spent" print none, yet a script can ask about the five colors one at a time: those colors have to be
 * marked `fixedColor`, or spelled as one set of all five. A keyword's token is `TokenTemplateSource.KEYWORD`,
 * since its color stands only in reminder text.
 */
class UnprintedColorWordTest : FunSpec({

    test("a card's script holds no color word its text doesn't print") {
        val offenders = MtgSetCatalog.all.flatMap { it.cards }.distinctBy { it.name }.flatMap { card ->
            val faces = listOfNotNull(card, card.backFace, card.flipSide)
            faces.flatMap { face -> unprinted(face).map { "${card.name}: $it" } }
        }.sorted()
        withClue("Mark these colors fixedColor, or say all five at once:\n${offenders.joinToString("\n")}") {
            offenders.shouldBeEmpty()
        }
    }
})

private val reminder = Regex("\\([^()]*\\)")

/** Each color [card] doesn't print as a word, with the first part of its script that changing the word would change. */
private fun unprinted(card: CardDefinition): List<String> {
    val text = reminder.replace((listOf(card.oracleText) + card.cardFaces.map { it.oracleText }).joinToString("\n"), "")
    val parts = card.keywordAbilities + card.script.parts() + card.cardFaces.flatMap { it.script.parts() }
    return Color.entries.filterNot { Regex("\\b(non-?)?${it.displayName}\\b", RegexOption.IGNORE_CASE).containsMatchIn(text) }
        .mapNotNull { color ->
            parts.firstOrNull { it.applyTextReplacement(Changed(color)) != it }?.let { "${color.displayName.lowercase()} in $it".take(300) }
        }
}

private class Changed(private val word: Color) : TextReplacer {
    override fun replaceCreatureType(subtype: String) = subtype
    override fun replaceSubtype(subtype: Subtype) = subtype
    override fun replaceColor(color: Color) = if (color == word) Color.entries[(word.ordinal + 1) % Color.entries.size] else color
}

private fun CardScript.parts(): List<TextReplaceable<*>> =
    triggeredAbilities + stateTriggeredAbilities + activatedAbilities + staticAbilities + replacementEffects + additionalCosts +
        targetRequirements + kickerTargetRequirements + cleaveTargetRequirements +
        listOfNotNull(spellEffect, kickerSpellEffect, cleaveSpellEffect, overloadSpellEffect, auraTarget, auraCastTarget, selfAlternativeCost)
