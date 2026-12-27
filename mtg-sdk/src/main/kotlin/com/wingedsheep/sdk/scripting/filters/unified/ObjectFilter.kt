package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import kotlinx.serialization.Serializable

/**
 * Universal filter for matching game objects (cards, permanents, spells).
 * Composes CardPredicate, StatePredicate, and ControllerPredicate for flexible filtering.
 *
 * This replaces the scattered filter types (CardFilter, CountFilter, etc.) with a unified,
 * composable approach.
 *
 * Note: Named GameObjectFilter to distinguish from other filter types in the SDK
 *
 * The fluent builders (`tapped()`, `youControl()`, `withColor(…)`, …) live on
 * [ObjectFilterBuilder], shared with [com.wingedsheep.sdk.scripting.filters.unified.TargetFilter]
 * and [com.wingedsheep.sdk.scripting.filters.unified.GroupFilter].
 *
 * ## Usage Examples
 *
 * ```kotlin
 * // Simple type filter
 * GameObjectFilter.Creature
 *
 * // Creature with specific properties
 * GameObjectFilter.Creature.withColor(Color.BLACK).tapped()
 *
 * // Controlled creatures
 * GameObjectFilter.Creature.youControl()
 *
 * // Complex filter: tapped creatures with power 2 or less that opponent controls
 * GameObjectFilter.Creature
 *     .tapped()
 *     .powerAtMost(2)
 *     .opponentControls()
 * ```
 */
@Serializable
data class GameObjectFilter(
    val cardPredicates: List<CardPredicate> = emptyList(),
    val statePredicates: List<StatePredicate> = emptyList(),
    val controllerPredicate: ControllerPredicate? = null,
    /**
     * Recursive union: when non-empty, an object matches this filter only if it matches
     * the base predicates above AND at least one of these sub-filters. This is what the
     * [or] infix builds, and it is the only faithful way to express a *heterogeneous* OR —
     * one whose branches carry different state/controller predicates (e.g. "artifact or
     * tapped creature", where the tapped restriction applies only to the creature branch).
     * Each branch is a full [GameObjectFilter], so it composes to any depth.
     */
    val anyOf: List<GameObjectFilter> = emptyList()
) : TextReplaceable<GameObjectFilter>, ObjectFilterBuilder<GameObjectFilter> {
    val description: String
        get() = buildDescription()

    /** True for [Any]: nothing restricts what matches. Same answer as `== Any`, without comparing lists. */
    val matchesEverything: Boolean
        get() = cardPredicates.isEmpty() && statePredicates.isEmpty() && controllerPredicate == null && anyOf.isEmpty()

    /**
     * The English indefinite article ("a" or "an") for this filter's type name.
     * Derived from the card predicates' leading type word (e.g. "artifact", "equipment"),
     * not from the full [description] — which may include "you control" prefixes
     * that would give the wrong first letter.
     *
     * Reads the predicates in [orderedCardPredicates] order, the same order [description] renders
     * them in, so the article always agrees with the word it precedes: "**an** Elf creature", not
     * "a Elf creature". Category choices and cost prompts pair the two directly.
     */
    val indefiniteArticle: String
        get() {
            if (basicLandWithSubtypes()) return "a"
            val typeWord = orderedCardPredicates().firstOrNull()?.description?.trim()
                ?: if (anyOf.isNotEmpty()) return anyOf.first().indefiniteArticle
                else description.trim()
            val first = typeWord.firstOrNull()?.lowercaseChar() ?: return "a"
            return if (first in "aeiou") "an" else "a"
        }

    /**
     * Card predicates in rendering order: type negations and color adjectives first, then subtypes, then the card
     * type, because Magic templates them that way — "white permanent", "green Elf creature",
     * "Frog, Rabbit, or Squirrel creature", never "permanent white" or "creature Wolf". A stable
     * partition, so every other pairing keeps its original insertion order.
     */
    private fun orderedCardPredicates(): List<CardPredicate> {
        // Card-type negations (nonartifact / nonland / noncreature / nonenchantment) lead, as
        // Oracle templates them: "nonartifact creature", never "creature nonartifact".
        val (negations, rest0) = cardPredicates.partition { it.isTypeNegation() }
        val (colors, others) = rest0.partition { it.isColorAdjective() }
        val (subtypes, rest) = others.partition {
            it is CardPredicate.HasSubtype || it is CardPredicate.HasAnyOfSubtypes
        }
        return negations + colors + subtypes + rest
    }

    /** "Not this card type" predicates — adjectives ahead of the noun ("nonland permanent"). */
    private fun CardPredicate.isTypeNegation(): Boolean =
        this == CardPredicate.IsNonartifact || this == CardPredicate.IsNonland ||
            this == CardPredicate.IsNoncreature || this == CardPredicate.IsNonenchantment

    /** Color predicates that read as an adjective ahead of the noun ("nonblack", "multicolored", "white or blue"). */
    private fun CardPredicate.isColorAdjective(): Boolean =
        this is CardPredicate.HasColor || this is CardPredicate.NotColor ||
            this == CardPredicate.IsColorless || this == CardPredicate.IsMulticolored ||
            this == CardPredicate.IsMonocolored ||
            (this is CardPredicate.Or && predicates.all { it.isColorAdjective() })

    /** True when [description] is an adjective with no noun: "red", "legendary", "suspected", "red or black". */
    val readsAsAdjective: Boolean
        get() = !matchesEverything && controllerPredicate == null && anyOf.all { it.readsAsAdjective } &&
            statePredicates.all { it.isAdjective() } &&
            cardPredicates.all {
                it.isColorAdjective() || it == CardPredicate.IsLegendary || it == CardPredicate.IsNonlegendary ||
                    it == CardPredicate.IsSnow || it == CardPredicate.IsNontoken
            }

    /**
     * A basic land narrowed by land type reads the way Oracle prints it — "basic Island, Swamp, or
     * Mountain", not "basic land Island, Swamp, or Mountain": the subtype names the land on its own.
     */
    private fun basicLandWithSubtypes(): Boolean =
        CardPredicate.IsBasicLand in cardPredicates &&
            cardPredicates.any { it is CardPredicate.HasSubtype || it is CardPredicate.HasAnyOfSubtypes }

    /** The type words — "basic Island, Swamp, or Mountain", "Wolf creature", "artifact or enchantment". */
    private fun typeWords(): String = buildString {
        if (basicLandWithSubtypes()) {
            val (subtypes, rest) = cardPredicates
                .filter { it != CardPredicate.IsBasicLand }
                .partition { it is CardPredicate.HasSubtype || it is CardPredicate.HasAnyOfSubtypes }
            append("basic ")
            (subtypes + rest).forEach { predicate ->
                append(predicate.description)
                append(" ")
            }
        } else {
            orderedCardPredicates().forEach { predicate ->
                append(predicate.description)
                append(" ")
            }
        }
        if (anyOf.isNotEmpty()) {
            append(anyOf.joinToString(" or ") { it.description })
        }
    }.trim()

    /**
     * State predicates split by where English puts them: a one-word adjective ("tapped",
     * "attacking", "face-down") goes ahead of the noun, a clause ("entered the battlefield this
     * turn", "with counters") after it — "creature that entered the battlefield this turn", never
     * "entered the battlefield this turn creature". With no type words there is no noun to trail,
     * so every predicate leads, as before.
     */
    private fun splitStatePredicates(): Pair<List<String>, List<String>> {
        if (typeWords().isEmpty()) return statePredicates.map { it.description } to emptyList()
        val (lead, trail) = statePredicates.partition { it.isAdjective() }
        return lead.map { it.description } to trail.map { it.trailingClause() }
    }

    private fun StatePredicate.isAdjective(): Boolean = when (this) {
        is StatePredicate.Or -> predicates.all { it.isAdjective() }
        is StatePredicate.And -> predicates.all { it.isAdjective() }
        is StatePredicate.Not -> predicate.isAdjective()
        else -> ' ' !in description.trim()
    }

    /** A trailing predicate led by a finite verb takes a relative "that": "creature that attacked this turn". */
    private fun StatePredicate.trailingClause(): String {
        val text = description.trim()
        val first = text.substringBefore(' ')
        val finiteVerb = first in TRAILING_FINITE_VERBS || (first == "dealt" && " by " !in text)
        return if (finiteVerb) "that $text" else text
    }

    private fun buildDescription(): String {
        val (lead, trail) = splitStatePredicates()
        val controller = controllerPredicate?.description?.takeIf { it.isNotEmpty() }
        return (listOfNotNull(controller) + lead + typeWords() + trail)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .trim()
            .ifEmpty { "card" }
    }

    /**
     * This filter as a plural noun phrase over permanents, the controller after the noun as Oracle
     * prints it: "creatures you control", "artifacts an opponent controls".
     */
    val pluralPermanentDescription: String
        get() {
            val controller = controllerPredicate?.description?.takeIf { it.isNotEmpty() }
                ?: return permanentNounPhrase(plural = true)
            return copy(controllerPredicate = null).permanentNounPhrase(plural = true, scope = controller)
        }

    /**
     * This filter as a singular noun phrase over permanents, the controller after the noun as Oracle
     * prints it: "artifact you control", "nonland permanent an opponent controls". Pair it with
     * [indefiniteArticle] for "choose an artifact you control".
     */
    val singularPermanentDescription: String
        get() {
            val controller = controllerPredicate?.description?.takeIf { it.isNotEmpty() }
                ?: return permanentNounPhrase(plural = false)
            return copy(controllerPredicate = null).permanentNounPhrase(plural = false, scope = controller)
        }

    /**
     * This filter as a noun phrase over permanents, with the controller [scope] placed where Oracle
     * puts it — after the noun, ahead of any trailing clause: "Frog, Rabbit, Raccoon, or Squirrel
     * creature**s** you control that entered the battlefield this turn". A filter with no type words
     * names a "permanent". Used where a battlefield collection is described in running text.
     */
    internal fun permanentNounPhrase(plural: Boolean, scope: String? = null): String {
        val (lead, trail) = splitStatePredicates()
        val controller = controllerPredicate?.description?.takeIf { it.isNotEmpty() }
        val types = typeWords()
        // "nontoken" / "token" alone is an adjective, not a noun: "nontoken permanents", not "nontokens".
        val adjectiveOnly = anyOf.isEmpty() && cardPredicates.isNotEmpty() &&
            cardPredicates.all { it == CardPredicate.IsToken || it == CardPredicate.IsNontoken }
        val noun = when {
            types.isEmpty() -> if (plural) "permanents" else "permanent"
            adjectiveOnly -> if (plural) "$types permanents" else "$types permanent"
            !plural -> types
            anyOf.isNotEmpty() -> "$types permanents"
            else -> pluralizeLastWord(types)
        }
        return (listOfNotNull(controller) + lead + noun + listOfNotNull(scope) + trail)
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }

    private fun pluralizeLastWord(words: String): String {
        val last = words.substringAfterLast(' ')
        val plural = when {
            last.equals("Equipment", ignoreCase = true) -> last
            last.endsWith("s") -> last
            last.endsWith("y") && last.length > 1 && last[last.length - 2] !in "aeiou" -> last.dropLast(1) + "ies"
            else -> last + "s"
        }
        return words.dropLast(last.length) + plural
    }

    // =============================================================================
    // Pre-built Common Filters
    // =============================================================================

    companion object {
        /** First words of state-predicate descriptions that are finite verbs and so need a "that". */
        private val TRAILING_FINITE_VERBS = setOf(
            "entered", "was", "attacked", "blocked", "became", "couldn't", "has", "had",
        )

        /** Match any object */
        val Any = GameObjectFilter()

        /** An empty disjunction matches nothing, including for mana produced by a departed source. */
        val None = GameObjectFilter(cardPredicates = listOf(CardPredicate.Or(emptyList())))

        // Type filters
        val Creature = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsCreature))
        val Land = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsLand))
        val BasicLand = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsBasicLand))
        val NonbasicLand = GameObjectFilter(
            cardPredicates = listOf(CardPredicate.IsLand, CardPredicate.Not(CardPredicate.IsBasicLand))
        )
        private val basicLandTypes = Subtype.ALL_BASIC_LAND_TYPES.map { CardPredicate.HasBasicLandType(it) }
        internal val BasicLandTypeCategories = basicLandTypes.map { Any.withCardPredicate(it) }

        /**
         * A land with one of the five basic land types (CR 205.3i) — Boseiju, Who Endures' "a
         * land card with a basic land type". Deliberately *not* [BasicLand]: a shockland
         * (`Land — Forest Island`) or Dryad Arbor qualifies, and a basic is only the common case.
         */
        val LandWithBasicLandType = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.IsLand,
                CardPredicate.Or(basicLandTypes)
            )
        )
        val Artifact = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsArtifact))
        val Enchantment = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsEnchantment))
        val Planeswalker = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsPlaneswalker))
        val Battle = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsBattle))
        internal val PermanentTypeCategories = listOf(Artifact, Creature, Enchantment, Land, Planeswalker, Battle)
        val Instant = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsInstant))
        val Sorcery = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsSorcery))
        val Kindred = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsKindred))
        val Permanent = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsPermanent))
        val Nonland = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsNonland))
        /** An instant, a sorcery or any other card that isn't a permanent card (CR 110.4a's complement). */
        val Nonpermanent = GameObjectFilter(cardPredicates = listOf(CardPredicate.Not(CardPredicate.IsPermanent)))
        /**
         * "The chosen permanent" — the permanent the source chose as it entered
         * ([CardPredicate.ChosenBySource]); no type word, so it reads as just that.
         */
        val ChosenBySource = GameObjectFilter(cardPredicates = listOf(CardPredicate.ChosenBySource))
        val NonlandPermanent = GameObjectFilter(
            cardPredicates = listOf(CardPredicate.IsNonland, CardPredicate.IsPermanent)
        )
        val Noncreature = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsNoncreature))
        val Nonenchantment = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsNonenchantment))
        val Nonartifact = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsNonartifact))
        val Token = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsToken))
        val Multicolored = GameObjectFilter(cardPredicates = listOf(CardPredicate.IsMulticolored))

        // Combined type filters
        val InstantOrSorcery = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(listOf(CardPredicate.IsInstant, CardPredicate.IsSorcery))
            )
        )

        /** Instant, sorcery, or a card with an Adventure — Frantic Firebolt's graveyard tally. */
        val InstantSorceryOrAdventure = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(
                    listOf(CardPredicate.IsInstant, CardPredicate.IsSorcery, CardPredicate.HasAdventure)
                )
            )
        )
        val CreatureOrPlaneswalker = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(listOf(CardPredicate.IsCreature, CardPredicate.IsPlaneswalker))
            )
        )
        /** "Creature, planeswalker, or battle" — the March of the Machine damage-spell wording. */
        val CreaturePlaneswalkerOrBattle = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(listOf(CardPredicate.IsCreature, CardPredicate.IsPlaneswalker, CardPredicate.IsBattle))
            )
        )
        val CreatureOrLand = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(listOf(CardPredicate.IsCreature, CardPredicate.IsLand))
            )
        )
        val CreatureOrSorcery = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(listOf(CardPredicate.IsCreature, CardPredicate.IsSorcery))
            )
        )
        val CreatureOrEnchantment = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(listOf(CardPredicate.IsCreature, CardPredicate.IsEnchantment))
            )
        )
        val ArtifactOrEnchantment = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(listOf(CardPredicate.IsArtifact, CardPredicate.IsEnchantment))
            )
        )

        /**
         * Artifact, enchantment, or token — the permanents bargain lets you sacrifice
         * (CR 702.166a). "Token" is not a card type, so it's an independent alternative here:
         * a Food artifact token, an Aura, and a plain 1/1 creature token all qualify, while a
         * nontoken creature does not.
         */
        val ArtifactEnchantmentOrToken = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(
                    listOf(
                        CardPredicate.IsArtifact,
                        CardPredicate.IsEnchantment,
                        CardPredicate.IsToken,
                    )
                )
            )
        )
        val CreatureOrArtifact = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(listOf(CardPredicate.IsCreature, CardPredicate.IsArtifact))
            )
        )
        // A Vehicle is always an artifact carrying the Vehicle subtype, so matching the subtype
        // alone identifies it. Used for "creature and/or Vehicle" wording (Rip, Spawn Hunter).
        val CreatureOrVehicle = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(listOf(CardPredicate.IsCreature, CardPredicate.HasSubtype(Subtype.VEHICLE)))
            )
        )
        val ArtifactOrLand = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(listOf(CardPredicate.IsArtifact, CardPredicate.IsLand))
            )
        )

        /**
         * Artifact, enchantment, or land — the "flexible Naturalize" target family
         * (Creeping Mold, Fade from History). Sits alongside [ArtifactOrEnchantment]
         * and [ArtifactOrLand] as the third member of the same union family.
         */
        val ArtifactEnchantmentOrLand = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(
                    listOf(
                        CardPredicate.IsArtifact,
                        CardPredicate.IsEnchantment,
                        CardPredicate.IsLand,
                    )
                )
            )
        )
        val ArtifactCreature = GameObjectFilter(
            cardPredicates = listOf(CardPredicate.IsArtifact, CardPredicate.IsCreature)
        )
        val ArtifactCreatureOrEnchantment = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(
                    listOf(
                        CardPredicate.IsArtifact,
                        CardPredicate.IsCreature,
                        CardPredicate.IsEnchantment
                    )
                )
            )
        )
        val NoncreaturePermanent = GameObjectFilter(
            cardPredicates = listOf(CardPredicate.IsNoncreature, CardPredicate.IsPermanent)
        )
        val Historic = GameObjectFilter(
            cardPredicates = listOf(
                CardPredicate.Or(listOf(
                    CardPredicate.IsArtifact,
                    CardPredicate.IsLegendary,
                    CardPredicate.HasSubtype(Subtype("Saga"))
                ))
            )
        )
    }

    override fun mapObjectFilter(transform: (GameObjectFilter) -> GameObjectFilter) = transform(this)

    // =============================================================================
    // Composition
    // =============================================================================

    /**
     * Combine with another filter using AND logic.
     *
     * Both sides may carry the *same* controller predicate (or only one side any), but two
     * *different* controller predicates are rejected: silently keeping one of them was the
     * old fail-open behavior, and there is no single right merge (AND-ing `youControl` with
     * `opponentControls` is unsatisfiable, while "owned by you AND controlled by an
     * opponent" is a real MTG concept). State the intent explicitly with a composed
     * [ControllerPredicate.And] via [withControllerPredicate] instead.
     */
    infix fun and(other: GameObjectFilter): GameObjectFilter {
        require(
            controllerPredicate == null ||
                other.controllerPredicate == null ||
                controllerPredicate == other.controllerPredicate
        ) {
            "Cannot AND two filters with different controller predicates " +
                "('${controllerPredicate?.description}' vs '${other.controllerPredicate?.description}'). " +
                "Compose them explicitly with withControllerPredicate(ControllerPredicate.And(...))."
        }
        // A node holds one union. For (A or B) and (C or D), share the right
        // union beneath each left branch, keeping both sets of common gates here.
        val branches = when {
            anyOf.isEmpty() -> other.anyOf
            other.anyOf.isEmpty() -> anyOf
            else -> {
                val right = GameObjectFilter(anyOf = other.anyOf)
                anyOf.map { it and right }
            }
        }
        return copy(
            cardPredicates = cardPredicates + other.cardPredicates,
            statePredicates = statePredicates + other.statePredicates,
            controllerPredicate = controllerPredicate ?: other.controllerPredicate,
            anyOf = branches
        )
    }

    /**
     * Combine with another filter using OR logic.
     *
     * A *homogeneous* OR — both branches sharing the same state and controller gate and
     * differing only in card-type predicates (e.g. `Creature.youControl() or
     * Artifact.youControl()`) — collapses to a single [CardPredicate.Or] under that shared
     * gate. This is the flat representation the whole engine already understands (including
     * lord / subtype resolution), so the common case stays simple.
     *
     * A *heterogeneous* OR, whose branches carry different state/controller predicates
     * (e.g. `Artifact or Creature.tapped()` — the tapped restriction binds only to the
     * creature branch), cannot be flattened and instead builds the recursive [anyOf] union,
     * where each branch is matched as a complete filter.
     */
    infix fun or(other: GameObjectFilter): GameObjectFilter {
        val homogeneous = controllerPredicate == other.controllerPredicate &&
            statePredicates == other.statePredicates &&
            anyOf.isEmpty() && other.anyOf.isEmpty()
        return if (homogeneous) {
            GameObjectFilter(
                cardPredicates = listOf(
                    CardPredicate.Or(
                        listOf(cardPredicates.toConjunction(), other.cardPredicates.toConjunction())
                    )
                ),
                statePredicates = statePredicates,
                controllerPredicate = controllerPredicate
            )
        } else {
            GameObjectFilter(anyOf = listOf(this, other))
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): GameObjectFilter {
        val newPredicates = cardPredicates.applyTextReplacement(replacer)
        val newAnyOf = anyOf.applyTextReplacement(replacer)
        val newStatePredicates = statePredicates.applyTextReplacement(replacer)
        return if (newPredicates !== cardPredicates || newAnyOf !== anyOf || newStatePredicates !== statePredicates)
            copy(cardPredicates = newPredicates, anyOf = newAnyOf, statePredicates = newStatePredicates) else this
    }
}

/** Wraps a list of predicates into a single conjunction; returns the single element if only one. */
private fun List<CardPredicate>.toConjunction(): CardPredicate =
    if (isEmpty()) CardPredicate.And(emptyList())
    else if (size == 1) first() else CardPredicate.And(this)
