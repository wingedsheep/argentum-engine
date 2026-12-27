package com.wingedsheep.engine.state.components.identity

import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.BecomesCopyAsTransforms
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.replaceColorWords

/**
 * The replacement effects of the card [entrantId] enters as, in its words as it will exist on the
 * battlefield (CR 614.12): a permanent spell keeps the change it had, and a text change that reaches
 * every permanent reaches it already. The printed list when nothing changes its text.
 *
 * [entrantId] is null for a token that hasn't been created yet, which nothing can have changed by itself.
 */
fun CardDefinition?.entryReplacements(state: GameState, entrantId: EntityId?): List<ReplacementEffect> {
    val printed = this?.script?.replacementEffects.orEmpty()
    if (printed.isEmpty()) return printed
    val replacer = (if (entrantId == null) TextChanges.forNewObject(state) else TextChanges.forSpell(state, entrantId))
        ?: return printed
    val changed = printed.map { it.ownText(replacer) }
    return if (changed.indices.all { changed[it] === printed[it] }) printed else changed
}

/**
 * The "as this enters, choose …" replacements [entrantId] actually makes: every [EntersWithChoice] of
 * [entryReplacements] whose own `condition` holds for it. Every entry path asks through here, so a
 * conditional choice (Tizerus Charger's "escapes with your choice of …") can't be offered on a path
 * that forgot to check.
 */
fun CardDefinition?.entryChoices(
    state: GameState,
    entrantId: EntityId,
    controllerId: EntityId,
    conditions: ConditionEvaluator,
): List<EntersWithChoice> = entryReplacements(state, entrantId).filterIsInstance<EntersWithChoice>().filter { choice ->
    choice.condition?.let {
        conditions.evaluate(state, it, EffectContext(sourceId = entrantId, controllerId = controllerId))
    } ?: true
}

/**
 * This effect of a permanent as that permanent's text reads. What a copy effect of its own adds becomes
 * part of the permanent, whose text change is applied when that is read, so here it keeps its words.
 * Colors are the exception: once given they are no longer words.
 */
fun ReplacementEffect.ownText(replacer: TextReplacer): ReplacementEffect {
    val changed = applyTextReplacement(replacer)
    return when {
        changed === this -> this
        this is EntersAsCopy -> (changed as EntersAsCopy).copy(
            additionalSubtypes = additionalSubtypes,
            additionalKeywords = additionalKeywords,
            exceptions = exceptions.withColorWords(replacer),
            conditionalExceptions = conditionalExceptions.zip(changed.conditionalExceptions) { printed, new ->
                new.copy(exceptions = printed.exceptions.withColorWords(replacer))
            },
        )
        this is BecomesCopyAsTransforms ->
            (changed as BecomesCopyAsTransforms).copy(exceptions = exceptions.withColorWords(replacer))
        else -> changed
    }
}

private fun CopyExceptions.withColorWords(replacer: TextReplacer): CopyExceptions = copy(
    addedColors = addedColors.replaceColorWords(replacer),
    overrideColors = overrideColors?.replaceColorWords(replacer),
    conditional = conditional.map { it.copy(exceptions = it.exceptions.withColorWords(replacer)) },
)
