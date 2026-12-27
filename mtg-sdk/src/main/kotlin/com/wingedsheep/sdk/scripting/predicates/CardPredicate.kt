package com.wingedsheep.sdk.scripting.predicates

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbolKind
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import com.wingedsheep.sdk.scripting.text.replaceWords
import com.wingedsheep.sdk.scripting.util.numberToWord
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

/**
 * Predicates for matching card properties (static characteristics).
 * These predicates check inherent card properties that don't change based on game state.
 *
 * CardPredicates are composed into GameObjectFilter for use in effects, targeting, and counting.
 */
@Serializable
sealed interface CardPredicate : TextReplaceable<CardPredicate> {
    val description: String

    // =============================================================================
    // Type Predicates
    // =============================================================================

    @SerialName("IsCreature")
    @Serializable
    data object IsCreature : CardPredicate {
        override val description: String = "creature"
    }

    @SerialName("IsLand")
    @Serializable
    data object IsLand : CardPredicate {
        override val description: String = "land"
    }

    @SerialName("IsArtifact")
    @Serializable
    data object IsArtifact : CardPredicate {
        override val description: String = "artifact"
    }

    @SerialName("IsEnchantment")
    @Serializable
    data object IsEnchantment : CardPredicate {
        override val description: String = "enchantment"
    }

    @SerialName("IsPlaneswalker")
    @Serializable
    data object IsPlaneswalker : CardPredicate {
        override val description: String = "planeswalker"
    }

    @SerialName("IsBattle")
    @Serializable
    data object IsBattle : CardPredicate {
        override val description: String = "battle"
    }

    /**
     * Kindred (formerly Tribal, CR 308) — the card type that lets a non-creature card carry
     * creature types. Only "for each card type among …" counting ever needs to name it
     * (Hurkyl, Master Wizard); subtype tests already see a Kindred card's creature types.
     */
    @SerialName("IsKindred")
    @Serializable
    data object IsKindred : CardPredicate {
        override val description: String = "kindred"
    }

    @SerialName("IsInstant")
    @Serializable
    data object IsInstant : CardPredicate {
        override val description: String = "instant"
    }

    @SerialName("IsSorcery")
    @Serializable
    data object IsSorcery : CardPredicate {
        override val description: String = "sorcery"
    }

    /**
     * The card has an Adventure ([com.wingedsheep.sdk.model.CardLayout.ADVENTURE]) — i.e. it is an
     * adventurer card, regardless of which face it currently shows. Matches the whole card in any
     * zone (Frantic Firebolt counts adventurer cards in your graveyard). Tokens and non-adventure
     * cards never match.
     */
    @SerialName("HasAdventure")
    @Serializable
    data object HasAdventure : CardPredicate {
        override val description: String = "has an Adventure"
    }

    /**
     * The card is a **double-faced card** (CR 712.1) — it has a card face on each side rather than a
     * Magic card back. True for both kinds the engine models: nonmodal ("transforming") DFCs, whose
     * back face is reached by transforming, and modal DFCs, either face of which can be cast. CR
     * 712.1 names a third kind, meld cards; their parts are authored as single-faced cards (the
     * combined back face is the meld result's own definition, see `MeldEffect`), so nothing
     * answers `true` here on that account.
     *
     * Like [HasAdventure] this is a printed layout characteristic of the **whole card**, not of the
     * face that happens to be up, so it reads the same in every zone and stays true after the card
     * transforms. It is stamped onto the entity at creation from
     * [com.wingedsheep.sdk.model.CardDefinition.isDoubleFaced] and carried across face swaps —
     * deliberately *not* derived from "does the current face have a back face", which would answer
     * `false` for a permanent sitting on its back face.
     *
     * **Tokens never match**, including a token copy of a double-faced permanent: a token is not a
     * card (CR 111.1), and layout is not a copiable value (CR 707.2). Such a token *is* a
     * double-faced token and can still be transformed (CR 707.8a / 712.9) — that is face-tracking
     * state, not this predicate. For the same reason a non-token permanent that becomes a copy of a
     * double-faced permanent keeps its own answer, per CR 712.9's Clone example.
     *
     * Models the "If it's a double-faced card, …" clause that gates an optional transform on a card
     * an effect just put onto the battlefield (Nick Fury, Agent of S.H.I.E.L.D.). Note this asks
     * whether the *card* has two faces, not whether the permanent is currently transformed — CR
     * 701.27g's "transformed permanent" is a different question and is not this predicate.
     */
    @SerialName("IsDoubleFaced")
    @Serializable
    data object IsDoubleFaced : CardPredicate {
        override val description: String = "double-faced card"
    }

    /**
     * Matches an object with no abilities. On the battlefield that is the object as it is now:
     * abilities it gained count against it, and losing all of them (or being face down) qualifies it.
     * A quality an effect merely states ("can't be blocked this turn") is no ability (CR 113.12).
     * Reminder text is not an ability, and a land's basic land type gives it one (CR 305.6).
     */
    @SerialName("HasNoAbilities")
    @Serializable
    data object HasNoAbilities : CardPredicate {
        override val description: String = "has no abilities"
    }

    @SerialName("IsBasicLand")
    @Serializable
    data object IsBasicLand : CardPredicate {
        override val description: String = "basic land"
    }

    /** Matches creature, artifact, enchantment, planeswalker, land */
    @SerialName("IsPermanent")
    @Serializable
    data object IsPermanent : CardPredicate {
        override val description: String = "permanent"
    }

    @SerialName("IsNonland")
    @Serializable
    data object IsNonland : CardPredicate {
        override val description: String = "nonland"
    }

    @SerialName("IsNoncreature")
    @Serializable
    data object IsNoncreature : CardPredicate {
        override val description: String = "noncreature"
    }

    @SerialName("IsNonenchantment")
    @Serializable
    data object IsNonenchantment : CardPredicate {
        override val description: String = "nonenchantment"
    }

    @SerialName("IsNonartifact")
    @Serializable
    data object IsNonartifact : CardPredicate {
        override val description: String = "nonartifact"
    }

    @SerialName("IsToken")
    @Serializable
    data object IsToken : CardPredicate {
        override val description: String = "token"
    }

    @SerialName("IsNontoken")
    @Serializable
    data object IsNontoken : CardPredicate {
        override val description: String = "nontoken"
    }

    // =============================================================================
    // Supertype Predicates
    // =============================================================================

    @SerialName("IsLegendary")
    @Serializable
    data object IsLegendary : CardPredicate {
        override val description: String = "legendary"
    }

    @SerialName("IsNonlegendary")
    @Serializable
    data object IsNonlegendary : CardPredicate {
        override val description: String = "nonlegendary"
    }

    /** Snow supertype (CR 205.4g) — "snow land", "snow permanent", "snow spell". */
    @SerialName("IsSnow")
    @Serializable
    data object IsSnow : CardPredicate {
        override val description: String = "snow"
    }

    // =============================================================================
    // Color Predicates
    // =============================================================================

    /**
     * @property fixedColor The text prints no word for [color], as one of the five that "shares a color" or
     *   "the number of colors" asks about, so a text change leaves it (CR 612.2).
     */
    @SerialName("HasColor")
    @Serializable
    data class HasColor(val color: Color, val fixedColor: Boolean = false) : CardPredicate {
        override val description: String = color.displayName.lowercase()
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            if (fixedColor) return this
            val replaced = replacer.replaceColor(color)
            return if (replaced != color) copy(color = replaced) else this
        }
    }

    /** @property fixedColor As for [HasColor]. */
    @SerialName("NotColor")
    @Serializable
    data class NotColor(val color: Color, val fixedColor: Boolean = false) : CardPredicate {
        override val description: String = "non${color.displayName.lowercase()}"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            if (fixedColor) return this
            val replaced = replacer.replaceColor(color)
            return if (replaced != color) copy(color = replaced) else this
        }
    }

    /**
     * Match a record belonging to the player, independent of this particular source's visit.
     * NameEqualsChosenComponent reads a single permanent. HasChosenColor reads a single
     * resolution, not the union of colors chosen for multiple draft picks.
     */
    @SerialName("InDraftRecord")
    @Serializable
    data class InDraftRecord(
        val ability: com.wingedsheep.sdk.model.DraftAbility,
        val field: com.wingedsheep.sdk.model.DraftField,
    ) : CardPredicate {
        override val description: String = field.description
    }

    /**
     * Matches cards whose colors include the color chosen during this effect's resolution
     * (e.g. via [ChooseColorThenEffect][com.wingedsheep.sdk.scripting.effects.ChooseColorThenEffect]).
     * Reads the chosen color from the resolution context, so it only matches inside an effect that
     * has stored one. Used by the Coalition Dragon cycle ("for each permanent of that color").
     */
    @SerialName("HasChosenColor")
    @Serializable
    data object HasChosenColor : CardPredicate {
        override val description: String = "of the chosen color"
    }

    @SerialName("IsColorless")
    @Serializable
    data object IsColorless : CardPredicate {
        override val description: String = "colorless"
    }

    /** One or more colors (the complement of [IsColorless]). "a permanent that's one or more colors." */
    @SerialName("IsColored")
    @Serializable
    data object IsColored : CardPredicate {
        override val description: String = "one or more colors"
    }

    @SerialName("IsMulticolored")
    @Serializable
    data object IsMulticolored : CardPredicate {
        override val description: String = "multicolored"
    }

    @SerialName("IsMonocolored")
    @Serializable
    data object IsMonocolored : CardPredicate {
        override val description: String = "monocolored"
    }

    /**
     * Exactly [count] colors (CR 105.2). "a spell that's exactly two colors" (Guildpact Paragon);
     * wrap in [Not] for "that isn't exactly two colors" (Invasion of Ravnica). `count = 1` is
     * [IsMonocolored] — prefer that spelling there.
     */
    @SerialName("HasExactlyColors")
    @Serializable
    data class HasExactlyColors(val count: Int) : CardPredicate {
        override val description: String = "exactly $count colors"
    }

    // =============================================================================
    // Subtype Predicates
    // =============================================================================

    /**
     * @property fixedWord The text doesn't print [subtype], as "the first chosen type" asked about type by type,
     *   so a text change leaves it (CR 612.2). [HasColor.fixedColor] is the same for a color.
     */
    @SerialName("HasSubtype")
    @Serializable
    data class HasSubtype(val subtype: Subtype, val fixedWord: Boolean = false) : CardPredicate {
        override val description: String = subtype.value
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            if (fixedWord) return this
            val new = replacer.replaceSubtype(subtype)
            return if (new == subtype) this else copy(subtype = new)
        }
    }

    /**
     * Matches cards with any one of the given subtypes (OR logic).
     * Used for "Rabbits, Bats, Birds, and/or Mice" patterns.
     */
    @SerialName("HasAnyOfSubtypes")
    @Serializable
    data class HasAnyOfSubtypes(val subtypes: List<Subtype>) : CardPredicate {
        override val description: String = when (subtypes.size) {
            0, 1 -> subtypes.joinToString { it.value }
            2 -> "${subtypes[0].value} or ${subtypes[1].value}"
            else -> subtypes.dropLast(1).joinToString(", ") { it.value } + ", or " + subtypes.last().value
        }
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newSubtypes = subtypes.map { replacer.replaceSubtype(it) }
            return if (newSubtypes == subtypes) this else HasAnyOfSubtypes(newSubtypes)
        }
    }

    @SerialName("NotSubtype")
    @Serializable
    data class NotSubtype(val subtype: Subtype) : CardPredicate {
        override val description: String = "non-${subtype.value}"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val new = replacer.replaceSubtype(subtype)
            return if (new == subtype) this else NotSubtype(new)
        }
    }

    /**
     * One of the five answers to "a basic land type" (Boseiju's "a land card with a basic land type", Global
     * Ruin's "a land of each basic land type"). The text prints no such word, so a text change leaves
     * [landType] (CR 612.2); a card that prints "Forest" asks for [HasSubtype].
     */
    @SerialName("HasBasicLandType")
    @Serializable
    data class HasBasicLandType(val landType: String) : CardPredicate {
        override val description: String = landType
    }

    // =============================================================================
    // Name Predicates
    // =============================================================================

    /**
     * Matches an object that has [name] as one of its names. A split card has both halves' names
     * (CR 709.4a), a spell cast as one half only that half's (CR 709.3b), an Adventure or Omen on
     * the stack only its own, a Room only its unlocked doors'; a face-down object has none. The
     * chosen-name predicates below read names the same way.
     */
    @SerialName("NameEquals")
    @Serializable
    data class NameEquals(
        val name: String,
        /** An additional name counted by this spell only while that card has its printed graveyard ability. */
        val alsoCountsInGraveyard: String? = null,
        /**
         * Whether [name] is a nonlegendary creature card's, so an object with "all names of
         * nonlegendary creature cards" (Spy Kit) has it. The engine fills this in as it reads a
         * card's static abilities, which are matched where no card registry is at hand. Cards never set it.
         */
        val nonlegendaryCreatureName: Boolean = false
    ) : CardPredicate {
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate = replacer.replaceName(this)

        override val description: String =
            "named $name" + alsoCountsInGraveyard?.let { " (counting $it cards in graveyards)" }.orEmpty()
    }

    /**
     * Matches cards whose name equals the value stored in `chosenValues[variableName]` —
     * a card name chosen earlier in the pipeline (via [com.wingedsheep.sdk.scripting.effects.OptionType.CARD_NAME]
     * or [com.wingedsheep.sdk.scripting.effects.StoreCardNameEffect]). Matching is
     * case-insensitive. Fails closed (no match) when nothing has been stored yet, or in
     * static/projection contexts that have no pipeline. Used by "name a card … cards with
     * that name" effects (Desperate Research, Lobotomy).
     */
    @SerialName("NameEqualsChosen")
    @Serializable
    data class NameEqualsChosen(val variableName: String) : CardPredicate {
        override val description: String = "with the chosen name"
    }

    /**
     * Matches cards whose name equals a name **durably chosen by the source permanent** as it
     * entered — read from that permanent's [com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent]
     * under [slot]. Matching is case-insensitive.
     *
     * Unlike [NameEqualsChosen] (which reads a transient pipeline variable and fails closed in
     * projection), this predicate is **static-projection / activation-legality safe**: the source
     * permanent's id is in scope wherever a static ability's filter is evaluated (the granter
     * supplies it as the predicate-context source). Used by name-keyed static abilities such as
     * Petrified Hamlet ("sources with the chosen name … / Lands with the chosen name …").
     *
     * Fails closed (no match) when the source has made no such choice.
     */
    @SerialName("NameEqualsChosenComponent")
    @Serializable
    data class NameEqualsChosenComponent(val slot: ChoiceSlot = ChoiceSlot.CARD_NAME) : CardPredicate {
        override val description: String = "with the chosen name"
    }

    /**
     * Matches cards with a **card type** equal to a card type chosen earlier in the pipeline and
     * stored in `chosenValues[variableName]` (via
     * [com.wingedsheep.sdk.scripting.effects.OptionType.CARD_TYPE]). The pipeline-variable sibling of
     * [CardTypeEqualsChosenComponent], as [NameEqualsChosen] is of [NameEqualsChosenComponent].
     * Case-insensitive; fails closed when nothing has been stored, or in static/projection contexts
     * that have no pipeline. Used by "choose a card type, then … cards of the chosen type" effects
     * (Alrund, God of the Cosmos).
     */
    @SerialName("CardTypeEqualsChosen")
    @Serializable
    data class CardTypeEqualsChosen(val variableName: String) : CardPredicate {
        override val description: String = "of the chosen type"
    }

    /**
     * Matches cards whose **card type** equals a card type **durably chosen by the source
     * permanent** as it entered — read from that permanent's
     * [com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent] under [slot] (a
     * [com.wingedsheep.engine.state.components.battlefield.ChoiceValue.TextChoice] holding one of the
     * CR 205.2a card-type names). The card-type analogue of [NameEqualsChosenComponent].
     *
     * Like its name sibling, this is **static-projection / cost-calculation safe**: the source
     * permanent's id is supplied as the predicate-context source wherever a static ability's filter
     * is evaluated. Used by card-type-keyed taxes such as Arachne, Psionic Weaver ("Spells of the
     * chosen type cost {1} more to cast"). Fails closed (no match) when the source has made no such
     * choice.
     */
    @SerialName("CardTypeEqualsChosenComponent")
    @Serializable
    data class CardTypeEqualsChosenComponent(val slot: ChoiceSlot = ChoiceSlot.CARD_TYPE) : CardPredicate {
        override val description: String = "of the chosen type"
    }

    /**
     * Matches a card whose name is **not** shared with any Room the evaluating player controls
     * (CR 709). Per the Central Elevator ruling, only the names of a Room's *unlocked* doors
     * count: a Room with no unlocked doors contributes neither of its names, and a split Room
     * card shares a name if **either** of its door names matches a controlled Room's unlocked
     * door name. Models "a Room card that doesn't have the same name as a Room you control".
     *
     * Evaluated against the evaluating player ([com.wingedsheep.engine.handlers.PredicateContext.controllerId]).
     * Fails open (matches) when no controller is in scope, and matches every Room card when the
     * controller has no unlocked doors. Pair with a `Room` subtype filter at the search site.
     */
    @SerialName("NameNotSharedWithControlledRoom")
    @Serializable
    data object NameNotSharedWithControlledRoom : CardPredicate {
        override val description: String = "that doesn't have the same name as a Room you control"
    }

    /**
     * Matches cards *originally printed* in the given set — i.e. whose canonical
     * [com.wingedsheep.sdk.model.CardDefinition.setCode] equals [setCode] (case-insensitive),
     * regardless of which printing is actually in play. This is the card's first/canonical set, so
     * a later reprint still matches its original set. Models "a name originally printed in the
     * [set] expansion" (Golgothian Sylex → ATQ; ARN City in a Bottle → ARN).
     *
     * The engine reads the entity's `CardComponent.originalSetCode`, populated from the canonical
     * definition at entity creation; tokens (no set) never match.
     */
    @SerialName("OriginallyPrintedInSet")
    @Serializable
    data class OriginallyPrintedInSet(val setCode: String) : CardPredicate {
        override val description: String = "originally printed in $setCode"
    }

    // =============================================================================
    // Keyword Predicates
    // =============================================================================

    /**
     * @property fixedWord The text doesn't print the word in [keyword], as one of the family that "landwalk"
     *   asks about (Concerted Effort), so a text change leaves it (CR 612.2).
     */
    @SerialName("HasKeyword")
    @Serializable
    data class HasKeyword(val keyword: Keyword, val fixedWord: Boolean = false) : CardPredicate {
        override val description: String = "with ${keyword.displayName.lowercase()}"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val new = if (fixedWord) keyword else keyword.replaceWords(replacer)
            return if (new == keyword) this else copy(keyword = new)
        }
    }

    @SerialName("NotKeyword")
    @Serializable
    data class NotKeyword(val keyword: Keyword) : CardPredicate {
        override val description: String = "without ${keyword.displayName.lowercase()}"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val new = keyword.replaceWords(replacer)
            return if (new == keyword) this else copy(keyword = new)
        }
    }

    // =============================================================================
    // Mana Value Predicates
    // =============================================================================

    @SerialName("ManaValueEquals")
    @Serializable
    data class ManaValueEquals(val value: Int) : CardPredicate {
        override val description: String = "with mana value $value"
    }

    @SerialName("ManaValueAtMost")
    @Serializable
    data class ManaValueAtMost(val max: Int) : CardPredicate {
        override val description: String = "with mana value $max or less"
    }



    @SerialName("ManaValueAtLeast")
    @Serializable
    data class ManaValueAtLeast(val min: Int) : CardPredicate {
        override val description: String = "with mana value $min or greater"
    }

    /**
     * Mana value at most that of a referenced entity. Resolves the entity from
     * [PredicateContext] (triggering entity, source permanent, etc.) and compares against
     * its [com.wingedsheep.sdk.model.CardComponent]'s mana value.
     *
     * Used by cards like Kodama of the East Tree: "a permanent card with equal or lesser
     * mana value [than the permanent that just entered]".
     */
    @SerialName("ManaValueAtMostEntity")
    @Serializable
    data class ManaValueAtMostEntity(val reference: EffectTarget.SingleEntity) : CardPredicate {
        override val description: String = "with mana value less than or equal to ${reference.description}"
    }

    /**
     * Mana value at most the amount of mana actually spent to cast a referenced entity.
     *
     * Resolves the reference (typically [EffectTarget.Self]) and reads its mana-spent
     * record: the live `SpellOnStackComponent` buckets while the source is still a spell, or
     * the `CastRecordComponent` snapshot once it has resolved into a permanent. Returns no
     * match when neither is present (e.g., the source was put onto the battlefield without
     * being cast, so 0 mana was spent — CR-faithful for "X is the amount of mana spent").
     *
     * Used by Edge of Eternities warp payoffs like Astelli Reclaimer: "return target ...
     * card with mana value X or less ..., where X is the amount of mana spent to cast this
     * creature." X is 5 cast for {3}{W}{W}, 3 cast with warp for {2}{W}, 0 cast for free.
     */
    @SerialName("ManaValueAtMostEntityManaSpent")
    @Serializable
    data class ManaValueAtMostEntityManaSpent(val reference: EffectTarget.SingleEntity) : CardPredicate {
        override val description: String =
            "with mana value less than or equal to the mana spent to cast ${reference.description}"
    }

    /**
     * Mana value at most the number of distinct *colors* of mana spent to cast a referenced
     * entity (0–5). Sibling of [ManaValueAtMostEntityManaSpent], but compares against the
     * color *count* rather than the total mana — the **Converge** exile-by-color-count variant
     * ("… mana value less than or equal to the number of colors of mana spent to cast this
     * creature"). Resolves the reference and reads its recorded payment (live spell buckets or
     * the resolved permanent's cast record); colorless is not a color and never contributes.
     */
    @SerialName("ManaValueAtMostColorsSpent")
    @Serializable
    data class ManaValueAtMostColorsSpent(val reference: EffectTarget.SingleEntity) : CardPredicate {
        override val description: String =
            "with mana value less than or equal to the number of colors of mana spent to cast ${reference.description}"
    }

    /**
     * The card's mana cost could be paid by some amount of, or all of, the mana spent to activate
     * the resolving ability (or cast the resolving spell) — Illusionary Mask's "a creature card in
     * your hand whose mana cost could be paid by some amount of, or all of, the mana you spent on
     * {X}" (its whole cost is {X}, so the mana spent on {X} is the mana spent to activate it).
     *
     * Both the amount and the types of the mana count: having spent {U}{U}, a card costing {U}{U},
     * {1}{U}, {2} or {W/U}{W/U} matches, but not {2}{U} or {G}. Generic pips take any mana, {C}
     * needs colorless mana, hybrid pips either half, {X} counts as 0 (CR 107.3g), and a {S} pip is
     * never payable this way. Read only during resolution; anywhere else it matches nothing.
     */
    @SerialName("ManaCostPayableWithManaSpent")
    @Serializable
    data object ManaCostPayableWithManaSpent : CardPredicate {
        override val description: String =
            "whose mana cost could be paid by some amount of, or all of, the mana spent"
    }

    /**
     * Mana value at most a resolved [DynamicAmount]. The general "mana value X or less, where X is
     * <some game value>" cap: feed it any [DynamicAmount] (a turn-tracking total, a count over a
     * filter, a life total, an arithmetic composition, …) and the engine evaluates it at the moment
     * the predicate is checked, comparing against the card's mana value.
     *
     * The sibling fixed/entity-derived caps cover their narrow cases ([ManaValueAtMost] = a constant,
     * `manaValueAtMostX()` = the cast {X}, [ManaValueAtMostEntity] / [ManaValueAtMostEntityManaSpent] /
     * [ManaValueAtMostColorsSpent] = values read off a referenced entity). This variant is the
     * open-ended one for any other dynamic source — e.g. Moseo, Vein's New Dean: "return … a creature
     * card with mana value X or less …, where X is the amount of life you gained this turn"
     * ([DynamicAmount.TurnTracking] of `LIFE_GAINED`).
     */
    @SerialName("ManaValueAtMostDynamic")
    @Serializable
    data class ManaValueAtMostDynamic(val amount: DynamicAmount) : CardPredicate {
        override val description: String = "with mana value ${amount.description} or less"

        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newAmount = amount.applyTextReplacement(replacer)
            return if (newAmount === amount) this else copy(amount = newAmount)
        }
    }

    /**
     * Mana value *exactly* equal to a [DynamicAmount] resolved when the predicate is checked — the
     * equality sibling of [ManaValueAtMostDynamic], and the open-ended counterpart of the fixed
     * [ManaValueEquals] / cast-{X} `manaValueEqualsX()`.
     *
     * Used by **Talion, the Kindly Lord** with `DynamicAmount.CastChoice(ChoiceSlot.CHOSEN_NUMBER)`
     * to read the number chosen as it entered ("a spell with mana value … equal to the chosen
     * number"). Per the printed ruling, an `{X}` spell's mana value on the stack already folds in
     * the X it was cast for, so no special handling is needed here.
     */
    @SerialName("ManaValueEqualsDynamic")
    @Serializable
    data class ManaValueEqualsDynamic(val amount: DynamicAmount) : CardPredicate {
        override val description: String = "with mana value equal to ${amount.description}"

        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newAmount = amount.applyTextReplacement(replacer)
            return if (newAmount === amount) this else copy(amount = newAmount)
        }
    }

    /**
     * Power *exactly* equal to a [DynamicAmount] resolved when the predicate is checked — the
     * dynamic counterpart of [PowerEquals]. An object with no power (a noncreature
     * spell) never matches, whatever the amount resolves to.
     */
    @SerialName("PowerEqualsDynamic")
    @Serializable
    data class PowerEqualsDynamic(val amount: DynamicAmount) : CardPredicate {
        override val description: String = "with power equal to ${amount.description}"

        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newAmount = amount.applyTextReplacement(replacer)
            return if (newAmount === amount) this else copy(amount = newAmount)
        }
    }

    /**
     * Power at most a [DynamicAmount] resolved when the predicate is checked — the power sibling of
     * [ManaValueAtMostDynamic] and the open-ended counterpart of the fixed [PowerAtMost] ("power X or
     * less, where X is the number of lands you control" — Invasion of Lorwyn). On a target filter
     * the cap is read when targets are chosen and again on resolution (CR 608.2b). An object with
     * no power (a noncreature spell) never matches, whatever the amount resolves to.
     */
    @SerialName("PowerAtMostDynamic")
    @Serializable
    data class PowerAtMostDynamic(val amount: DynamicAmount) : CardPredicate {
        override val description: String = "with power ${amount.description} or less"

        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newAmount = amount.applyTextReplacement(replacer)
            return if (newAmount === amount) this else copy(amount = newAmount)
        }
    }

    /**
     * Toughness *exactly* equal to a [DynamicAmount] resolved when the predicate is checked — the
     * dynamic counterpart of [ToughnessEquals]. An object with no toughness never matches.
     */
    @SerialName("ToughnessEqualsDynamic")
    @Serializable
    data class ToughnessEqualsDynamic(val amount: DynamicAmount) : CardPredicate {
        override val description: String = "with toughness equal to ${amount.description}"

        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newAmount = amount.applyTextReplacement(replacer)
            return if (newAmount === amount) this else copy(amount = newAmount)
        }
    }

    @SerialName("ManaValueIsEven")
    @Serializable
    data object ManaValueIsEven : CardPredicate {
        override val description: String = "with even mana value"
    }

    @SerialName("ManaValueIsOdd")
    @Serializable
    data object ManaValueIsOdd : CardPredicate {
        override val description: String = "with odd mana value"
    }

    /**
     * Matches a card whose printed mana cost contains a symbol of [kind] — "a card with {X} in its
     * mana cost" (Paradox Surveyor, [ManaSymbolKind.X]) or "a spell with {H} in its mana cost"
     * (Rage Extractor, [ManaSymbolKind.PHYREXIAN]: Phyrexian and hybrid Phyrexian pips, CR 107.4f).
     * This inspects the printed symbols, not the computed mana value or how the cost was paid — so
     * a spell cast with X=0, or with its `{R/P}` paid by 2 life, still matches — and a face-down
     * object (no mana cost, CR 708.2) never matches. The cast-record path returns `false` (a
     * record stores the mana value, not the printed cost).
     *
     * Closest neighbours: [ColoredManaSymbolsAtLeast] counts pips by colour, so it can't tell
     * `{R}` from `{R/P}`; [HasRepeatedManaSymbol] and [ManaCostIs] read the whole cost's shape.
     */
    @SerialName("HasManaSymbolInCost")
    @Serializable
    data class HasManaSymbolInCost(val kind: ManaSymbolKind) : CardPredicate {
        override val description: String = "with ${kind.oracleSymbol} in its mana cost"
    }

    /**
     * Matches a card whose printed mana cost holds the same mana symbol more than once —
     * `{1}{G}{G}`, `{X}{X}{R}`, `{R/G}{R/G}`. Exact symbols are compared (Jegantha, the
     * Wellspring's ruling): a hybrid `{R/G}` is a symbol of its own, distinct from `{R}` and `{G}`,
     * so `{R}{R/G}` has no repeat; each numeric generic symbol is one symbol, so `{4}{R}` has none.
     * Face-down objects (no mana cost, CR 708.2) and cards with no mana cost never match; the
     * cast-record path returns `false` (a record stores the mana value, not the printed cost).
     *
     * Jegantha's companion condition is `EachCard(Any.not(hasRepeatedManaSymbol))`. Closest
     * neighbours: [HasManaSymbolInCost] inspects one symbol; [ColoredManaSymbolsAtLeast] counts pips of
     * a colour set without telling `{W}{U}` from `{U}{U}`; [ManaCostIs] compares one whole cost.
     */
    @SerialName("HasRepeatedManaSymbol")
    @Serializable
    data object HasRepeatedManaSymbol : CardPredicate {
        override val description: String = "with a repeated mana symbol in its mana cost"
    }

    /**
     * Matches a card whose printed mana cost is exactly [manaCost] — "an artifact card with mana
     * cost {0} or {1}" (Urza's Saga, an [Or] of two). This compares the printed symbols, not the
     * mana value: per the Urza's Saga ruling a card costing `{U}` or `{X}` does not match `{1}` /
     * `{0}` even though its mana value does. A card with no mana cost (a land, Ancestral Vision)
     * is not a card with mana cost `{0}` — a printed `{0}` parses to a `{0}` symbol while no cost
     * parses to the empty cost — and face-down objects (no mana cost, CR 708.2) never match.
     *
     * Closest neighbours: [ManaValueEquals] reads the computed number, so it cannot tell `{1}`
     * from `{U}`; [HasManaSymbolInCost] inspects one symbol, not the whole cost.
     */
    @SerialName("ManaCostIs")
    @Serializable
    data class ManaCostIs(val manaCost: ManaCost) : CardPredicate {
        override val description: String = "with mana cost $manaCost"
    }

    /**
     * Matches an object whose printed mana cost contains at least [min] mana symbols of [colors]
     * — "a noncreature spell with one or more blue mana symbols in its mana cost" (Namor the
     * Sub-Mariner) with the default `min = 1`, and the same shape over every colour at a higher
     * threshold for Omnath, Locus of All's "if it has three or more colored mana symbols in its
     * mana cost" (`colors` = all five, `min = 3`).
     *
     * **Not the same as [HasColor].** Colour is a characteristic that layer-5 effects, colour
     * indicators and devoid can change; this reads the printed cost's pips. A blue-pipped spell
     * made colourless still matches, and a card that is blue only by colour indicator does not.
     *
     * Counting is [com.wingedsheep.sdk.core.ManaCost.coloredSymbolCount], shared with
     * [com.wingedsheep.sdk.scripting.values.EntityNumericProperty.ColoredManaSymbolCount] so the
     * "does it match" and the "how many" sides of one card can never disagree: hybrid and
     * Phyrexian pips count for their colour(s) (CR 107.4e/f), generic/colorless/`{X}` count for
     * none, and a pip that is two of the requested colours counts once. Face-down objects have no
     * mana cost (CR 708.2) and never match.
     *
     * This is a **per-object** read. A card that totals its pips across a chosen *group* — Baron
     * Helmut Zemo's "exile any number of black cards from your graveyard with fifteen or more
     * black mana symbols among their mana costs" — is not this predicate; it needs the count
     * aggregated over the selection, not a per-card threshold.
     */
    @SerialName("ColoredManaSymbolsAtLeast")
    @Serializable
    data class ColoredManaSymbolsAtLeast(
        val colors: List<Color>,
        val min: Int = 1
    ) : CardPredicate {
        init {
            // Both degenerate values would silently match *every* object (the count is 0 and
            // `0 >= 0`), which is never what a caller asking for coloured pips means.
            require(colors.isNotEmpty()) { "ColoredManaSymbolsAtLeast needs at least one color" }
            require(min >= 1) { "ColoredManaSymbolsAtLeast needs min >= 1, got $min" }
        }

        override val description: String =
            "with ${numberToWord(min)} or more ${colorPhrase(colors)} mana symbols in its mana cost"

        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val replaced = colors.replaceColorWords(replacer)
            return if (replaced != colors) copy(colors = replaced) else this
        }
    }

    // =============================================================================
    // Power/Toughness Predicates
    // =============================================================================

    @SerialName("PowerEquals")
    @Serializable
    data class PowerEquals(val value: Int) : CardPredicate {
        override val description: String = "with power $value"
    }

    /**
     * **Base** power exactly equal to [value] — "a creature with base power 1" (Rapid Augmenter,
     * Zinnia, Valley's Voice). A creature's base power is its power after copy effects,
     * characteristic-defining abilities and effects that *set* power (layers 1–7b), but before
     * any modification, counter or switch (7c–7e): a 1/1 with two +1/+1 counters and an anthem
     * still has base power 1, while a 3/3 turned into a 1/1 by a set-P/T effect has base power 1
     * too. Off the battlefield (no projection) it reads the printed power. An object with no
     * power never matches. [comparison] is [ComparisonOperator.LTE] for "base power 1 or less"
     * (Angelic Aberration).
     */
    @SerialName("BasePowerEquals")
    @Serializable
    data class BasePowerEquals(
        val value: Int,
        val comparison: ComparisonOperator = ComparisonOperator.EQ
    ) : CardPredicate {
        fun matches(actual: Int?): Boolean = actual != null && comparison.holds(actual, value)
        override val description: String = "with base power ${comparison.phraseFor(value)}"
    }

    /** The toughness sibling of [BasePowerEquals] — "base toughness 1" (Sword of the Squeak). */
    @SerialName("BaseToughnessEquals")
    @Serializable
    data class BaseToughnessEquals(
        val value: Int,
        val comparison: ComparisonOperator = ComparisonOperator.EQ
    ) : CardPredicate {
        fun matches(actual: Int?): Boolean = actual != null && comparison.holds(actual, value)
        override val description: String = "with base toughness ${comparison.phraseFor(value)}"
    }

    @SerialName("PowerAtMost")
    @Serializable
    data class PowerAtMost(val max: Int) : CardPredicate {
        override val description: String = "with power $max or less"
    }

    @SerialName("PowerAtLeast")
    @Serializable
    data class PowerAtLeast(val min: Int) : CardPredicate {
        override val description: String = "with power $min or greater"
    }

    @SerialName("ToughnessEquals")
    @Serializable
    data class ToughnessEquals(val value: Int) : CardPredicate {
        override val description: String = "with toughness $value"
    }

    @SerialName("ToughnessAtMost")
    @Serializable
    data class ToughnessAtMost(val max: Int) : CardPredicate {
        override val description: String = "with toughness $max or less"
    }

    @SerialName("ToughnessAtLeast")
    @Serializable
    data class ToughnessAtLeast(val min: Int) : CardPredicate {
        override val description: String = "with toughness $min or greater"
    }

    /** Power or toughness is at least the given value (OR logic) */
    @SerialName("PowerOrToughnessAtLeast")
    @Serializable
    data class PowerOrToughnessAtLeast(val min: Int) : CardPredicate {
        override val description: String = "with power or toughness $min or greater"
    }

    /** Power or toughness is at most the given value (OR logic) */
    @SerialName("PowerOrToughnessAtMost")
    @Serializable
    data class PowerOrToughnessAtMost(val max: Int) : CardPredicate {
        override val description: String = "with power or toughness $max or less"
    }

    /** Total power and toughness (sum) is at most the given value */
    @SerialName("TotalPowerAndToughnessAtMost")
    @Serializable
    data class TotalPowerAndToughnessAtMost(val max: Int) : CardPredicate {
        override val description: String = "with total power and toughness $max or less"
    }

    /** Toughness is strictly greater than power */
    @SerialName("ToughnessGreaterThanPower")
    @Serializable
    data object ToughnessGreaterThanPower : CardPredicate {
        override val description: String = "with toughness greater than its power"
    }

    /**
     * Power strictly greater than the projected power of a referenced entity. Mirrors
     * [ManaValueAtMostEntity] in shape and resolution: the entity is looked up via
     * [PredicateContext] (Source / Triggering / AffectedEntity), and the comparison reads
     * its [com.wingedsheep.sdk.model.CardComponent] power (projected when available).
     *
     * Used by Éowyn, Fearless Knight: "exile target creature an opponent controls with
     * greater power" — the candidate's power is compared against Éowyn's
     * ([EffectTarget.Self]) at target choice and at resolution-time legality re-check.
     */
    @SerialName("PowerGreaterThanEntity")
    @Serializable
    data class PowerGreaterThanEntity(val reference: EffectTarget.SingleEntity) : CardPredicate {
        override val description: String = "with power greater than ${reference.description}"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate = this
    }

    /** The exact printed "enchant …" restriction, independent of the available hosts. */
    @SerialName("HasEnchantAbility")
    @Serializable
    data class HasEnchantAbility(val host: GameObjectFilter) : CardPredicate {
        override val description: String = "with enchant ${host.description}"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newHost = host.applyTextReplacement(replacer)
            return if (newHost === host) this else copy(host = newHost)
        }
    }

    /**
     * An Aura, Equipment or Fortification card that could be attached to the referenced permanent
     * — "search your library for an Aura card that could enchant it" (Auratouched Mage), "return …
     * Aura and/or Equipment cards … attached to enchanted creature" where the ones that couldn't be
     * stay behind (Mantle of the Ancients). An Aura needs a host its printed "Enchant …" restriction
     * ([com.wingedsheep.sdk.model.CardScript.auraTarget]) admits; an Equipment needs a creature, a
     * Fortification a land; none may meet protection from it (CR 702.16c/d). Only attachment
     * legality is read, not targeting: a card put onto the battlefield attached isn't cast and
     * doesn't target (CR 303.4f), so hexproof and shroud don't matter. "You" in a restriction
     * ("Enchant creature you control") is the evaluating controller — the player who would put the
     * card onto the battlefield. Any other card never matches, and nor does an unresolvable
     * reference. With [candidateIsHost], the reference is the attachment and the filter picks
     * permanents it can legally attach to (Infectious Rage).
     */
    @SerialName("CouldAttachTo")
    @Serializable
    data class CouldAttachTo(
        val reference: EffectTarget.SingleEntity,
        val candidateIsHost: Boolean = false,
    ) : CardPredicate {
        override val description: String = if (candidateIsHost) "that ${reference.description} could attach to"
            else "that could be attached to ${reference.description}"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate = this
    }

    /**
     * Power less than or equal to the projected power of a referenced entity. Mirror of
     * [PowerGreaterThanEntity]; the entity is looked up via [PredicateContext]
     * (Source / Triggering / AffectedEntity) and the comparison reads its
     * [com.wingedsheep.sdk.model.CardComponent] power (projected when available).
     *
     * Used by Old Man of the Sea: "target creature with power less than or equal to this
     * creature's power" — the candidate's power is compared against the Old Man's
     * ([EffectTarget.Self]) at target choice and at resolution-time legality re-check.
     */
    @SerialName("PowerAtMostEntity")
    @Serializable
    data class PowerAtMostEntity(val reference: EffectTarget.SingleEntity) : CardPredicate {
        override val description: String = "with power less than or equal to ${reference.description}"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate = this
    }

    /**
     * Compares this object's numeric property with a late-bound amount (including another entity's
     * property). The general form of every "power / toughness / mana value compared with N" filter.
     *
     * With [amount] = [DynamicAmount.XValue] it reads the X chosen for the source spell/ability —
     * "creature with power X" (Ent-Draught Basin, `EQ`), "mana value X or less" (`manaValueAtMostX()`,
     * `LTE`), "power greater than or equal to the chosen number" (Expel the Interlopers, `GTE` after
     * `ChooseNumberThen` stamps X). While X is still unbound during legal-action enumeration (before
     * the player picks it) such a comparison matches permissively, so the action is offered; the
     * chosen X is enforced at activation/cast-time validation and at the CR 608.2b resolution
     * re-check. An X still unbound *during a resolution* matches nothing, so a lost X can't turn
     * "destroy each creature with power X or greater" into a board wipe.
     */
    @SerialName("CompareNumericProperty")
    @Serializable
    data class CompareNumericProperty(
        val property: CardNumericProperty,
        val operator: ComparisonOperator,
        val amount: DynamicAmount,
    ) : CardPredicate {
        override val description: String = "with ${property.description} ${operator.phrase} ${amount.description}"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val replaced = amount.applyTextReplacement(replacer)
            return if (replaced !== amount) copy(amount = replaced) else this
        }
    }

    /**
     * Power strictly less than the projected power of [reference] (e.g. "a creature with lesser
     * power" than the source — Rangers of Ithilien). Strict counterpart of [PowerAtMostEntity].
     */
    @SerialName("PowerLessThanEntity")
    @Serializable
    data class PowerLessThanEntity(val reference: EffectTarget.SingleEntity) : CardPredicate {
        override val description: String = "with power less than ${reference.description}"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate = this
    }

    /**
     * Projected power strictly greater than the object's own base power — "a creature with power
     * greater than its base power" (Kutzil, Malamet Exemplar; Baird, Argivian Recruiter).
     * Self-relative: the comparison reads the object's current (projected) power against its base
     * power — the same layers 1–7b value [BasePowerEquals] reads, so a CDA, a copy or a "has base
     * power N" effect sets the base, while a +1/+1 counter, an anthem or a temporary boost raises
     * power above it. A shrunk or unmodified creature does not qualify; off-battlefield objects
     * (no projected power) never match.
     */
    @SerialName("PowerGreaterThanBase")
    @Serializable
    data object PowerGreaterThanBase : CardPredicate {
        override val description: String = "with power greater than its base power"
    }

    // =============================================================================
    // Context-relative Predicates (Pipeline Variable References)
    // =============================================================================

    /** Matches cards that have a subtype matching a value stored in chosenValues[variableName] */
    @SerialName("HasSubtypeFromVariable")
    @Serializable
    data class HasSubtypeFromVariable(val variableName: String) : CardPredicate {
        override val description: String = "of the chosen type"
    }

    /** Matches cards that have a subtype matching any string in storedStringLists[listName] */
    @SerialName("HasSubtypeInStoredList")
    @Serializable
    data class HasSubtypeInStoredList(val listName: String) : CardPredicate {
        override val description: String = "of a type chosen this way"
    }

    /**
     * Matches cards that share at least one subtype with **each** subtype group stored
     * under the named key in the pipeline's `storedSubtypeGroups` map. A group is a
     * `Set<String>` of subtypes — typically produced by
     * [com.wingedsheep.sdk.scripting.effects.GatherSubtypesEffect] which reads an
     * entity collection from `storedCollections` and extracts each entity's projected
     * subtypes into a `List<Set<String>>`.
     *
     * Semantics: for every group `G_i` in the stored list, the card's subtype set `C`
     * must satisfy `C ∩ G_i ≠ ∅`. This is stricter than "shares a subtype with any
     * one group" but looser than "has a subtype in the intersection of groups" — e.g.,
     * tap {Elf, Warrior} + {Goblin, Rogue}, a Warrior-Rogue card matches (shares
     * Warrior with the first group and Rogue with the second) even though the
     * intersection is empty.
     *
     * Used by Cryptic Gateway: "creature card that shares a creature type with each
     * creature tapped this way".
     */
    @SerialName("HasSubtypeInEachStoredGroup")
    @Serializable
    data class HasSubtypeInEachStoredGroup(
        val groupName: String,
        /** One group is enough: "shares a creature type with **a** creature that convoked this spell". */
        val anyGroup: Boolean = false
    ) : CardPredicate {
        override val description: String =
            if (anyGroup) "that shares a creature type with one of them" else "that shares a creature type with each of them"
    }

    // =============================================================================
    // Source-relative Predicates
    // =============================================================================

    /** Matches creatures that are NOT of the type chosen on the source permanent */
    @SerialName("NotOfSourceChosenType")
    @Serializable
    data object NotOfSourceChosenType : CardPredicate {
        override val description: String = "that isn't of the chosen type"
    }

    /** Matches spells that share a creature subtype with the source permanent's projected types */
    @SerialName("SharesCreatureTypeWithSource")
    @Serializable
    data object SharesCreatureTypeWithSource : CardPredicate {
        override val description: String = "that shares a creature type with this creature"
    }

    /**
     * Matches a permanent that **convoked** the source object (CR 702.51c) — "each creature that
     * convoked it" (Zephyr Singer). Reads [com.wingedsheep.sdk.scripting.ChoiceSlot.CONVOKED_CREATURES]
     * off the source (its cast-choices bag on the battlefield, or the spell while it is still on the
     * stack) and requires the candidate to be the *same object* that tapped: one that left the
     * battlefield and came back since is a new object (CR 400.7) and doesn't match. Fails closed with
     * no source, and during layer projection.
     */
    @SerialName("ConvokedSource")
    @Serializable
    data object ConvokedSource : CardPredicate {
        override val description: String = "that convoked it"
    }

    /**
     * Matches the permanent the source **chose as it entered** — "the chosen permanent" of an
     * [com.wingedsheep.sdk.scripting.EntersWithChoice]`(ChoiceType.CREATURE_ON_BATTLEFIELD)`
     * replacement (Scheming Fence's "Activated abilities of the chosen permanent can't be
     * activated"), read from the source's [com.wingedsheep.sdk.scripting.ChoiceSlot.CREATURE] slot.
     * Only the same object matches: once the chosen permanent leaves the battlefield, a later
     * object the card becomes is a new one (CR 400.7) and no longer matches.
     *
     * The filter-shaped reader of the slot that
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.ChosenCreature] (an effect target) and
     * [com.wingedsheep.sdk.scripting.filters.unified.Scope.ChosenCreature] (a group scope) also read —
     * needed where an ability takes a [com.wingedsheep.sdk.scripting.filters.unified.GameObjectFilter]
     * (`PreventActivatedAbilities`, `GainActivatedAbilitiesOfPermanents`). Fails closed with no source.
     */
    @SerialName("ChosenBySource")
    @Serializable
    data object ChosenBySource : CardPredicate {
        override val description: String = "the chosen permanent"
    }

    /** Matches creatures that share a creature subtype with the triggering entity */
    @SerialName("SharesCreatureTypeWithTriggeringEntity")
    @Serializable
    data object SharesCreatureTypeWithTriggeringEntity : CardPredicate {
        override val description: String = "that shares a creature type with it"
    }

    /**
     * Matches objects that have the subtype chosen on the source permanent as it entered — its
     * chosen creature type ([com.wingedsheep.sdk.scripting.ChoiceSlot.CREATURE_TYPE]) or, failing
     * that, its chosen planeswalker type ([com.wingedsheep.sdk.scripting.ChoiceSlot.PLANESWALKER_TYPE],
     * Deification). Read from the source's CastChoicesComponent.
     */
    @SerialName("HasChosenSubtype")
    @Serializable
    data object HasChosenSubtype : CardPredicate {
        override val description: String = "of the chosen type"
    }

    /**
     * Matches objects whose color set includes the color chosen on the source
     * permanent (read from its CastChoicesComponent). Composable color analogue of
     * [HasChosenSubtype] — combine with a type predicate to express e.g. "an instant
     * or sorcery spell of the chosen color" (Harsh Judgment). When the source chose several
     * colors ("choose two colors"), it matches an object that is **at least one** of them
     * (Tablet of the Guilds). Colorless objects never match; if the source has no chosen
     * color, nothing matches.
     */
    @SerialName("SharesChosenColorWithSource")
    @Serializable
    data object SharesChosenColorWithSource : CardPredicate {
        override val description: String = "of the chosen color"
    }

    /** Matches creatures that share a creature subtype with the referenced entity */
    @SerialName("SharesCreatureTypeWith")
    @Serializable
    data class SharesCreatureTypeWith(val entity: EffectTarget.SingleEntity) : CardPredicate {
        override val description: String = when (entity) {
            is EffectTarget.Self -> "that shares a creature type with this creature"
            is EffectTarget.TriggeringEntity -> "that shares a creature type with it"
            else -> "that shares a creature type with ${entity.description}"
        }
    }

    /**
     * Matches objects that share a **card type** with the referenced entity — "that shares a card
     * type with it" (Confusion in the Ranks). The card-type sibling of [SharesCreatureTypeWith]
     * over the same [EffectTarget.SingleEntity] vocabulary: same shape, one axis up the type line.
     *
     * Both sides read *projected* types, so an animated artifact land shares "Creature" with an
     * entering creature and a permanent that has lost a type through a type-changing effect stops
     * sharing it. A reference that resolves to nothing matches nothing.
     *
     * Card types only — the supertypes (legendary, basic, snow) and the subtypes below them are
     * deliberately not compared, because "card type" is the printed term for exactly the middle
     * band of the type line (CR 205.2a). Reach for [SharesCreatureTypeWith] for the subtype axis.
     *
     * [among] narrows which shared card types count: empty means any card type; otherwise only a
     * type in [among] that both objects have — "target permanent an opponent controls that shares
     * one of those types with it", where "those types" are artifact, creature and land (Gauntlets
     * of Chaos). A shared enchantment doesn't qualify there.
     */
    @SerialName("SharesCardTypeWith")
    @Serializable
    data class SharesCardTypeWith(
        val entity: EffectTarget.SingleEntity,
        val among: Set<CardType> = emptySet()
    ) : CardPredicate {
        override val description: String = run {
            val what = if (among.isEmpty()) "a card type" else {
                val names = among.map { it.displayName.lowercase() }
                val listed = if (names.size < 3) names.joinToString(" or ")
                else names.dropLast(1).joinToString(", ") + ", or " + names.last()
                "one of the types $listed"
            }
            when (entity) {
                is EffectTarget.Self -> "that shares $what with this permanent"
                is EffectTarget.TriggeringEntity -> "that shares $what with it"
                else -> "that shares $what with ${entity.description}"
            }
        }
    }

    /**
     * Matches objects that share a card type with **any** card exiled with the asking ability's
     * source — "shares a card type with a card exiled with this creature" (Cemetery Illuminator).
     *
     * The pile-wide form of [SharesCardTypeWith]`(EffectTarget.LinkedExiledCard())`, which reads
     * one index. Cemetery Illuminator exiles on every enter *and* every attack, so its pile grows
     * and "a card exiled with this creature" means any of them — an index can't say that. Its
     * cycle-mate Cemetery Prowler already reads the same whole pile on the cost side
     * ([com.wingedsheep.sdk.scripting.CostReductionSource.SharedCardTypesWithLinkedExile]); this is
     * that reading as a filter.
     *
     * Card types only, per CR 205.2a and the cycle's shared ruling: legendary/basic/snow are
     * supertypes and Human/Equipment/Aura are subtypes, and none of them count. An empty pile — or
     * one whose cards have all since left exile — matches nothing.
     */
    @SerialName("SharesCardTypeWithLinkedExile")
    @Serializable
    data object SharesCardTypeWithLinkedExile : CardPredicate {
        override val description: String = "that shares a card type with a card exiled with this permanent"
    }

    /**
     * Matches objects whose **name** equals that of **any** card exiled with the asking ability's
     * source — "spells with the same name as a card exiled with Circu" (Circu, Dimir Lobotomist).
     *
     * The name axis of [SharesCardTypeWithLinkedExile], and the pile-wide form of
     * [SharesNameWith]`(EffectTarget.LinkedExiledCard())`, which reads one index. Circu exiles on
     * every blue *and* every black spell you cast, so its pile grows without bound and "a card
     * exiled with Circu" means any of them — an index can't say that.
     *
     * Printed names on both sides: a card in exile and a card in a hand/library have no battlefield
     * projection whose name a Layer-3 effect could have changed, so this is a plain name comparison
     * (the same reading [SharesCardTypeWithLinkedExile] takes for type lines). An empty pile — or
     * one whose cards have all since left exile — matches nothing. Fails closed with no source in
     * context.
     */
    @SerialName("SharesNameWithLinkedExile")
    @Serializable
    data object SharesNameWithLinkedExile : CardPredicate {
        override val description: String = "with the same name as a card exiled with this permanent"
    }

    /** Matches objects that share a color with the referenced entity */
    @SerialName("SharesColorWith")
    @Serializable
    data class SharesColorWith(val entity: EffectTarget.SingleEntity) : CardPredicate {
        override val description: String = when (entity) {
            is EffectTarget.Self -> "that shares a color with this permanent"
            is EffectTarget.TriggeringEntity -> "that shares a color with it"
            else -> "that shares a color with ${entity.description}"
        }
    }

    /**
     * Matches objects whose mana value **equals** the referenced entity's mana value — "that shares
     * a mana value with the exiled card" (Thought Prison). The mana-value sibling of
     * [SharesColorWith] over the same [EffectTarget.SingleEntity] vocabulary, so the two compose into the
     * "shares a color or mana value with X" wording without either half knowing about the other.
     *
     * Both sides are read from base card data (mana value is not a projected characteristic — no
     * layer changes it), so the reference may be a card in any zone. A reference that resolves to
     * nothing matches nothing. Note that mana value 0 is a real value that matches: a colorless
     * 0-cost artifact spell *does* share a mana value with an exiled land, exactly as printed.
     */
    @SerialName("SharesManaValueWith")
    @Serializable
    data class SharesManaValueWith(val entity: EffectTarget.SingleEntity) : CardPredicate {
        override val description: String = when (entity) {
            is EffectTarget.Self -> "that shares a mana value with this permanent"
            is EffectTarget.TriggeringEntity -> "that shares a mana value with it"
            else -> "that shares a mana value with ${entity.description}"
        }
    }

    /**
     * Matches objects whose name **equals** the referenced entity's name — "a land with the same
     * name as the exiled card" (Extraplanar Lens). The name sibling of [SharesManaValueWith] over
     * the same [EffectTarget.SingleEntity] vocabulary, and the entity-referencing counterpart of
     * [SharesNameWithYourCard], which searches a filter over your cards in a zone instead
     * of naming one object.
     *
     * Names are read from *projected* state with a fall back to base card data, so a permanent
     * renamed by a text-changing effect (CR 613.1c) is compared under its new name while a
     * reference outside the battlefield — an Imprint pile's exiled card, which has no projection
     * entry — is compared under its printed one. A reference that resolves to nothing matches
     * nothing, which is what keeps an un-imprinted Extraplanar Lens inert. A blank name never
     * matches, so a nameless token is never "the same name as" anything.
     */
    @SerialName("SharesNameWith")
    @Serializable
    data class SharesNameWith(
        val entity: EffectTarget.SingleEntity,
        /** Compare with any card spliced onto this spell, using its choices on the stack. */
        val splicedOnto: Boolean = false
    ) : CardPredicate {
        override val description: String = if (splicedOnto) {
            "with the same name as a card spliced onto ${entity.description}"
        } else when (entity) {
            is EffectTarget.Self -> "with the same name as this permanent"
            is EffectTarget.TriggeringEntity -> "with the same name as it"
            is EffectTarget.LinkedExiledCard -> "with the same name as the exiled card"
            else -> "with the same name as ${entity.description}"
        }
    }

    /**
     * Matches objects that share a color with the recipient of the in-flight damage,
     * and are not that recipient. Only meaningful inside a damage replacement's source
     * filter, where the engine supplies the recipient. Combine with a type predicate to
     * express "another creature that shares a color" — Well-Laid Plans uses
     * `GameObjectFilter.Creature` + this predicate. Colorless on either side never matches.
     */
    @SerialName("SharesColorWithRecipient")
    @Serializable
    data object SharesColorWithRecipient : CardPredicate {
        override val description: String = "that shares a color with it"
    }

    /**
     * Matches objects that share a color with the mana a land produced when it was tapped for mana
     * — the mana of the [com.wingedsheep.sdk.scripting.EventPattern.PermanentTappedForMana] event that
     * triggered the resolving ability ("If that creature shares a color with the mana that land
     * produced" — C.A.M.P.). Colorless is a type of mana but not a color (CR 106.1a–b), so it shares none; outside such
     * a trigger nothing matches. The sibling of [SharesColorWithRecipient], whose reference is the
     * damage recipient rather than a mana event; neither [SharesColorWith] (an object reference) nor
     * [HasChosenColor] (a choice made during resolution) can name mana.
     */
    @SerialName("SharesColorWithTriggeringMana")
    @Serializable
    data object SharesColorWithTriggeringMana : CardPredicate {
        override val description: String = "that shares a color with the mana that land produced"
    }

    /**
     * Matches objects that share a color with at least one permanent the evaluating player
     * controls matching [filter]. Used by Ringsight ("a card that shares a color with a legendary
     * creature you control") with `filter = GameObjectFilter.Creature.legendary()`. The colors of
     * the controlled permanents are read from projected state (so anthem/devotion-style color
     * grants are honored). Colorless candidates never match.
     */
    @SerialName("SharesColorWithPermanentYouControl")
    @Serializable
    data class SharesColorWithPermanentYouControl(val filter: GameObjectFilter) : CardPredicate {
        override val description: String = "that shares a color with ${filter.description} you control"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Matches objects whose name equals that of at least one of the evaluating player's cards in
     * [zone] matching [filter] — on the battlefield (the default) a permanent they **control**,
     * anywhere else a card in their own [zone] (a graveyard, hand, library or exile are owned
     * zones). The name-sharing sibling of [SharesColorWithPermanentYouControl].
     *
     * - Key to the Side-Door — "a legendary card with the same name as a legendary permanent you
     *   control": `filter = GameObjectFilter.Permanent.legendary()`.
     * - Frostpyre Arcanist — "an instant or sorcery card with the same name as a card in your
     *   graveyard": `zone = Zone.GRAVEYARD`, `filter = GameObjectFilter.Any`.
     * - Under [Not], the "doesn't have the same name as …" restrictions: The Apprentice's Folly's
     *   "… as a token you control" (`filter = GameObjectFilter.Token`) and Yenna, Redtooth Regent's
     *   "… as **another** permanent you control" (`filter = GameObjectFilter.Permanent`,
     *   [excludeSelf] = true). [excludeSelf] leaves the candidate out of the compared set so an
     *   object never disqualifies itself; two objects sharing a name still disqualify each other.
     * - Mitotic Manipulation — "if it has the same name as a permanent": [anyController] = true widens
     *   the battlefield pool to every permanent, whoever controls it. It is ignored in other zones,
     *   which stay the evaluating player's own.
     *
     * Names are compared exactly and read through the projection on both sides (falling back to
     * the card's own name), so a Layer 3 name-changing effect (Witness Protection, Honest Work) is
     * respected. A nameless object — a face-down permanent or a face-down exiled card (CR 708.2a)
     * — never shares a name (CR 201.2a). Outside a controller's scope it never matches — so the
     * [Not] form matches. Only the live evaluator can answer it; matchers without the game state in
     * scope (layer projection, cast permissions, cast records) fail closed on both it and its [Not]
     * form.
     */
    @SerialName("SharesNameWithYourCard")
    @Serializable
    data class SharesNameWithYourCard(
        val filter: GameObjectFilter,
        val excludeSelf: Boolean = false,
        val zone: Zone = Zone.BATTLEFIELD,
        val anyController: Boolean = false,
    ) : CardPredicate {
        override val description: String = buildString {
            val noun = filter.description
            append("with the same name as ")
            append(if (excludeSelf) "another " else if (noun.firstOrNull()?.lowercaseChar()?.let { it in "aeiou" } == true) "an " else "a ")
            append(noun)
            append(
                when {
                    zone != Zone.BATTLEFIELD -> " in your ${zone.noun}"
                    anyController -> ""
                    else -> " you control"
                }
            )
        }
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Matches objects whose name equals that of at least one permanent matching [filter] that is
     * **attached to** [host] — a player or a permanent. Under [Not], "a Curse card that doesn't have
     * the same name as a Curse attached to enchanted player" (Curse of Misfortunes:
     * `host = PlayerRef(Player.EnchantedPlayer)`, `filter = GameObjectFilter.Enchantment.withSubtype("Curse")`).
     *
     * The two closest types don't take this pool: [SharesNameWith] compares against one named
     * object, and [SharesNameWithYourCard]'s pool is keyed by the evaluating player (what they
     * control, or a zone they own) — the Curses on an opponent are controlled by anyone. Here the
     * pool is the host's attachments, whoever controls them.
     *
     * Names are read through the projection on both sides (falling back to the card's own name),
     * and a nameless object never shares a name (CR 201.2a). A host that resolves to nothing has no
     * attachments, so the positive form matches nothing and the [Not] form matches everything.
     * Like [SharesNameWithYourCard], only the live evaluator can answer it.
     */
    @SerialName("SharesNameWithAttachment")
    @Serializable
    data class SharesNameWithAttachment(
        val host: EffectTarget,
        val filter: GameObjectFilter,
    ) : CardPredicate {
        override val description: String = buildString {
            val noun = filter.description
            append("with the same name as ")
            append(if (noun.firstOrNull()?.lowercaseChar()?.let { it in "aeiou" } == true) "an " else "a ")
            append(noun)
            append(" attached to ")
            append(host.description)
        }
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Matches creature cards that share **no** creature type with any permanent the evaluating
     * player controls matching [filter]. Used by Radagast the Brown ("a creature card that doesn't
     * share a creature type with a creature you control") with `filter = GameObjectFilter.Creature`.
     * The creature types of the controlled permanents are read from projected state, so granted
     * types (changelings, type-changing effects) are honored. A candidate with no creature types of
     * its own shares none, so it matches.
     */
    @SerialName("DoesNotShareCreatureTypeWithPermanentYouControl")
    @Serializable
    data class DoesNotShareCreatureTypeWithPermanentYouControl(val filter: GameObjectFilter) : CardPredicate {
        override val description: String = "that doesn't share a creature type with ${filter.description} you control"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Matches cards that share **no** land type with any permanent the evaluating player
     * controls matching [filter]. Used by Hiveheart Shaman ("a basic land card that doesn't
     * share a land type with a land you control") with `filter = GameObjectFilter.Land`. The
     * land types of the controlled permanents are read from projected state, so type-changing
     * effects are honored. A candidate with no land types of its own shares none, so it matches.
     */
    @SerialName("DoesNotShareLandTypeWithPermanentYouControl")
    @Serializable
    data class DoesNotShareLandTypeWithPermanentYouControl(val filter: GameObjectFilter) : CardPredicate {
        override val description: String = "that doesn't share a land type with ${filter.description} you control"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    // =============================================================================
    // Stack Item Type Predicates
    // =============================================================================

    /**
     * Matches activated or triggered abilities on the stack (not spells).
     * Used by cards like Stifle: "Counter target activated or triggered ability."
     */
    @SerialName("IsActivatedOrTriggeredAbility")
    @Serializable
    data object IsActivatedOrTriggeredAbility : CardPredicate {
        override val description: String = "activated or triggered ability"
    }

    /**
     * Matches only triggered abilities on the stack (not activated abilities or spells).
     * Used by cards like Kirol, Attentive First-Year: "Copy target triggered ability you control."
     */
    @SerialName("IsTriggeredAbility")
    @Serializable
    data object IsTriggeredAbility : CardPredicate {
        override val description: String = "triggered ability"
    }

    /**
     * Matches only activated abilities on the stack (not triggered abilities or spells).
     * Mana abilities never use the stack, so they can't be matched. Used by cards like
     * Bind: "Counter target activated ability." (Stifle counters either kind and uses the
     * broader [IsActivatedOrTriggeredAbility].)
     */
    @SerialName("IsActivatedAbility")
    @Serializable
    data object IsActivatedAbility : CardPredicate {
        override val description: String = "activated ability"
    }

    /**
     * Matches only **loyalty abilities** on the stack — activated abilities with a loyalty symbol
     * in their cost (CR 606.2). A copy of a loyalty ability is one too: it copies the ability,
     * cost included. Used by Verdant Command: "Counter target loyalty ability of a planeswalker."
     */
    @SerialName("IsLoyaltyAbility")
    @Serializable
    data object IsLoyaltyAbility : CardPredicate {
        override val description: String = "loyalty ability"
    }

    /**
     * Matches a permanent that has at least one intrinsic activated ability that isn't a
     * mana ability (and isn't a loyalty ability). Backed by the precomputed
     * `CardComponent.hasNonManaActivatedAbility` flag, so abilities granted by other
     * continuous effects are not counted. Used by Tsabo's Web: "Each land with an activated
     * ability that isn't a mana ability doesn't untap during its controller's untap step." — a layer
     * static, which can only read what is printed. Targeting, gathering and costs use
     * [StatePredicate.HasActivatedAbilities], which sees granted and removed abilities.
     */
    @SerialName("HasNonManaActivatedAbility")
    @Serializable
    data object HasNonManaActivatedAbility : CardPredicate {
        override val description: String = "with an activated ability that isn't a mana ability"
    }

    /**
     * Matches a permanent or graveyard card that has at least one intrinsic activated ability of
     * any kind — mana, loyalty, or otherwise — activatable from the battlefield. Backed by the
     * precomputed `CardComponent.hasActivatedAbility` flag, so abilities granted by other
     * continuous effects are not counted. Unlike [HasNonManaActivatedAbility] this DOES count mana
     * abilities. For questions asked without a game: Zirda's companion condition ("each permanent
     * card in your starting deck has an activated ability"). In a game use
     * [StatePredicate.HasActivatedAbilities].
     */
    @SerialName("HasActivatedAbility")
    @Serializable
    data object HasActivatedAbility : CardPredicate {
        override val description: String = "with an activated ability"
    }

    /**
     * Matches a card with a cycling ability — plain cycling or any typecycling variant
     * (typecycling is a variant of cycling, CR 702.29e). Backed by the precomputed
     * `CardComponent.hasCycling` flag stamped from the card's printed keyword abilities. Used by
     * Rooting Moloch: "exile target card with a cycling ability from your graveyard."
     */
    @SerialName("HasCycling")
    @Serializable
    data object HasCycling : CardPredicate {
        override val description: String = "with a cycling ability"
    }

    /**
     * Matches a card with a kicker ability — kicker, multikicker (a kicker variant, CR 702.33c) or
     * "kicker [A] and/or [B]". Not Offspring, Bargain, Squad or a flash-timing unlock, which ride the
     * same optional-additional-cost rail but are not kicker. Backed by the precomputed
     * `CardComponent.hasKicker` flag stamped from the card's printed keyword abilities. Used by
     * Murasa Sproutling: "return target card with a kicker ability from your graveyard to your hand."
     */
    @SerialName("HasKicker")
    @Serializable
    data object HasKicker : CardPredicate {
        override val description: String = "with a kicker ability"
    }

    /**
     * Matches a land one of whose mana abilities could produce colorless mana ({C}) — Wastes, an
     * Eldrazi Temple, a land granted "{T}: Add {C}". Like [com.wingedsheep.sdk.scripting.values.ManaColorSet.LandsCouldProduce]
     * it reads the abilities' effects, not their costs or whether the land is tapped (Reflecting
     * Pool / Fellwar Stone rulings), and a land that has lost all abilities produces nothing. A
     * nonland never matches.
     *
     * The colorless half of "add one mana of any **type** that a land you control could produce"
     * (Naga Vitalist): the colors come from `ManaColorSet.LandsCouldProduce`, and `{C}` is a
     * second mana ability gated on `Exists(Land.youControl().couldProduceColorlessMana())`.
     */
    @SerialName("CouldProduceColorlessMana")
    @Serializable
    data object CouldProduceColorlessMana : CardPredicate {
        override val description: String = "that could produce colorless mana"
    }

    /**
     * Matches a spell or ability on the stack at least one of whose chosen targets
     * matches [subfilter]. Player targets are skipped (they aren't card-like and have
     * no game-object filter to match against). Used by cards like Teferi's Response
     * ("target spell or ability ... that targets a land you control").
     *
     * The subfilter is evaluated in the same [com.wingedsheep.engine.handlers.PredicateContext]
     * as the outer match — so "you control" inside the subfilter resolves against the
     * outer chooser, exactly as for any other filter.
     *
     * A subfilter that names no zone means permanents on the battlefield (CR 109.2): "a spell
     * that targets a creature" ignores a creature card targeted in a graveyard and a creature
     * spell targeted on the stack. Add `currentlyIn(zone)` to the subfilter to look elsewhere.
     *
     * [only] is "that targets **only** a single creature" / "only this creature" (Muck Drubb,
     * Torchling): one object was chosen for every instance of the word "target" — players count as
     * objects here, and a target that has since become illegal still counts — and that object
     * matches [subfilter] now (CR 115.9c). Unlike
     * [StatePredicate.HasSingleTarget], a spell aimed at the same creature three times qualifies.
     * Same axis as [com.wingedsheep.sdk.scripting.events.SpellCastPredicate.TargetsMatching.only].
     */
    @SerialName("TargetsMatching")
    @Serializable
    data class TargetsMatching(
        val subfilter: GameObjectFilter,
        val only: Boolean = false,
        val includePlayers: Boolean = false,
    ) : CardPredicate {
        override val description: String =
            (if (only) "that targets only ${subfilter.description}" else "that targets ${subfilter.description}") +
                if (includePlayers) " or player" else ""
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newSubfilter = subfilter.applyTextReplacement(replacer)
            return if (newSubfilter !== subfilter) copy(subfilter = newSubfilter) else this
        }
    }

    /**
     * Matches a spell or ability on the stack at least one of whose chosen targets is a player
     * that [player] names, read relative to the filter's chooser — the player half of
     * [TargetsMatching], which skips player targets. [Player.You]
     * is "an instant or sorcery spell that targets you" (Shell of the Last Kappa);
     * [Player.EachOpponent] is "that targets an opponent".
     *
     * It asks only whether *some* chosen target is that player, so a spell that targets you and
     * a creature still matches.
     */
    @SerialName("TargetsPlayer")
    @Serializable
    data class TargetsPlayer(val player: Player) : CardPredicate {
        override val description: String = "that targets ${player.description}"
    }

    /**
     * Matches a spell or ability on the stack that **would destroy** at least one permanent
     * matching [subfilter] if it resolved right now — "counter target spell if it would destroy a
     * land you control" (Equinox). Where [TargetsMatching] reads only the chosen targets, this
     * reads what the object's effect does: a destroy aimed at one of its targets, or a "destroy
     * all/each …" sweep whose group currently holds a matching permanent.
     *
     * Only destruction the text performs directly and unconditionally counts (the Equinox
     * rulings): a destroy behind a "may", a choice, a condition or a random outcome, a sacrifice,
     * or lethal damage (the game rules destroy that creature, not the spell) never matches.
     * The subfilter is evaluated in the outer [com.wingedsheep.engine.handlers.PredicateContext],
     * so `Land.youControl()` is relative to the filter's chooser, as in [TargetsMatching].
     */
    @SerialName("WouldDestroy")
    @Serializable
    data class WouldDestroy(val subfilter: GameObjectFilter) : CardPredicate {
        /** "that would destroy a land you control" — the controller scope after the noun, as printed. */
        override val description: String
            get() {
                val noun = subfilter.copy(controllerPredicate = null)
                val scope = subfilter.controllerPredicate?.description?.takeIf { it.isNotEmpty() }
                return listOfNotNull("that would destroy ${noun.indefiniteArticle} ${noun.description}", scope)
                    .joinToString(" ")
            }
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newSubfilter = subfilter.applyTextReplacement(replacer)
            return if (newSubfilter !== subfilter) copy(subfilter = newSubfilter) else this
        }
    }

    /**
     * Matches an **activated or triggered ability on the stack** whose *source* (CR 113.7 — the
     * object that generated it) matches [subfilter]. The "from a creature source" / "from an
     * artifact source" clause: Echo, Perceptive Prodigy and Scientist Supreme of A.I.M.
     *
     * An ability on the stack is its own object (CR 113.3b/c) and carries none of its source's
     * characteristics, so a plain type predicate applied to the ability entity can never be true.
     * This predicate is the redirection: it re-points the match at the ability's source and
     * evaluates [subfilter] there, which is why the restriction is a `CardPredicate` composed into
     * the ordinary ability filter rather than a bespoke `TargetRequirement`. It composes with
     * everything else the same way — `and`/`or`/`not`, controller predicates, any subfilter the SDK
     * can express (`Creature`, `Artifact`, `Creature.youControl()`, a subtype, …) — instead of
     * forcing a new target type per source category.
     *
     * **Last known information.** Once an ability is on the stack it exists independently of its
     * source, and the source is routinely gone by the time the ability is targeted — a dies trigger's
     * source is already in the graveyard, a self-sacrifice ability's source is already sacrificed
     * (CR 113.7a, and CR 608.2b for the resolution-time re-check). Once the source
     * has paid itself as a cost or left the battlefield while the ability is on the stack, the engine
     * reads the `EntitySnapshot` frozen on the stack object at that moment, so "from an artifact
     * source" matches a cracked Clue's draw ability and "from a creature source" a crewed Vehicle
     * that has since died. Otherwise the live source answers, wherever it is.
     *
     * Applied to a spell on the stack, or to any object that is not an ability, this is false — a
     * spell is its own source and the clause deliberately does not reach it.
     *
     * **Known limits of that last-known read**:
     *  - a *token* source that was already gone when its trigger was put onto the stack (a dies
     *    trigger) has no snapshot there and stays unmatchable;
     *  - the snapshot answers the characteristics a "from an X source" clause is written against
     *    (types, keywords, token-ness, controller, …); a predicate it can't answer doesn't match.
     */
    @SerialName("AbilitySourceMatches")
    @Serializable
    data class AbilitySourceMatches(val subfilter: GameObjectFilter) : CardPredicate {
        override val description: String =
            "from ${subfilter.indefiniteArticle} ${subfilter.description} source"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val newSubfilter = subfilter.applyTextReplacement(replacer)
            return if (newSubfilter !== subfilter) copy(subfilter = newSubfilter) else this
        }
    }

    // =============================================================================
    // Composite Predicates
    // =============================================================================

    @SerialName("And")
    @Serializable
    data class And(val predicates: List<CardPredicate>) : CardPredicate {
        override val description: String = predicates.joinToString(" ") { it.description }
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val new = predicates.applyTextReplacement(replacer)
            return if (new == predicates) this else And(new)
        }
    }

    @SerialName("Or")
    @Serializable
    data class Or(val predicates: List<CardPredicate>) : CardPredicate {
        override val description: String = predicates.joinToString(" or ") { it.description }
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val new = predicates.applyTextReplacement(replacer)
            return if (new == predicates) this else Or(new)
        }
    }

    @SerialName("Not")
    @Serializable
    data class Not(val predicate: CardPredicate) : CardPredicate {
        override val description: String = "non-${predicate.description}"
        override fun applyTextReplacement(replacer: TextReplacer): CardPredicate {
            val new = predicate.applyTextReplacement(replacer)
            return if (new === predicate) this else Not(new)
        }
    }
}

/**
 * How a colour set reads inside a "…mana symbols in its mana cost" phrase. All five colours is
 * oracle's "colored" (Omnath, Locus of All: "three or more colored mana symbols"); anything
 * narrower is listed — "blue", "blue or red".
 */
private fun colorPhrase(colors: List<Color>): String =
    if (colors.toSet() == Color.entries.toSet()) "colored"
    else colors.joinToString(" or ") { it.displayName.lowercase() }
