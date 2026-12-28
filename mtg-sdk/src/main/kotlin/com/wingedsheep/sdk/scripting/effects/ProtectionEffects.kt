package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Protection Effects
// =============================================================================

/**
 * Choose a color, then run [then] with the chosen color exposed on the
 * [com.wingedsheep.sdk.scripting.targets.EffectTarget] context. Atomic effects under
 * [then] (e.g., [GrantHexproofFromChosenColorEffect]) read the color from context
 * to apply per-color modifications.
 *
 * Use this combinator instead of inventing a new monolithic "choose color, then do
 * X+Y+Z" effect for every card. Compose with [CompositeEffect] when [then] is a
 * sequence of grants.
 */
@SerialName("ChooseColorThen")
@Serializable
data class ChooseColorThenEffect(
    val then: Effect,
    val prompt: String = "Choose a color",
    /**
     * How many distinct colors the player may pick. `1` (the default) is the ordinary
     * "choose a color". A larger value makes it "the color **or colors** of your choice" — any
     * nonempty set of up to [maxColors] colors (Quickchange; per its ruling colorless is not a
     * choice, so at least one color is always picked). The whole set reaches [then] as
     * `EffectContext.chosenColors`; `chosenColor` carries one of them for single-color atoms.
     */
    val maxColors: Int = 1,
    /**
     * Who picks the color. [Chooser.Controller] (the default) is the ordinary "of your choice";
     * [Chooser.ControllerOfTarget] is "of its controller's choice" (Pale Wayfarer: "Target creature
     * gains protection from the color of its controller's choice") — the target creature's
     * controller decides, which may be an opponent of the ability's controller. Any [Chooser] works; the engine resolves it the way every
     * chooser-carrying effect does ([Chooser.Opponent] asks the controller which opponent decides
     * in multiplayer).
     */
    val chooser: Chooser = Chooser.Controller
) : Effect {
    init {
        require(maxColors >= 1) { "ChooseColorThenEffect.maxColors must be at least 1" }
    }

    override val description: String = buildString {
        append(
            when (chooser) {
                Chooser.Controller -> "Choose"
                Chooser.ControllerOfTarget -> "Its controller chooses"
                Chooser.Opponent -> "An opponent chooses"
                Chooser.TargetPlayer -> "Target player chooses"
                Chooser.SourceController -> "Its source's controller chooses"
                Chooser.DefendingPlayer -> "Defending player chooses"
                Chooser.TriggeringPlayer -> "That player chooses"
                else -> "A player chooses"
            }
        )
        append(if (maxColors > 1) " one or more colors. " else " a color. ")
        append(then.description)
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newThen = then.applyTextReplacement(replacer)
        return if (newThen !== then) copy(then = newThen) else this
    }
}

/**
 * Grant "hexproof from the chosen color" to a target. Must run inside a
 * [ChooseColorThenEffect] — the executor reads the chosen color from the
 * effect context. Resolves to a `HEXPROOF_FROM_<COLOR>` keyword grant.
 */
@SerialName("GrantHexproofFromChosenColor")
@Serializable
data class GrantHexproofFromChosenColorEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${target.description} gains hexproof from the chosen color")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }
}

/**
 * Grant "protection from the chosen color" to a target. Must run inside a
 * [ChooseColorThenEffect] — the executor reads the chosen color from the
 * effect context. Resolves to a `PROTECTION_FROM_<COLOR>` keyword grant on a permanent, or to
 * player protection from that color when [target] is a player (Faith's Shield's fateful hour:
 * "you and each permanent you control gain protection from the color of your choice").
 */
@SerialName("GrantProtectionFromChosenColor")
@Serializable
data class GrantProtectionFromChosenColorEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${target.description} gains protection from the chosen color")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }
}

/**
 * Grant "protection from the card type of your choice" to a target (CR 702.16).
 *
 * The executor presents a [com.wingedsheep.sdk.scripting] choose-option decision over the
 * meaningfully-protectable card types (Artifact, Creature, Enchantment, Instant, Land,
 * Planeswalker, Sorcery, Battle) and, on response, grants a floating
 * `PROTECTION_FROM_CARDTYPE_<TYPE>` keyword for [duration]. This is the card-type analogue of
 * [GrantProtectionFromChosenColorEffect] — used by Pippin, Guard of the Citadel.
 *
 * Unlike the chosen-color family this effect is self-contained (it owns its choice), because
 * the card-type option set is fixed and shared, so there is no general "choose card type, then
 * run X" combinator to compose under.
 *
 * @property target The creature to protect (defaults to the ability's first target).
 * @property duration How long the protection lasts (defaults to end of turn).
 */
@SerialName("GrantProtectionFromChosenCardType")
@Serializable
data class GrantProtectionFromChosenCardTypeEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${target.description} gains protection from the card type of your choice")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    companion object {
        /** Meaningfully-protectable card types presented as the fixed choice set (CR 205.2a). */
        val PROTECTABLE_CARD_TYPES: List<String> = listOf(
            "Artifact", "Creature", "Enchantment", "Instant",
            "Land", "Planeswalker", "Sorcery", "Battle"
        )
    }
}

/**
 * Grant "protection from colorless or from the color of your choice" to a target (CR 702.16).
 *
 * The colour-axis sibling of [GrantProtectionFromChosenCardTypeEffect], self-contained for the same
 * reason: the choice set is fixed — Colorless plus the five colors — and colorless is not a color
 * (CR 105.4), so the ordinary [ChooseColorThenEffect] can't offer it. The executor presents a
 * choose-option decision and, on response, grants a floating `PROTECTION_FROM_<COLOR>` or
 * `PROTECTION_FROM_COLORLESS` keyword for [duration]. Protection from colorless matches any source
 * with no colors — artifacts, Eldrazi, colorless spells and abilities of colorless sources — at
 * every protection read site (targeting, attaching, blocking, damage). Angelic Intervention.
 *
 * @property target The permanent to protect (defaults to the ability's first target).
 * @property duration How long the protection lasts (defaults to end of turn).
 */
@SerialName("GrantProtectionFromColorlessOrChosenColor")
@Serializable
data class GrantProtectionFromColorlessOrChosenColorEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${target.description} gains protection from colorless or from the color of your choice")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }
}

/**
 * Grant a **player** protection from [scope] (CR 702.16) for [duration].
 *
 * The player-level counterpart of the creature protection statics — used by
 * The One Ring ("you gain protection from everything until your next turn").
 * The executor adds/merges a
 * [com.wingedsheep.engine.state.components.player.PlayerProtectionComponent] on the
 * target player; the targeting and damage systems consult it so the player can't be
 * targeted by, or dealt damage from, sources matching [scope].
 *
 * [scope] is any [ProtectionScope] — `Everything` (The One Ring), a single color,
 * `EachOpponent`, etc. Multiple grants stack (each appends to the player's scope list).
 *
 * With [fromPlayer] the quality is a player instead of [scope], and [target] may also be a permanent,
 * which then gains the protection as an ability (Guardian Archon, Eon Frolicker).
 *
 * @property target Who or what to protect (defaults to the controller).
 * @property scope The quality protected from.
 * @property duration How long the protection lasts; `UntilYourNextTurn` for The One Ring.
 */
@SerialName("GrantPlayerProtection")
@Serializable
data class GrantPlayerProtectionEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val scope: ProtectionScope = ProtectionScope.Everything,
    val duration: Duration = Duration.UntilYourNextTurn,
    val fromPlayer: EffectTarget? = null,
) : Effect {
    init {
        require(fromPlayer == null || scope == ProtectionScope.Everything)
        // A one-shot grant has no permanent whose entry choice it could read.
        require(scope !is ProtectionScope.ChosenCardType) { "GrantPlayerProtection can't take a chosen card type" }
        require(scope !is ProtectionScope.ChosenSubtype) { "GrantPlayerProtection can't take a chosen subtype" }
        require(scope !is ProtectionScope.ChosenCardName) { "GrantPlayerProtection can't take a chosen card name" }
        require(scope.protectsPlayers()) { "A player can't have protection from $scope" }
    }

    override val description: String = buildString {
        append(target.description)
        append(if (target == EffectTarget.Controller) " gain protection from " else " gains protection from ")
        append(fromPlayer?.description ?: scope.protectionDescription())
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newScope = scope.applyTextReplacement(replacer)
        return if (newScope !== scope) copy(scope = newScope) else this
    }
}

/**
 * Whether player protection can be from this quality. Protection asks about the *source* object, and
 * an ability kind isn't a quality of one, so the engine has no reading of it for a player. Nor does
 * it read "spells of a card type" there: only a permanent's one-shot grant carries that.
 */
fun ProtectionScope.protectsPlayers(): Boolean = when (this) {
    ProtectionScope.ActivatedAbilities, ProtectionScope.TriggeredAbilities -> false
    is ProtectionScope.CardType -> !spellsOnly
    is ProtectionScope.Color, is ProtectionScope.Colors, is ProtectionScope.NonColor,
    ProtectionScope.Multicolored, ProtectionScope.Monocolored,
    is ProtectionScope.ChosenCardType, is ProtectionScope.ChosenSubtype, is ProtectionScope.ChosenCardName,
    is ProtectionScope.Subtype, is ProtectionScope.Supertype,
    ProtectionScope.Everything, ProtectionScope.EachOpponent,
    ProtectionScope.Spells, ProtectionScope.ColoredSpells,
    ProtectionScope.NoncreaturePermanents, ProtectionScope.MultipleCreatureTypes,
    ProtectionScope.PermanentsCastThisTurn, ProtectionScope.RingBearers,
    is ProtectionScope.WithCounter, is ProtectionScope.ManaValueParity, is ProtectionScope.ManaValue -> true
}

/** Human-readable "from X" phrase for a [ProtectionScope], reused in effect descriptions. */
fun ProtectionScope.protectionDescription(): String = when (this) {
    is ProtectionScope.Color -> color.name.lowercase()
    is ProtectionScope.Colors -> if (colors.size == Color.entries.size) "each color" else colors.joinToString(" and ") { it.name.lowercase() }
    is ProtectionScope.NonColor -> "non" + color.name.lowercase()
    ProtectionScope.Multicolored -> "multicolored"
    ProtectionScope.Monocolored -> "monocolored"
    is ProtectionScope.CardType -> cardType.lowercase() + (if (spellsOnly) " spells" else "s") + (controller?.let { " your opponents control" } ?: "")
    is ProtectionScope.ChosenCardType -> "the chosen card type"
    is ProtectionScope.ChosenSubtype -> cardType?.let { it.lowercase() + "s of the chosen type" } ?: "the chosen type"
    is ProtectionScope.ChosenCardName -> "the chosen card name"
    is ProtectionScope.Subtype -> if (negated) describe() else subtype + "s"
    is ProtectionScope.Supertype -> supertype.lowercase() + " permanents"
    ProtectionScope.Everything -> "everything"
    ProtectionScope.EachOpponent -> "each opponent"
    ProtectionScope.Spells -> "spells"
    ProtectionScope.ColoredSpells -> "colored spells"
    ProtectionScope.PermanentsCastThisTurn -> "permanents that were cast this turn"
    ProtectionScope.NoncreaturePermanents -> "noncreature permanents"
    ProtectionScope.MultipleCreatureTypes -> "creatures with two or more creature types"
    ProtectionScope.RingBearers -> "Ring-bearers"
    ProtectionScope.ActivatedAbilities -> "activated abilities"
    ProtectionScope.TriggeredAbilities -> "triggered abilities"
    is ProtectionScope.ManaValueParity -> "each ${parity.displayName} mana value"
    is ProtectionScope.WithCounter -> describe()
    is ProtectionScope.ManaValue -> describe()
}

/**
 * [target] gains, for [duration], **every variant of [keyword]** that some permanent in [group]
 * has. Two keywords are parameterised families whose instances can't be one fixed `Keyword` grant:
 *
 * - [Keyword.PROTECTION] — "protection from [quality]" (CR 702.16a). "Creatures you control gain
 *   protection until end of turn if a creature you control has protection" (Concerted Effort): per
 *   its ruling, a creature with protection from red and one with protection from green give every
 *   creature *both*.
 * - [Keyword.HEXPROOF] — the "hexproof from [quality]" variants (CR 702.11d). "… gains hexproof if
 *   you control a creature with hexproof" (Majestic Myriarch, Odric, Lunarch Marshal): per their
 *   rulings, a creature with hexproof from white passes on that specific variant. This effect also
 *   shares plain hexproof when a group member has it. Checking for any creature with hexproof
 *   would include qualified variants and incorrectly grant unrestricted hexproof.
 *
 * The executor reads each [group] member's projected keyword strings for the family
 * (`PROTECTION_FROM_…`, `HEXPROOF`, `HEXPROOF_FROM_…`) once, at resolution, and grants every distinct one as an
 * ordinary keyword grant for [duration], so the gained variants outlast the creature that supplied
 * them. Fan it over a group with
 * `Effects.ForEachInGroup(group, Effects.GrantKeywordVariantsSharedByGroup(keyword, group, IterationEntity))`.
 * An empty group, or one with no variant, grants nothing.
 */
@SerialName("GrantKeywordVariantsSharedByGroup")
@Serializable
data class GrantKeywordVariantsSharedByGroupEffect(
    val keyword: Keyword,
    val group: com.wingedsheep.sdk.scripting.filters.unified.GroupFilter,
    val target: EffectTarget,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    init {
        require(keyword in VARIANT_FAMILIES) { "GrantKeywordVariantsSharedByGroup has no variants for $keyword" }
    }

    override val description: String = buildString {
        val family = if (keyword == Keyword.PROTECTION) "protection ability" else "hexproof-from ability"
        append("${target.description} gains each $family that ")
        append(group.description.replaceFirstChar { it.lowercase() })
        append(" have")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newGroup = group.applyTextReplacement(replacer)
        return if (newGroup !== group) copy(group = newGroup) else this
    }

    companion object {
        /** The keywords whose projected variants this effect can share. */
        val VARIANT_FAMILIES: Set<Keyword> = setOf(Keyword.PROTECTION, Keyword.HEXPROOF)
    }
}
