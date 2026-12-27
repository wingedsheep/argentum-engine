package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.replaceColorNames
import com.wingedsheep.sdk.scripting.text.replaceTypeWords
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Type, Subtype, and Color Change Effects
// =============================================================================

/**
 * Remove all creature types from a target creature.
 * "Target creature loses all creature types until end of turn"
 */
@SerialName("LoseAllCreatureTypes")
@Serializable
data class LoseAllCreatureTypesEffect(
    val target: EffectTarget,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${target.description} loses all creature types")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }
}

/**
 * Target creature becomes the creature type of your choice until end of turn.
 * This replaces all creature subtypes with the chosen type.
 *
 * @property target The creature to change
 * @property duration How long the type change lasts
 */
@SerialName("BecomeCreatureType")
@Serializable
data class BecomeCreatureTypeEffect(
    val target: EffectTarget,
    val duration: Duration = Duration.EndOfTurn,
    val excludedTypes: List<String> = emptyList()
) : Effect {
    override val description: String = buildString {
        append("${target.description} becomes the creature type of your choice")
        if (excludedTypes.isNotEmpty()) append(" other than ${excludedTypes.joinToString(", ")}")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newExcluded = excludedTypes.replaceTypeWords(replacer)
        return if (newExcluded === excludedTypes) this else copy(excludedTypes = newExcluded)
    }
}

/**
 * Set creature subtypes for a single target creature.
 * "It becomes a Bird Giant." (replaces existing creature subtypes)
 *
 * Creates a floating effect on Layer.TYPE that replaces creature subtypes.
 *
 * @property subtypes The set of subtypes to replace existing creature subtypes with (used when fromChosenValueKey is null)
 * @property target The creature to change
 * @property duration How long the effect lasts
 * @property fromChosenValueKey When non-null, reads the subtype from EffectContext.chosenValues[key]
 *   instead of using the hardcoded [subtypes] field. Used in pipeline compositions where the
 *   subtype is chosen at runtime via ChooseOptionEffect.
 */
@SerialName("SetCreatureSubtypes")
@Serializable
data class SetCreatureSubtypesEffect(
    val subtypes: Set<String> = emptySet(),
    val target: EffectTarget = EffectTarget.Self,
    val duration: Duration = Duration.Permanent,
    val fromChosenValueKey: String? = null
) : Effect {
    override val description: String = buildString {
        if (fromChosenValueKey != null) {
            append("${target.description} becomes the chosen creature type")
        } else {
            append("${target.description} becomes a ${subtypes.joinToString(" ")}")
        }
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSubtypes = subtypes.map { replacer.replaceCreatureType(it) }.toSet()
        return if (newSubtypes != subtypes) copy(subtypes = newSubtypes) else this
    }
}

/**
 * Set creature subtypes for a group of creatures.
 * "Each creature you control becomes a Shade until end of turn."
 *
 * Creates a floating effect on Layer.TYPE that replaces creature subtypes.
 *
 * @property subtypes The set of subtypes to replace existing creature subtypes with
 * @property filter Which creatures are affected
 * @property duration How long the effect lasts
 */
@SerialName("SetGroupCreatureSubtypes")
@Serializable
data class SetGroupCreatureSubtypesEffect(
    val subtypes: Set<String>,
    val filter: GroupFilter = GroupFilter.AllCreaturesYouControl,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${filter.description} become ${subtypes.joinToString(" ")}")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newSubtypes = subtypes.map { replacer.replaceCreatureType(it) }.toSet()
        return if (newFilter !== filter || newSubtypes != subtypes)
            copy(filter = newFilter, subtypes = newSubtypes) else this
    }
}

/**
 * Add a creature subtype to a target in addition to its other types.
 * "Target creature becomes a Zombie in addition to its other types until end of turn."
 *
 * Creates a floating effect on Layer.TYPE that adds the subtype.
 *
 * @property subtype The creature subtype to add (e.g., "Zombie", "Warrior")
 * @property target Which entity to modify
 * @property duration How long the effect lasts
 * @property fromChosenValueKey When non-null, reads the subtype from EffectContext.chosenValues[key]
 *   instead of using the hardcoded [subtype] field.
 */
@SerialName("AddCreatureType")
@Serializable
data class AddCreatureTypeEffect(
    val subtype: String = "",
    val target: EffectTarget = EffectTarget.Self,
    val duration: Duration = Duration.Permanent,
    val fromChosenValueKey: String? = null
) : Effect {
    override val description: String = buildString {
        if (fromChosenValueKey != null) {
            append("${target.description} becomes the chosen creature type in addition to its other types")
        } else {
            append("${target.description} becomes a $subtype in addition to its other types")
        }
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSubtype = replacer.replaceCreatureType(subtype)
        return if (newSubtype != subtype) copy(subtype = newSubtype) else this
    }
}

/**
 * Add a subtype to a target permanent (any type — creature, land, etc.).
 * "Target land becomes the basic land type of your choice in addition to its other types."
 *
 * This is a general-purpose version of AddCreatureTypeEffect that doesn't check
 * if the target is a creature. Use this for adding land subtypes or any non-creature subtypes.
 *
 * @property subtype The subtype to add (static value)
 * @property target Which permanent to modify
 * @property duration How long the effect lasts
 * @property fromChosenValueKey If set, reads the subtype from EffectContext.chosenValues instead of [subtype]
 * @property fixedWord The text doesn't print [subtype], as one of the five of "all basic land types", so a text
 *   change leaves it (CR 612.2)
 */
@SerialName("AddSubtype")
@Serializable
data class AddSubtypeEffect(
    val subtype: String = "",
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.EndOfTurn,
    val fromChosenValueKey: String? = null,
    val fixedWord: Boolean = false
) : Effect {
    override val description: String = buildString {
        if (fromChosenValueKey != null) {
            append("${target.description} becomes the chosen type in addition to its other types")
        } else {
            append("${target.description} gains $subtype in addition to its other types")
        }
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSubtype = if (fixedWord) subtype else replacer.replaceCreatureType(subtype)
        return if (newSubtype != subtype) copy(subtype = newSubtype) else this
    }
}

/**
 * Set a target land's basic land subtype, replacing all of its existing land
 * subtypes (Rule 305.7). The one-shot counterpart to the `SetEnchantedLandType`
 * static ability used by auras like Sea's Claim.
 *
 * "Target land becomes the basic land type of your choice until end of turn."
 *
 * Unlike [AddSubtypeEffect], this does NOT keep the land's other land types — the
 * land loses the mana abilities granted by its old types and gains those of the new one.
 *
 * @property landType The basic land type to set (static value, e.g. "Island")
 * @property target Which land to modify
 * @property duration How long the type change lasts
 * @property fromChosenValueKey If set, reads the land type from EffectContext.chosenValues
 *   instead of [landType] (pair with a `ChooseOptionEffect(OptionType.BASIC_LAND_TYPE)`)
 */
@SerialName("SetLandType")
@Serializable
data class SetLandTypeEffect(
    val landType: String = "",
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.EndOfTurn,
    val fromChosenValueKey: String? = null
) : Effect {
    override val description: String = buildString {
        append(target.description)
        if (fromChosenValueKey != null) {
            append(" becomes the basic land type of your choice")
        } else {
            append(" becomes a $landType")
        }
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newLandType = replacer.replaceCreatureType(landType)
        return if (newLandType != landType) copy(landType = newLandType) else this
    }
}

/**
 * Add a card type to a target permanent.
 * "That creature becomes an artifact in addition to its other types."
 *
 * Creates a floating effect on Layer.TYPE with AddType modification.
 * Unlike AnimateLandEffect, this does NOT set P/T — it only adds the type.
 *
 * @property cardType The card type to add (e.g., "ARTIFACT", "CREATURE"). Also accepts a
 *   *supertype* — "LEGENDARY" for Origin of Spider-Man's "it becomes a legendary Spider Hero" —
 *   since the engine projects supertypes into the same type set; there is no separate
 *   AddSupertypeEffect and none is needed.
 * @property target The permanent to modify
 * @property duration How long the type change lasts (default: Permanent)
 */
@SerialName("AddCardType")
@Serializable
data class AddCardTypeEffect(
    val cardType: String,
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.Permanent
) : Effect {
    override val description: String =
        "${target.description} becomes a${if (cardType.startsWith("A", ignoreCase = true)) "n" else ""} ${cardType.lowercase()} in addition to its other types"
}

/**
 * Change color for a group of creatures.
 * "Each creature you control becomes black until end of turn."
 *
 * Creates a floating effect on Layer.COLOR that sets colors.
 *
 * @property colors The set of color names to set (replaces existing colors)
 * @property filter Which creatures are affected
 * @property duration How long the effect lasts
 */
@SerialName("ChangeGroupColor")
@Serializable
data class ChangeGroupColorEffect(
    val colors: Set<String>,
    val filter: GroupFilter = GroupFilter.AllCreaturesYouControl,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${filter.description} become ${colors.joinToString(", ") { it.lowercase() }}")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newColors = colors.replaceColorNames(replacer)
        return if (newFilter !== filter || newColors != colors) copy(filter = newFilter, colors = newColors) else this
    }
}

/**
 * Replace the colors of a single target with the specified set until the duration expires.
 * "Target creature you control becomes all colors until end of turn."
 *
 * Creates a Layer-5 floating effect on the resolved target. An empty [colors] set turns the
 * target colorless. Use [com.wingedsheep.sdk.core.Color] entries (".name") to populate the set.
 *
 * @property target Which entity to recolor
 * @property colors The colors to replace existing colors with
 * @property duration How long the color change lasts
 */
@SerialName("ChangeColor")
@Serializable
data class ChangeColorEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val colors: Set<String>,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append(target.description)
        append(" becomes ")
        if (colors.isEmpty()) append("colorless")
        else if (colors.size == 5) append("all colors")
        else append(colors.joinToString(", ") { it.lowercase() })
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newColors = colors.replaceColorNames(replacer)
        return if (newColors != colors) copy(colors = newColors) else this
    }
}

/**
 * Add one or more colors to a single target, in addition to its existing colors.
 * "It becomes a black Demon in addition to its other colors and types." (Possessed Goat)
 *
 * Creates a Layer-5 (COLOR) floating effect with an additive `AddColor` modification — unlike
 * [ChangeColorEffect], the target keeps its other colors. The one-shot, ability-applied
 * counterpart to the [com.wingedsheep.sdk.scripting.GrantColor] static ability (used by auras
 * like Deep Freeze). Pair with [AddCreatureTypeEffect] / [AddCardTypeEffect] to model
 * "becomes a [color] [type] in addition to its other colors and types".
 *
 * @property target Which entity to add colors to
 * @property colors The colors to add (use [com.wingedsheep.sdk.core.Color] entries' `.name`)
 * @property duration How long the color addition lasts (default: Permanent)
 */
@SerialName("AddColor")
@Serializable
data class AddColorEffect(
    val colors: Set<String>,
    val target: EffectTarget = EffectTarget.Self,
    val duration: Duration = Duration.Permanent
) : Effect {
    override val description: String = buildString {
        append(target.description)
        append(" becomes ")
        append(colors.joinToString(", ") { it.lowercase() })
        append(" in addition to its other colors")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newColors = colors.replaceColorNames(replacer)
        return if (newColors != colors) copy(colors = newColors) else this
    }
}

/**
 * Choose a color and store that choice on a target permanent.
 *
 * Used by permanents that make a color choice during resolution, rather than as
 * they enter, and then have static abilities reading the chosen color.
 */
@SerialName("ChooseColorForTarget")
@Serializable
data class ChooseColorForTargetEffect(
    val target: EffectTarget = EffectTarget.Self,
    val prompt: String = "Choose a color"
) : Effect {
    override val description: String = prompt
}

/**
 * Replace the target's colors with the color(s) chosen earlier in this resolution (read from
 * `EffectContext.chosenColors`, falling back to the single `chosenColor`). Must run inside a
 * [ChooseColorThenEffect] block. Models "target ... becomes the color of your choice" (Blind Seer)
 * and, under a multi-color [ChooseColorThenEffect.maxColors], "the color or colors of your
 * choice" (Quickchange).
 *
 * The target may be a permanent on the battlefield or a spell on the stack — the Layer-5
 * color projection applies the change in both zones (gap #11).
 *
 * @property target Which spell/permanent is recolored
 * @property duration How long the color change lasts
 */
@SerialName("ChangeColorToChosen")
@Serializable
data class ChangeColorToChosenEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${target.description} becomes the color of your choice")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }
}

/**
 * Make the target become the color the controller picked when activating a
 * mana ability that produces one mana of any color (i.e. the value supplied via
 * [com.wingedsheep.engine.handlers.EffectContext.manaColorChoice]).
 *
 * Pairs with [AddManaOfChoiceEffect] inside a [CompositeEffect] so that the
 * same color choice powers both the mana produced and the temporary color
 * change. If no color was chosen at activation, no effect is created.
 *
 * Creates a floating Layer 5 effect that replaces the target's colors for
 * [duration].
 */
@SerialName("BecomeChosenManaColor")
@Serializable
data class BecomeChosenManaColorEffect(
    val target: EffectTarget = EffectTarget.Self,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${target.description} becomes that color")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }
}

/**
 * Change the text of target spell or permanent by replacing all instances of one
 * creature type with another.
 * (This effect lasts indefinitely.)
 *
 * Used by Artificial Evolution. Resolution involves two player decisions:
 * 1. Choose the creature type to replace (FROM)
 * 2. Choose the replacement creature type (TO)
 *
 * @param excludedTypes Creature types that cannot be chosen as the replacement (TO) type.
 *   For Artificial Evolution this is listOf("Wall"). Other cards may have no restriction.
 * @param replacementType A fixed replacement (TO) type — "replacing all instances of one creature
 *   type with Vampire" (New Blood). The player then picks only the FROM type. Can't be combined
 *   with [excludedTypes].
 *
 * The executor adds a TextReplacementComponent to the target entity.
 */
@SerialName("ChangeCreatureTypeText")
@Serializable
data class ChangeCreatureTypeTextEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val excludedTypes: List<String> = emptyList(),
    val replacementType: String? = null
) : Effect {
    init {
        require(replacementType == null || excludedTypes.isEmpty()) {
            "A fixed replacement type can't be combined with excluded types"
        }
        require(replacementType == null || replacementType in Subtype.ALL_CREATURE_TYPES) {
            "Unknown creature type: $replacementType"
        }
    }

    override val description: String = buildString {
        append("Change the text of ${target.description} by replacing all instances of one creature type with ")
        append(replacementType ?: "another")
        append(".")
        if (excludedTypes.isNotEmpty()) {
            append(" The new creature type can't be ${excludedTypes.joinToString(" or ")}.")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newExcluded = excludedTypes.replaceTypeWords(replacer)
        val newReplacement = replacementType?.let(replacer::replaceCreatureType)
        return if (newExcluded === excludedTypes && newReplacement == replacementType) this
        else copy(excludedTypes = newExcluded, replacementType = newReplacement)
    }
}

/** Categories of words a text-changing effect lets its controller choose. */
@Serializable
enum class TextWordCategory { COLOR_WORD, BASIC_LAND_TYPE }

/**
 * Replace all instances of a chosen word with a different word in the same category.
 * [categories] defines the legal choices; [duration] controls their lifetime.
 * Choices are made together at resolution, even when neither word appears on the target.
 */
@SerialName("ChangeWordInText")
@Serializable
data class ChangeWordInTextEffect(
    val categories: Set<TextWordCategory>,
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    init { require(categories.isNotEmpty()) { "At least one text-word category is required" } }

    override val description: String = buildString {
        append("Change the text of ${target.description} by replacing all instances of ")
        append(TextWordCategory.entries.filter { it in categories }.joinToString(" or ") {
            when (it) {
                TextWordCategory.COLOR_WORD -> "one color word with another"
                TextWordCategory.BASIC_LAND_TYPE -> "one basic land type with another"
            }
        })
        if (duration is Duration.EndOfTurn) append(" until end of turn")
        append(".")
    }
}
