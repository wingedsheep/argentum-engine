package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The quality a Protection or Hexproof keyword ability is from.
 *
 * Mirrors the cases of MTG's "from X" qualifier so [KeywordAbility.Protection] and
 * [KeywordAbility.Hexproof] share a single sealed cost shape (Rule 702.16, 702.11b).
 */
@Serializable
sealed interface ProtectionScope : TextReplaceable<ProtectionScope> {
    /** Protection / hexproof from a single color. */
    @SerialName("ProtectionScope.Color")
    @Serializable
    data class Color(val color: com.wingedsheep.sdk.core.Color) : ProtectionScope {
        override fun applyTextReplacement(replacer: TextReplacer): ProtectionScope {
            val newColor = replacer.replaceColor(color)
            return if (newColor != color) copy(color = newColor) else this
        }
    }

    /** Protection from multiple colors — "from white and from blue". */
    @SerialName("ProtectionScope.Colors")
    @Serializable
    data class Colors(val colors: Set<com.wingedsheep.sdk.core.Color>) : ProtectionScope {
        override fun applyTextReplacement(replacer: TextReplacer): ProtectionScope {
            val newColors = colors.replaceColorWords(replacer)
            return if (newColors != colors) copy(colors = newColors) else this
        }
    }

    /**
     * The complement of a single color — "from nongreen". Matches every source that is **not**
     * [color], colorless sources included (CR 105.2c: a colorless object has no color, so it is
     * "nongreen"). A green-white source is green, so it does not match.
     *
     * Engine-wired for *hexproof* (Thrun, Breaker of Silence: "can't be the target of nongreen
     * spells your opponents control or abilities from nongreen sources your opponents control")
     * and for player protection; creature *protection* from a non-color is not projected.
     */
    @SerialName("ProtectionScope.NonColor")
    @Serializable
    data class NonColor(val color: com.wingedsheep.sdk.core.Color) : ProtectionScope {
        override fun applyTextReplacement(replacer: TextReplacer): ProtectionScope {
            val newColor = replacer.replaceColor(color)
            return if (newColor != color) copy(color = newColor) else this
        }
    }

    /**
     * From multicolored — matches a source with two or more colors (CR 105.2b: a multicolored
     * object has two or more colors). Enforced on the same colour axis as [Color], so it covers
     * damage, enchanting/equipping, blocking and targeting (Argentum Masticore).
     */
    @SerialName("ProtectionScope.Multicolored")
    @Serializable
    data object Multicolored : ProtectionScope

    /**
     * From monocolored — matches a source with exactly one color (CR 105.2a), the twin of
     * [Multicolored], so neither a colorless nor a multicolored source has the quality. Protection
     * from it covers damage, enchanting/equipping, blocking and targeting (Guardian of the
     * Guildpact); hexproof from it is Dragonfire Blade's.
     */
    @SerialName("ProtectionScope.Monocolored")
    @Serializable
    data object Monocolored : ProtectionScope

    /**
     * Protection from a card type — "from creatures". [controller] narrows the quality to objects
     * of that type controlled by a particular player, relative to the protected object (or player):
     * [com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByOpponent] is "from
     * creatures your opponents control" (Crypsis), which a creature its own controller controls
     * doesn't match. Null matches the card type whoever controls it. Only
     * `ControlledByOpponent` is supported; the controller is read when protection is checked, so a
     * creature that changes hands changes whether it matches.
     *
     * An axis here rather than a sibling scope: the quality is still a card type, only scoped by
     * controller — the same way [Subtype] and [Supertype] narrow by card type. Granted protection
     * only (one-shot grants, `GrantProtectionFromToGroup`, player protection); a printed
     * [KeywordAbility.Protection] rejects it. On hexproof it is redundant (hexproof already ignores
     * its controller's own sources, CR 702.11d) and reads as the plain card type.
     *
     * @property spellsOnly "from instant spells" (Devoted Caretaker): only a spell of the type
     *   matches, never an ability whose source is such a card (an instant's cycling trigger).
     *   One-shot permanent grants only; the other protection and hexproof carriers reject it.
     */
    @SerialName("ProtectionScope.CardType")
    @Serializable
    data class CardType(
        val cardType: String,
        val controller: com.wingedsheep.sdk.scripting.predicates.ControllerPredicate? = null,
        val spellsOnly: Boolean = false
    ) : ProtectionScope {
        init {
            require(controller == null ||
                controller == com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByOpponent
            ) { "ProtectionScope.CardType supports only ControlledByOpponent as its controller, not $controller" }
            require(!spellsOnly || controller == null) { "A spell-only quality cannot also specify a controller" }
        }

        /**
         * The projected keyword this protection is enforced through: `PROTECTION_FROM_CARDTYPE_<TYPE>`,
         * or `PROTECTION_FROM_OPPONENTS_CARDTYPE_<TYPE>` when scoped to opponents' objects.
         */
        fun protectionKeyword(): String =
            if (spellsOnly) "PROTECTION_FROM_${cardType.uppercase()}_SPELLS"
            else (if (controller == null) KEYWORD_PREFIX else OPPONENTS_KEYWORD_PREFIX) + cardType.uppercase()

        companion object {
            const val KEYWORD_PREFIX = "PROTECTION_FROM_CARDTYPE_"
            const val OPPONENTS_KEYWORD_PREFIX = "PROTECTION_FROM_OPPONENTS_CARDTYPE_"
        }
    }

    /**
     * Protection from the card type the **granting permanent chose as it entered** — "As Serra's
     * Emissary enters, choose a card type. You and creatures you control have protection from the
     * chosen card type." Late-bound: the engine reads the source's durable choice under [slot]
     * (a card-type display name such as "Artifact" or "Instant") wherever the protection is
     * applied, so it behaves exactly like [CardType] of that type, and protects from nothing
     * until a type is chosen. Only meaningful on statics a permanent grants —
     * `GrantProtectionFromToGroup` and `GrantProtectionToController`; it has no fixed keyword, so
     * a printed `Protection` keyword or a one-shot grant of it protects from nothing.
     *
     * @property slot The source's cast-choices slot holding the chosen type. An as-enters
     *   `EntersWithChoice(ChoiceType.MODE)` over card-type ids writes [ChoiceSlot.MODE] (Serra's
     *   Emissary); `Effects.ChooseCardTypeForSource` writes [ChoiceSlot.CARD_TYPE].
     */
    @SerialName("ProtectionScope.ChosenCardType")
    @Serializable
    data class ChosenCardType(val slot: ChoiceSlot = ChoiceSlot.CARD_TYPE) : ProtectionScope

    /**
     * Protection from the subtype the **granting permanent chose as it entered**, narrowed to
     * [cardType] — "As Riders of Gavony enters, choose a creature type. Human creatures you control
     * have protection from creatures of the chosen type." The subtype twin of [ChosenCardType]:
     * late-bound, the engine reads the source's durable choice under [slot] wherever the
     * protection is applied, so it behaves exactly like [Subtype] of that subtype and [cardType]
     * (a Changeling creature has every creature type, so it matches), and protects from nothing
     * until a subtype is chosen. Granted statics only — `GrantProtectionFromToGroup` and
     * `GrantProtectionToController`; the printed keywords and one-shot grants reject it.
     *
     * Its own type rather than an axis on [ChosenCardType]: that one resolves to a [CardType], this
     * to a [Subtype], and the two choices live under different slots with different vocabularies.
     *
     * @property slot The source's cast-choices slot holding the chosen subtype;
     *   `EntersWithChoice(ChoiceType.CREATURE_TYPE)` writes [ChoiceSlot.CREATURE_TYPE].
     * @property cardType The card type the matching object must also have — "creatures of the
     *   chosen type" is `"Creature"`; null matches the subtype alone.
     */
    @SerialName("ProtectionScope.ChosenSubtype")
    @Serializable
    data class ChosenSubtype(
        val slot: ChoiceSlot = ChoiceSlot.CREATURE_TYPE,
        val cardType: String? = "Creature"
    ) : ProtectionScope

    /**
     * Protection from the card name the **granting permanent chose as it entered** — "As Runed
     * Halo enters, choose a card name. You have protection from the chosen card name." The name
     * twin of [ChosenCardType]: late-bound, the engine reads the source's durable choice under
     * [slot] wherever the protection is applied and matches a source whose (projected) name equals
     * it — a token only when it carries that name, a face-down permanent never (it has no name).
     * With no name chosen it protects from nothing.
     *
     * Engine-wired for player protection only — [GrantProtectionToController]; there is no
     * creature-protection keyword for a name, so the printed keywords, the one-shot grants and the
     * group grants reject it.
     *
     * @property slot The source's cast-choices slot holding the chosen name;
     *   `EntersWithChoice(ChoiceType.CARD_NAME)` writes [ChoiceSlot.CARD_NAME].
     */
    @SerialName("ProtectionScope.ChosenCardName")
    @Serializable
    data class ChosenCardName(val slot: ChoiceSlot = ChoiceSlot.CARD_NAME) : ProtectionScope

    /**
     * Protection from a subtype — "from Goblins". [cardType] narrows the quality to objects that
     * are also of that card type — "from God creatures" (Sigrid, God-Favored): a God that isn't
     * currently a creature (a Theros God below its devotion) doesn't match. Null matches the
     * subtype alone.
     *
     * [negated] flips the subtype test to its complement on the same axis, the way [NonColor]
     * complements [Color]: "protection from non-Human creatures" (Spare from Evil) is
     * `Subtype("Human", "Creature", negated = true)` — every creature that lacks the Human type
     * matches, so a Changeling creature (every creature type, Human included) doesn't. Enforced by
     * the same projected keyword family as the plain subtype, so every protection leg (damage,
     * enchanting/equipping, blocking, targeting) and the player-protection check honour it.
     */
    @SerialName("ProtectionScope.Subtype")
    @Serializable
    data class Subtype(
        val subtype: String,
        val cardType: String? = null,
        val negated: Boolean = false
    ) : ProtectionScope {
        /**
         * The projected keyword this protection is enforced through:
         * `PROTECTION_FROM_SUBTYPE_<X>`, with `@<CARDTYPE>` appended when narrowed and a leading
         * `!` on the subtype when [negated] — `PROTECTION_FROM_SUBTYPE_!HUMAN@CREATURE`.
         */
        fun protectionKeyword(): String = KEYWORD_PREFIX + quality()

        /** The stored quality the keyword suffixes: `GOBLIN`, `GOD@CREATURE`, `!HUMAN@CREATURE`. */
        fun quality(): String =
            (if (negated) NEGATION_MARK.toString() else "") + subtype.uppercase() +
                (cardType?.let { "$CARD_TYPE_SEPARATOR${it.uppercase()}" } ?: "")

        /** The quality as rules text — "Goblins", "God creatures", "non-Human creatures". */
        fun describe(): String =
            (if (negated) "non-" else "") + subtype + (cardType?.let { " ${it.lowercase()}s" } ?: "s")

        override fun applyTextReplacement(replacer: TextReplacer): ProtectionScope {
            val newSubtype = replacer.replaceCreatureType(subtype)
            return if (newSubtype != subtype) copy(subtype = newSubtype) else this
        }

        companion object {
            const val KEYWORD_PREFIX = "PROTECTION_FROM_SUBTYPE_"
            const val NEGATION_MARK = '!'
            const val CARD_TYPE_SEPARATOR = '@'
        }
    }

    /**
     * Protection from a supertype, optionally narrowed to a [cardType] — "from legendary
     * creatures" (Tsabo Tavoc) is `Supertype("Legendary", "Creature")`, which a legendary
     * artifact or land doesn't match.
     */
    @SerialName("ProtectionScope.Supertype")
    @Serializable
    data class Supertype(val supertype: String, val cardType: String? = null) : ProtectionScope

    /**
     * Protection from everything (CR 702.16j) — its own ability, not protection from each color, so
     * losing protection from a color leaves it.
     */
    @SerialName("ProtectionScope.Everything")
    @Serializable
    data object Everything : ProtectionScope

    /** Protection from each of the controller's opponents (Rule 702.16e). */
    @SerialName("ProtectionScope.EachOpponent")
    @Serializable
    data object EachOpponent : ProtectionScope

    /**
     * From spells — the quality of *being a spell* (CR 702.16a: the quality "can be any
     * characteristic value or information"). Matches a spell source: a spell being cast or on the
     * stack, including a copy of a spell. Once a permanent spell resolves it is a permanent, not a
     * spell, so its Aura/Equipment/creature half no longer matches (Emrakul, the World Anew).
     */
    @SerialName("ProtectionScope.Spells")
    @Serializable
    data object Spells : ProtectionScope

    /**
     * From colored spells — the [Spells] quality narrowed to spells that are one or more colors
     * (CR 105.2: a colorless spell has no color, so it doesn't match). Emrakul, the Aeons Torn.
     * The spell's colors are read as it is being cast or while it is on the stack, so a colorless
     * Eldrazi spell or an artifact spell can still target the protected permanent, and once a
     * colored permanent spell resolves it is no longer a spell.
     */
    @SerialName("ProtectionScope.ColoredSpells")
    @Serializable
    data object ColoredSpells : ProtectionScope

    /**
     * From permanents that were cast this turn — a battlefield source that entered this turn by
     * resolving as a cast spell (not a copy, a token, or a permanent put onto the battlefield),
     * and hasn't left since. Emrakul, the World Anew.
     */
    @SerialName("ProtectionScope.PermanentsCastThisTurn")
    @Serializable
    data object PermanentsCastThisTurn : ProtectionScope

    /** From permanents that aren't creatures — a battlefield source, by its current types. */
    @SerialName("ProtectionScope.NoncreaturePermanents")
    @Serializable
    data object NoncreaturePermanents : ProtectionScope

    /** From each creature source that has two or more creature types. */
    @SerialName("ProtectionScope.MultipleCreatureTypes")
    @Serializable
    data object MultipleCreatureTypes : ProtectionScope

    /**
     * From Ring-bearers — a battlefield source that is its controller's Ring-bearer (CR 701.54).
     * The designation is information about the object, so it is a quality protection can name
     * (CR 702.16a). Enforced like [PermanentsCastThisTurn]: damage, enchanting/equipping,
     * blocking, and targeting by abilities whose source is a Ring-bearer (CR 702.16b). Lord of
     * the Nazgûl ("Wraiths you control have protection from Ring-bearers").
     */
    @SerialName("ProtectionScope.RingBearers")
    @Serializable
    data object RingBearers : ProtectionScope

    /** Matches a permanent with at least one counter of the given type. */
    @Serializable
    @SerialName("ProtectionScope.WithCounter")
    data class WithCounter(val counterType: com.wingedsheep.sdk.core.CounterType) : ProtectionScope {
        fun describe() = "permanents with ${counterType.printed} counters on them"
        fun protectionKeyword() = "PROTECTION_FROM_COUNTER_${counterType.name}"
    }

    /**
     * From activated abilities — only the targeting leg applies, since an ability never deals
     * damage, blocks, or enchants on its own (its *source* does). Volatile Stormdrake's "hexproof
     * from activated and triggered abilities" is this plus [TriggeredAbilities] (CR 702.11f).
     */
    @SerialName("ProtectionScope.ActivatedAbilities")
    @Serializable
    data object ActivatedAbilities : ProtectionScope

    /** From triggered abilities — the triggered twin of [ActivatedAbilities]. */
    @SerialName("ProtectionScope.TriggeredAbilities")
    @Serializable
    data object TriggeredAbilities : ProtectionScope

    /**
     * From each mana value of a [parity] — "protection from each mana value of the chosen
     * quality" (Lavabrink Venturer, with one conditional grant per choice). Mana value is a
     * characteristic (CR 202.3), so this covers every leg of protection (CR 702.16b–f): spells
     * whose mana value has the quality (a spell's {X} counts as the number chosen for it, CR
     * 202.3e), abilities from sources whose mana value does, and damage, enchanting/equipping and
     * blocking by such objects. Zero is even, so tokens that aren't copies and face-down
     * permanents (mana value 0, CR 708.2a and 202.3a) are even. A source with no mana value at all — an
     * emblem — never matches.
     *
     * Its own type rather than an axis on [CardType] or [Subtype], which name type-line words,
     * or on [Monocolored]/[Multicolored], which are colour counts.
     */
    @SerialName("ProtectionScope.ManaValueParity")
    @Serializable
    data class ManaValueParity(val parity: Parity) : ProtectionScope

    /**
     * From each mana value that compares to [value] by [comparison] — "protection from mana value 3
     * or greater" (Mistmeadow Skulk) is `ManaValue(GTE, 3)`; "protection from each mana value other
     * than the chosen number" (Haktos the Unscarred, one conditional grant per number) is
     * `ManaValue(NEQ, n)`. Covers every leg of protection exactly as [ManaValueParity] does (CR
     * 702.16b–f): a spell's {X} counts as the number chosen for it (CR 202.3e), and tokens that
     * aren't copies and face-down permanents have mana value 0. A source with no mana value at all
     * — an emblem — never matches.
     *
     * Its own type rather than an axis on [ManaValueParity]: a parity is not a threshold, and
     * neither is a type-line word ([CardType], [Subtype]). Printed ([KeywordAbility.Protection])
     * or granted (`GrantProtectionFromToGroup`, `GrantProtectionToController`); every hexproof
     * spelling rejects it.
     */
    @SerialName("ProtectionScope.ManaValue")
    @Serializable
    data class ManaValue(
        val comparison: ComparisonOperator,
        val value: Int
    ) : ProtectionScope {
        init {
            require(value >= 0) { "ProtectionScope.ManaValue needs a non-negative value, not $value" }
        }

        /** Whether a source of mana value [manaValue] has this quality. */
        fun matches(manaValue: Int): Boolean = when (comparison) {
            ComparisonOperator.LT -> manaValue < value
            ComparisonOperator.LTE -> manaValue <= value
            ComparisonOperator.EQ -> manaValue == value
            ComparisonOperator.NEQ -> manaValue != value
            ComparisonOperator.GT -> manaValue > value
            ComparisonOperator.GTE -> manaValue >= value
        }

        /** The quality as rules text after "from" — "mana value 3 or greater", "each mana value other than 2". */
        fun describe(): String = when (comparison) {
            ComparisonOperator.LT -> "mana value less than $value"
            ComparisonOperator.LTE -> "mana value $value or less"
            ComparisonOperator.EQ -> "mana value $value"
            ComparisonOperator.NEQ -> "each mana value other than $value"
            ComparisonOperator.GT -> "mana value greater than $value"
            ComparisonOperator.GTE -> "mana value $value or greater"
        }
    }
}

/** Odd or even — "choose odd or even. (Zero is even.)" */
@Serializable
enum class Parity(val displayName: String) {
    ODD("odd"),
    EVEN("even");

    fun matches(value: Int): Boolean = (value % 2 == 0) == (this == EVEN)
}
