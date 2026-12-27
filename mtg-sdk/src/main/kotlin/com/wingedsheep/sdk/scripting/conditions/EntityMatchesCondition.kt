package com.wingedsheep.sdk.scripting.conditions

import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Condition: "the [entity] matches [filter]".
 *
 * The single "an entity matches a filter" primitive. It names *which* entity via the shared
 * [EffectTarget] vocabulary and *what* to check via a [GameObjectFilter], replacing the four
 * near-clones that differed only in the entity role:
 *
 * | Old condition                  | EntityMatches form                            |
 * |--------------------------------|-----------------------------------------------|
 * | `SourceMatches(f)`             | `EntityMatches(EffectTarget.Self, f)`         |
 * | `EnchantedPermanentMatches(f)` | `EntityMatches(EffectTarget.EnchantedPermanent, f)` |
 * | `TargetMatchesFilter(f, i)`    | `EntityMatches(EffectTarget.ContextTarget(i), f)`   |
 * | `TriggeringSpellMatchesFilter(f)` | `EntityMatches(EffectTarget.TriggeringEntity, f)`|
 *
 * Card authors should prefer the `Conditions.*` facade helpers (`Conditions.SourceMatches`,
 * `Conditions.SourceIs*`, `Conditions.EnchantedPermanentMatches`, `Conditions.TargetMatchesFilter`,
 * `Conditions.TriggeringSpellMatches`), which build the appropriate [entity]/[filter] pair.
 *
 * **Evaluation by role** (`ConditionEvaluator`): the entity is resolved and matched against
 * projected state. The role also fixes *when* the condition can be answered:
 * - [EffectTarget.Self] — the source permanent; **dual-mode** (resolution *and* static-ability
 *   projection).
 * - [EffectTarget.EnchantedPermanent] / [EffectTarget.EnchantedCreature] /
 *   [EffectTarget.EquippedCreature] — the source's attachment; **dual-mode**.
 * - [EffectTarget.ContextTarget] — a chosen target; **resolution-only** (false under projection,
 *   and false when the chosen target is a player rather than a game object).
 * - [EffectTarget.TriggeringEntity] — the triggering spell; **resolution-only**, matched by its
 *   static cast characteristics (CR 603.4 re-check) so the answer stays correct even after the
 *   spell has left the stack.
 * - [EffectTarget.DiscardedAsCost] — a card discarded to pay this spell's or ability's discard cost;
 *   **resolution-only**, matched against that card's graveyard characteristics (CR 608.2), where it
 *   lives by the time the spell resolves (Grab the Prize, via `Conditions.DiscardedCardMatches`).
 * - [EffectTarget.SacrificedAsCost] — a permanent sacrificed to pay this spell's or ability's cost, or
 *   by an earlier instruction of it; **resolution-only**, matched against the snapshot taken as it was
 *   sacrificed (CR 608.2h): its colors, types, counters and status then, continuous effects included,
 *   and a token as readily as a card (Lyzolda, the Blood Witch, via
 *   `Conditions.SacrificedPermanentMatches`). The `CardLinter` rejects a filter predicate that
 *   snapshot can't answer.
 * - [EffectTarget.RevealedAsCost] — a card revealed from hand to pay this spell's reveal cost;
 *   **resolution-only**, matched against the card where it is now (usually still in hand).
 * - [EffectTarget.LibraryTop] — the current library top; dual-mode, false for an empty library.
 * - [EffectTarget.LinkedExiledCard] — a card exiled with the source (its imprint / "exiled with
 *   this" pile); **dual-mode**, matched against that card's printed characteristics in exile. This
 *   is what lets a [com.wingedsheep.sdk.scripting.ConditionalStaticAbility] be gated on the
 *   imprinted card ("as long as a card exiled with this creature is a creature card" — Duplicant,
 *   via `Conditions.LinkedExiledCardMatches`).
 *
 * Deliberately **not**: a player check (use `Conditions.TargetIsPlayer`) nor a numeric/tracker
 * check (use `Compare` over a `DynamicAmount`). Entity roles other than those listed above are
 * unsupported: the `CardLinter` rejects them at card load
 * (`CardValidationError.UnsupportedEntityMatchesRole`), and the evaluator answers `false` as the
 * defense-in-depth backstop.
 *
 * @property entity Which entity to test.
 * @property filter The filter the entity must match.
 */
@SerialName("EntityMatches")
@Serializable
data class EntityMatches(
    val entity: EffectTarget,
    val filter: GameObjectFilter
) : Condition {
    override val description: String = when (entity) {
        is EffectTarget.Self ->
            if (filter == GameObjectFilter.Any) "if this permanent matches" else "if this ${filter.description}"
        is EffectTarget.EnchantedPermanent, is EffectTarget.EnchantedCreature, is EffectTarget.EquippedCreature ->
            "if ${entity.description} ${verbPhrase(filter.description) ?: "is ${filter.description}"}"
        is EffectTarget.TriggeringEntity ->
            "if it's ${filter.description.ifEmpty { "a matching" }} spell"
        is EffectTarget.DiscardedAsCost ->
            "if the discarded card is ${filter.description}"
        is EffectTarget.SacrificedAsCost ->
            "if the sacrificed permanent ${pastPhrase(filter)}"
        is EffectTarget.RevealedAsCost ->
            "if the revealed card is ${filter.description}"
        is EffectTarget.LinkedExiledCard ->
            "as long as the exiled card is ${filter.description}"
        // "if that creature is a Bear creature" — Oracle's "is a", not "matches".
        else -> filter.description.takeIf { it.isNotBlank() }?.let { f ->
            val article = when {
                f.startsWith("a ") || f.startsWith("an ") -> ""
                f.first().lowercaseChar() in "aeiou" -> "an "
                else -> "a "
            }
            "if ${entity.description} ${verbPhrase(f) ?: "is $article$f"}"
        } ?: "if ${entity.description} matches"
    }

    /** A filter with no noun says what the object has or did: "has the same name as …", "attacked or blocked …". */
    private fun verbPhrase(text: String): String? = when {
        text.startsWith("with ") -> "has ${text.removePrefix("with ")}"
        text.substringBefore(' ') in FINITE_VERBS && ' ' in text -> text
        else -> null
    }

    /** What a permanent that is gone was: "was red", "was an Elf", "had power 4 or greater". */
    private fun pastPhrase(filter: GameObjectFilter): String {
        val text = filter.description
        return when {
            text.startsWith("with ") -> "had ${text.removePrefix("with ")}"
            text.substringBefore(' ') in FINITE_VERBS && ' ' in text -> text
            filter.readsAsAdjective -> "was $text"
            else -> "was ${filter.indefiniteArticle} $text"
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Condition {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }

    private companion object {
        val FINITE_VERBS = setOf("attacked", "blocked", "entered", "was", "became", "had")
    }
}
