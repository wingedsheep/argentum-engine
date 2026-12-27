package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import com.wingedsheep.sdk.scripting.text.replaceTypeWords
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Grants a creature subtype to a group of permanents.
 * Used for Dub: "Enchanted creature is a Knight in addition to its other types."
 *
 * This is a Layer 4 (type-changing) continuous effect that adds a subtype.
 *
 * NOTE: [filter] defaults to the **source**, unlike [ModifyStats] and [GrantKeyword], which
 * default to the attached creature. An Aura granting a subtype to the creature it enchants
 * MUST pass `Filters.EnchantedCreature` explicitly, or it will silently grant the subtype to
 * itself and leave the enchanted creature untouched — the failure is invisible without a
 * scenario test that asserts the subtype on the *host*.
 *
 * With the default source filter, printed at the top of the card's own script and unconditional,
 * this is the "[this] is also a [subtype]" characteristic-defining ability (CR 604.3 — Tajuru
 * Paragon). It then functions in every zone: see
 * [com.wingedsheep.sdk.model.CardDefinition.selfDefinedSubtypes].
 *
 * @property subtype The creature subtype to add (e.g., "Knight")
 * @property filter What this ability applies to; defaults to the source, NOT the enchanted creature
 * @property includeOwnedCardsOutsideBattlefield Whether cards the controller owns outside the
 *   battlefield and the stack that match the card predicates of [filter] have the subtype too
 *   (Dune Chanter). No printed card extends a fixed subtype to spells, so unlike [GrantCardType]
 *   there is no flag for them.
 */
@SerialName("GrantSubtype")
@Serializable
data class GrantSubtype(
    val subtype: String,
    val filter: GroupFilter = GroupFilter.source(),
    val includeOwnedCardsOutsideBattlefield: Boolean = false
) : StaticAbility {
    override val description: String = "is a $subtype in addition to its other types" +
        if (includeOwnedCardsOutsideBattlefield) "; so are your matching cards outside the battlefield" else ""
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newSubtype = replacer.replaceCreatureType(subtype)
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newSubtype == subtype && newFilter === filter) this
        else copy(subtype = newSubtype, filter = newFilter)
    }
}

/**
 * Grants the creature type chosen as the source entered (resolved from the source's
 * `CastChoicesComponent`) to a group, in addition to their other types. The chosen-value
 * counterpart to [GrantSubtype], mirroring [GrantChosenColor]'s relationship to [GrantColor].
 * Used by Leyline of Transformation / Conspiracy / Xenograft: "Creatures you control are the
 * chosen type in addition to their other types."
 *
 * This is a Layer 4 (type-changing) continuous effect. "The chosen type" is the creature type the
 * source chose as it entered or, failing that, its chosen basic land type — Thran Portal ("As this
 * land enters, choose a basic land type. This land is the chosen type in addition to its other
 * types."), which thereby gains that type's intrinsic mana ability. If the source chose neither,
 * no subtype is added.
 *
 * The [filter] half is the standard battlefield projection (Layer 4). The two cross-zone flags
 * extend the grant beyond the battlefield, modeling the Conspiracy / Leyline-of-Transformation
 * clause "The same is true for creature spells you control and creature cards you own that aren't
 * on the battlefield":
 *  - [includeControlledSpells] — creature **spells the source's controller controls** (on the
 *    stack) are also the chosen type.
 *  - [includeOwnedCardsOutsideBattlefield] — creature **cards the source's controller owns** in
 *    any non-battlefield, non-stack zone (hand, library, graveyard, exile, command) are also the
 *    chosen type.
 *
 * Type-changing statics are projected through the layer system, which iterates only the
 * battlefield, so the cross-zone flags are honored by a separate overlay (`ProjectedState`'s
 * cross-zone grant list, consulted by every subtype read-site for non-battlefield objects)
 * rather than by Layer 4 projection. Leave both flags `false` for battlefield-only effects
 * like Xenograft.
 *
 * @property filter Which battlefield permanents are affected (typically `AllCreaturesYouControl`).
 * @property includeControlledSpells Whether creature spells the controller controls are also the type.
 * @property includeOwnedCardsOutsideBattlefield Whether creature cards the controller owns outside
 *   the battlefield are also the type.
 * @property replacesCreatureTypes Whether the affected objects lose their other creature types
 *   (Conspiracy: "Creatures you control are the chosen type", with no "in addition"). The other
 *   subtypes they have stay (CR 205.1a), and without a chosen creature type nothing changes.
 */
@SerialName("GrantChosenSubtype")
@Serializable
data class GrantChosenSubtype(
    val filter: GroupFilter = GroupFilter.source(),
    val includeControlledSpells: Boolean = false,
    val includeOwnedCardsOutsideBattlefield: Boolean = false,
    val replacesCreatureTypes: Boolean = false
) : StaticAbility {
    override val description: String = buildString {
        append("${filter.description} are the chosen type")
        if (!replacesCreatureTypes) append(" in addition to their other types")
        if (includeControlledSpells || includeOwnedCardsOutsideBattlefield) {
            append("; so are your creature spells and creature cards outside the battlefield")
        }
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Grants every creature type to the target, in addition to its existing types,
 * without granting the Changeling keyword. Used for cards like Stalactite Dagger:
 * "Equipped creature ... is all creature types." The card text doesn't say
 * "changeling", so the equipped creature shouldn't display a Changeling badge.
 *
 * This is a Layer 4 (type-changing) continuous effect. The two cross-zone flags work exactly as
 * on [GrantChosenSubtype] — Maskwood Nexus: "Creatures you control are every creature type. The
 * same is true for creature spells you control and creature cards you own that aren't on the
 * battlefield."
 *
 * @property filter What this ability applies to (typically AttachedCreature for Equipment)
 * @property includeControlledSpells Whether creature spells the controller controls are also every type.
 * @property includeOwnedCardsOutsideBattlefield Whether creature cards the controller owns outside
 *   the battlefield are also every type.
 */
@SerialName("IsAllCreatureTypes")
@Serializable
data class IsAllCreatureTypes(
    val filter: GroupFilter = GroupFilter.attachedCreature(),
    val includeControlledSpells: Boolean = false,
    val includeOwnedCardsOutsideBattlefield: Boolean = false
) : StaticAbility {
    override val description: String = buildString {
        append("is all creature types")
        if (includeControlledSpells || includeOwnedCardsOutsideBattlefield) {
            append("; so are your creature spells and creature cards outside the battlefield")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * The permanents matching [filter] **have the creature types of the object [source] names**,
 * replacing their own (CR 205.1a) while keeping every non-creature subtype.
 *
 * The type half of the "copy some characteristics of another object" family: [source] is an
 * ordinary [com.wingedsheep.sdk.scripting.targets.EffectTarget.SingleEntity], so the same static reads a card
 * exiled with this permanent (`LinkedExiledCard()` — Duplicant), the source itself, or any other
 * reference the evaluator can resolve. Pair it with
 * [SetBasePowerToughnessDynamicStatic] fed `DynamicAmount.EntityProperty(source, Power/Toughness)`
 * for the full "has the power, toughness, and creature types of X" sentence.
 *
 * This is a Layer 4 (TYPE) continuous effect, re-read on every projection pass — so the gainer's
 * types track the referenced object live (Duplicant's ruling: "constantly updated if the exiled
 * card's power and/or toughness change" applies to its types too). When [source] resolves to
 * nothing, or the object it names has no creature types, only [retainedTypes] remains.
 *
 * [retainedTypes] is the printed "It's still a Shapeshifter." rider — types the gainer keeps
 * *in addition* to the ones it copies. It exists as a field rather than a separate
 * [GrantSubtype] static because both would land in Layer 4 with the same timestamp, and a
 * `SetCreatureSubtypes` applied after an `AddSubtype` would silently wipe it.
 *
 * @property source The object whose creature types are copied.
 * @property retainedTypes Creature types the gainer keeps regardless of what it copies.
 * @property filter Which permanents gain the types (defaults to the source permanent itself).
 */
@SerialName("HasCreatureTypesOf")
@Serializable
data class HasCreatureTypesOf(
    val source: com.wingedsheep.sdk.scripting.targets.EffectTarget.SingleEntity,
    val retainedTypes: Set<String> = emptySet(),
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = buildString {
        append("${filter.description} has the creature types of ${source.description}")
        if (retainedTypes.isNotEmpty()) {
            append(". It's still ")
            append(retainedTypes.sorted().joinToString(" and ") { "a $it" })
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newRetained = retainedTypes.replaceTypeWords(replacer)
        return if (newFilter !== filter || newRetained != retainedTypes)
            copy(filter = newFilter, retainedTypes = newRetained) else this
    }
}

/**
 * Adds a card type (e.g., "CREATURE") to the target permanent, in addition to its other types.
 * Used for Spacecraft Station mechanic: "It's an artifact creature at 7+."
 *
 * This is a Layer 4 (type-changing) continuous effect that adds a card type.
 *
 * The two cross-zone flags extend the grant beyond the battlefield, the card-type twin of
 * [GrantChosenSubtype]'s flags — Encroaching Mycosynth's "The same is true for permanent spells
 * you control and nonland permanent cards you own that aren't on the battlefield":
 *  - [includeControlledSpells] — spells the source's controller controls (on the stack) that
 *    match [filter]'s card predicates also have [cardType].
 *  - [includeOwnedCardsOutsideBattlefield] — cards the source's controller owns in any
 *    non-battlefield, non-stack zone that match [filter]'s card predicates also have [cardType].
 *
 * Off the battlefield only [filter]'s *card* predicates (type, colour, …) decide which objects
 * qualify, read against printed characteristics; its controller/state predicates describe the
 * battlefield half. So `filter = GroupFilter(GameObjectFilter.NonlandPermanent.youControl())`
 * reaches "permanent spells" and "nonland permanent cards" without a second filter.
 *
 * @property cardType The card type to add (e.g., "CREATURE", "ARTIFACT")
 * @property filter What this ability applies to
 * @property includeControlledSpells Whether matching spells the controller controls gain the type.
 * @property includeOwnedCardsOutsideBattlefield Whether matching cards the controller owns outside
 *   the battlefield gain the type.
 */
@SerialName("GrantCardType")
@Serializable
data class GrantCardType(
    val cardType: String,
    val filter: GroupFilter = GroupFilter.source(),
    val includeControlledSpells: Boolean = false,
    val includeOwnedCardsOutsideBattlefield: Boolean = false
) : StaticAbility {
    override val description: String = buildString {
        append("is also ${if (cardType.first().lowercaseChar() in "aeiou") "an" else "a"} ${cardType.lowercase()}")
        if (includeControlledSpells || includeOwnedCardsOutsideBattlefield) {
            append("; so are your matching spells and cards outside the battlefield")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * Removes a card type (e.g., "CREATURE") from the target permanent.
 * The mirror of [GrantCardType] — a Layer 4 (type-changing) continuous effect.
 *
 * Used by Impending ("isn't a creature until the last time counter is removed"), gated
 * behind a [ConditionalStaticAbility]. General-purpose: any "it's no longer a [type]"
 * effect can reuse it.
 *
 * @property cardType The card type to remove (e.g., "CREATURE", "ARTIFACT")
 * @property filter What this ability applies to
 */
@SerialName("RemoveCardType")
@Serializable
data class RemoveCardType(
    val cardType: String,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "isn't ${
        if (cardType.first().lowercaseChar() in "aeiou") "an" else "a"
    } ${cardType.lowercase()}"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * Grants a supertype (e.g., Legendary) to the target permanent.
 * Used for On Serra's Wings: "Enchanted creature is legendary."
 *
 * This is a Layer 4 (type-changing) continuous effect that adds a supertype.
 *
 * @property supertype The supertype to add (e.g., "LEGENDARY")
 * @property filter What this ability applies to (typically AttachedCreature for auras)
 * @property ownedZones Zones other than the battlefield where cards the controller owns that match
 *   the card predicates of [filter] have the supertype too. A set of zones instead of the
 *   `includeOwnedCardsOutsideBattlefield` flag of [GrantCardType], because "land cards in your
 *   library are basic" (Rootpath Purifier) leaves out the cards in every other zone.
 */
@SerialName("GrantSupertype")
@Serializable
data class GrantSupertype(
    val supertype: String,
    val filter: GroupFilter = GroupFilter.attachedCreature(),
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val ownedZones: Set<Zone> = emptySet()
) : StaticAbility {
    override val description: String = "is ${supertype.lowercase()}"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * Adds a color to the target permanent.
 * Used for Deep Freeze: "Enchanted creature is a blue Wall in addition to its other colors and types."
 *
 * This is a Layer 5 (color-changing) continuous effect that adds a color.
 *
 * @property color The color to add
 * @property filter What this ability applies to (typically AttachedCreature for auras)
 */
@SerialName("GrantColor")
@Serializable
data class GrantColor(
    val color: Color,
    val filter: GroupFilter = GroupFilter.attachedCreature()
) : StaticAbility {
    override val description: String = "is ${color.name.lowercase()} in addition to its other colors"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newColor = replacer.replaceColor(color)
        return if (newFilter === filter && newColor == color) this
        else copy(filter = newFilter, color = newColor)
    }
}

/**
 * "[filter] are [colors]" — a Layer 5 color-*setting* effect (CR 613.1e): the affected objects'
 * colors become exactly [colors], replacing whatever they were; an empty set is "are colorless".
 * Its siblings [GrantColor] / [GrantChosenColor] *add* a color ("in addition to its other
 * colors") and can't express replacing or removing them.
 *
 * [filter] is the battlefield half. [offBattlefield] extends the effect past the battlefield to
 * the spells [offBattlefield] controls and the cards they own in every other zone (hand, library,
 * graveyard, exile, command), read relative to this permanent's controller — `null` (the default)
 * is battlefield-only, [Player.You] is "the same is true for spells you control and cards you own
 * that aren't on the battlefield", [Player.Each] is every player's (Mycosynth Lattice: "All cards
 * that aren't on the battlefield, spells, and permanents are colorless"). The card predicates of
 * [filter] (e.g. nonland) also qualify which off-battlefield objects are reached, matched against
 * their printed characteristics. Off the battlefield the effect is an overlay the color read-sites
 * consult (`ProjectedState.colorsOf`), since layer projection iterates only permanents.
 *
 * Printed with `filter = GroupFilter.source()` and no [offBattlefield] reach, it is the card's own
 * characteristic-defining ability — "Sphinx of the Guildpact is all colors" (CR 604.3a). Such an
 * ability is folded into `CardDefinition.colors` (`selfDefinedColors`), so the card has those colors
 * in every zone, and is not projected again as a timestamped layer-5 effect (CR 613.3).
 *
 * @property fixedColor The text prints no word for [colors], as "the chosen color" asked about color by color
 *   (Shifting Sky), so a text change leaves it (CR 612.2).
 */
@SerialName("SetColors")
@Serializable
data class SetColors(
    val colors: Set<Color>,
    val filter: GroupFilter,
    val offBattlefield: Player? = null,
    val fixedColor: Boolean = false
) : StaticAbility {
    init {
        require(offBattlefield == null || offBattlefield == Player.You || offBattlefield == Player.Each || offBattlefield == Player.EachOpponent) {
            "SetColors.offBattlefield must be null, You, Each or EachOpponent, was $offBattlefield"
        }
    }

    override val description: String = buildString {
        append(filter.description)
        // "[This] is all colors" (Sphinx of the Guildpact) reads singular; a group reads plural.
        append(if (filter.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self) " is" else " are")
        append(when {
            colors.isEmpty() -> " colorless"
            colors.size == com.wingedsheep.sdk.core.Color.entries.size -> " all colors"
            else -> " ${colors.joinToString(" and ") { it.name.lowercase() }}"
        })
    }

    /**
     * True for the self-colour CDA shape — the source itself, battlefield-only reach. Printed at the
     * top of a card's script it is folded into `CardDefinition.colors` (`selfDefinedColors`) and not
     * projected again; the one test both sides read.
     */
    val isSelfColorShape: Boolean
        get() = offBattlefield == null && filter == GroupFilter.source()

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newColors = if (fixedColor) colors else colors.replaceColorWords(replacer)
        return if (newFilter === filter && newColors == colors) this else copy(colors = newColors, filter = newFilter)
    }
}

/**
 * Adds the chosen color (resolved from the source's `CastChoicesComponent`) to the target.
 * Used for auras like Shimmerwilds Growth: "Enchanted land is the chosen color."
 *
 * This is a Layer 5 (color-changing) continuous effect. If the source has no chosen color
 * (e.g., somehow on the battlefield without a choice), no color is added.
 *
 * @property filter What this ability applies to (typically AttachedCreature for auras;
 *   for enchant-land auras use `GroupFilter.attachedCreature()` — it resolves to whatever
 *   permanent the aura is attached to via `AttachedToComponent`). It is the battlefield half.
 * @property offBattlefield Extends the grant past the battlefield, exactly as [SetColors]'
 *   `offBattlefield` does: to the spells that player set controls and the cards they own in every
 *   other zone, read relative to this permanent's controller — `null` (the default) is
 *   battlefield-only, [Player.Each] is Painter's Servant's "All cards that aren't on the
 *   battlefield, spells, and permanents are the chosen color in addition to their other colors".
 *   [filter]'s card predicates qualify the off-battlefield objects reached. It shares the
 *   off-battlefield color overlay with [SetColors], folded in layer order, so a later Mycosynth
 *   Lattice still makes everything colorless.
 */
@SerialName("GrantChosenColor")
@Serializable
data class GrantChosenColor(
    val filter: GroupFilter = GroupFilter.attachedCreature(),
    val offBattlefield: Player? = null
) : StaticAbility {
    init {
        require(offBattlefield == null || offBattlefield == Player.You || offBattlefield == Player.Each || offBattlefield == Player.EachOpponent) {
            "GrantChosenColor.offBattlefield must be null, You, Each or EachOpponent, was $offBattlefield"
        }
    }

    override val description: String =
        if (offBattlefield == null) "is the chosen color"
        else "${filter.description} are the chosen color in addition to their other colors"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * "All instances of color words in the text of spells and permanents are changed to the chosen
 * color word." (Swirl the Mists)
 *
 * A global Layer 3 text-changing effect (CR 613.1c, CR 612). The chosen color is read from the
 * source's `CastChoicesComponent`, so pair it with `EntersWithChoice(ChoiceType.COLOR)`. While the
 * source is on the battlefield, every color word in the rules text of every spell and permanent —
 * protection colors, color-word filters ("nonblack", "target red creature"), color-keyed amounts —
 * reads as the chosen color. It changes *words*, not objects: mana symbols, card names and an
 * object's actual colors are untouched (CR 612.2). It covers spells as they're cast (targets are
 * chosen against the changed text) and permanents that enter later. Until a color is chosen it
 * changes nothing.
 */
@SerialName("ChangeAllColorWordsToChosenColor")
@Serializable
data object ChangeAllColorWordsToChosenColor : StaticAbility {
    override val description: String =
        "All instances of color words in the text of spells and permanents are changed to the chosen color word"
}

/**
 * The affected permanents, or every card in graveyards ([affectedZone]), lose all abilities.
 * Used for Deep Freeze: "Enchanted creature loses all other abilities."
 * Also used for Humility, Overwhelming Splendor, and similar effects.
 *
 * This is a Layer 6 (ABILITY) continuous effect that clears all keywords and
 * suppresses activated, triggered, and static abilities.
 *
 * [exceptManaAbilities] is "lose all abilities except mana abilities" (Blood Sun): keywords,
 * statics, triggered and non-mana activated abilities go, but each affected object keeps its
 * mana abilities (CR 605.1a — abilities that produce mana, not ones that cost it). A full
 * removal applied alongside it still takes the mana abilities too.
 *
 * [affectedZone] is the zone the affected objects are in. `Zone.GRAVEYARD` is "Cards in graveyards
 * lose all abilities" (Yixlid Jailer): the source still functions on the battlefield, and every
 * card in every graveyard loses its flashback, graveyard-activated and graveyard-triggered
 * abilities, keywords and characteristic-defining power and toughness. That form reaches *all* such
 * cards unconditionally, so it takes neither a narrower [filter] nor [exceptManaAbilities].
 *
 * @property filter What this ability applies to (typically AttachedCreature for auras)
 * @property exceptManaAbilities Whether the affected objects keep their mana abilities
 * @property affectedZone The zone the affected objects are in: the battlefield or graveyards
 */
@SerialName("LoseAllAbilities")
@Serializable
data class LoseAllAbilities(
    val filter: GroupFilter = GroupFilter.attachedCreature(),
    val exceptManaAbilities: Boolean = false,
    val affectedZone: Zone = Zone.BATTLEFIELD
) : StaticAbility {
    init {
        require(affectedZone == Zone.BATTLEFIELD || affectedZone == Zone.GRAVEYARD) {
            "LoseAllAbilities reaches the battlefield or graveyards, not $affectedZone"
        }
        require(affectedZone == Zone.BATTLEFIELD || (filter == CARDS_IN_GRAVEYARDS && !exceptManaAbilities)) {
            "LoseAllAbilities over graveyards reaches every card there: use LoseAllAbilities.cardsInGraveyards()"
        }
    }

    override val description: String = when {
        affectedZone == Zone.GRAVEYARD -> "Cards in graveyards lose all abilities"
        exceptManaAbilities -> "loses all abilities except mana abilities"
        else -> "loses all abilities"
    }

    companion object {
        private val CARDS_IN_GRAVEYARDS = GroupFilter(GameObjectFilter.Any)

        /** "Cards in graveyards lose all abilities." (Yixlid Jailer) */
        fun cardsInGraveyards(): LoseAllAbilities =
            LoseAllAbilities(filter = CARDS_IN_GRAVEYARDS, affectedZone = Zone.GRAVEYARD)
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * Sets the affected permanent's name to a fixed string, overriding its printed name.
 * Used for auras like Honest Work: "Enchanted creature ... named Humble Merchant."
 *
 * Setting a name is a text-changing effect (CR 612 / 613.1c), so this projects in Layer 3
 * (TEXT) via [com.wingedsheep.engine.mechanics.layers.Modification.SetName]. The override is
 * read through `ProjectedState.getName`. Pair with [TransformPermanent], [LoseAllAbilities],
 * [SetBasePowerToughnessStatic] and [GrantActivatedAbility] to model the full
 * "becomes a 1/1 X named Y with '...'" composite.
 *
 * @property name The fixed name to set (e.g., "Humble Merchant").
 * @property filter What this ability applies to (typically AttachedCreature for auras).
 */
@SerialName("SetName")
@Serializable
data class SetName(
    /** No fixed name means the last card name chosen for the source, unless names are only added. */
    val name: String? = null,
    val filter: GroupFilter = GroupFilter.attachedCreature(),
    /** Also has the names of all nonlegendary creature cards, retaining its previous names. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val addNonlegendaryCreatureNames: Boolean = false
) : StaticAbility {
    init {
        require(name == null || !addNonlegendaryCreatureNames) {
            "SetName either replaces the name or adds to it, not both"
        }
    }

    override val description: String = when {
        addNonlegendaryCreatureNames -> "has all names of nonlegendary creature cards in addition to its name"
        name == null -> "has the chosen name"
        else -> "is named $name"
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * The affected permanent can't be turned face up.
 * Used for Unable to Scream: "As long as enchanted creature is face down, it can't be turned
 * face up." Only meaningful while the affected permanent is face down (a face-up permanent
 * can't be "turned face up" anyway), so the static is applied unconditionally to the attached
 * creature — the turn-face-up special action reads the projected flag and is rejected.
 *
 * This is a Layer 6 (ABILITY) continuous effect.
 *
 * @property filter What this ability applies to (typically AttachedCreature for auras)
 */
@SerialName("CantBeTurnedFaceUp")
@Serializable
data class CantBeTurnedFaceUp(
    val filter: GroupFilter = GroupFilter.attachedCreature()
) : StaticAbility {
    override val description: String = "can't be turned face up"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * Enchanted land becomes a specific basic land type.
 * Used for auras like Sea's Claim / Spreading Seas: "Enchanted land is an Island."
 * This replaces all existing land subtypes with the specified type and strips the abilities the
 * land's rules text generates, keeping abilities other effects grant it (Rule 305.7).
 *
 * @property landType The basic land type to set (e.g., "Island", "Plains")
 */
@SerialName("SetEnchantedLandType")
@Serializable
data class SetEnchantedLandType(
    val landType: String
) : StaticAbility {
    override val description: String = "Enchanted land is ${
        if (landType.first().lowercaseChar() in "aeiou") "an" else "a"
    } $landType"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newLandType = replacer.replaceCreatureType(landType)
        return if (newLandType != landType) copy(landType = newLandType) else this
    }
}

/**
 * Enchanted land becomes the basic land type chosen as the source entered (resolved from the
 * source's `CastChoicesComponent`). Used for auras like Phantasmal Terrain:
 * "As this Aura enters, choose a basic land type. Enchanted land is the chosen type."
 * This replaces all existing land subtypes with the chosen type and strips the land's
 * rules-text abilities, keeping granted ones (Rule 305.7). The chosen-value counterpart to
 * [SetEnchantedLandType], mirroring [GrantChosenColor]'s relationship to [GrantColor]. If the source has no chosen land type, no change is applied.
 */
@SerialName("SetEnchantedLandTypeFromChosen")
@Serializable
data object SetEnchantedLandTypeFromChosen : StaticAbility {
    override val description: String = "Enchanted land is the chosen type"
}

/**
 * Adds card types and subtypes to a group of permanents, in addition to their existing types.
 * Used for Ygra: "Other creatures are Food artifacts in addition to their other types."
 *
 * This generates Layer 4 (TYPE) continuous effects:
 * - AddType for each card type (e.g., "ARTIFACT")
 * - AddSubtype for each subtype (e.g., "Food")
 *
 * @property filter Which permanents are affected (e.g., other creatures)
 * @property addCardTypes Card types to add (e.g., ["ARTIFACT"])
 * @property addSubtypes Subtypes to add (e.g., ["Food"]). Pass all of `Subtype.ALL_BASIC_LAND_TYPES` for "every basic
 *   land type" (Prismatic Omen): it prints none of the five, so a text change leaves them (CR 612.2).
 */
@SerialName("GrantAdditionalTypesToGroup")
@Serializable
data class GrantAdditionalTypesToGroup(
    val filter: GroupFilter,
    val addCardTypes: List<String> = emptyList(),
    val addSubtypes: List<String> = emptyList()
) : StaticAbility {
    override val description: String = buildString {
        append("${filter.description} are ")
        val parts = mutableListOf<String>()
        parts.addAll(addSubtypes)
        parts.addAll(addCardTypes.map { it.lowercase() + "s" })
        append(parts.joinToString(" "))
        append(" in addition to their other types")
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newAddSubtypes = addSubtypes.replaceTypeWords(replacer)
        return if (newFilter !== filter || newAddSubtypes != addSubtypes)
            copy(filter = newFilter, addSubtypes = newAddSubtypes) else this
    }
}

/**
 * Sets the basic land type(s) of a *group* of lands, replacing all of their existing land
 * subtypes and stripping the abilities those subtypes / their rules text granted (CR 305.7) —
 * not abilities other effects grant them.
 * The group counterpart of the single-target [SetEnchantedLandType], and the "set/replace"
 * counterpart of [GrantAdditionalTypesToGroup] (which *adds* types and keeps abilities).
 *
 * Used for Blood Moon / Magus of the Moon: "Nonbasic lands are Mountains. (They lose all other
 * land types and abilities and have '{T}: Add {R}.')". Gate behind a [ConditionalStaticAbility]
 * for conditional variants (e.g. Zhao, the Moon Slayer — active only while it has a conqueror
 * counter).
 *
 * This lowers to two continuous effects (see `StaticAbilityHandler.convertSetLandTypesForGroup`):
 * - Layer 4 (TYPE): [com.wingedsheep.engine.mechanics.layers.Modification.SetBasicLandTypes] —
 *   removes every old land type (CR 205.3i) and adds [landTypes] (CR 305.7).
 * - Layer 6 (ABILITY): [com.wingedsheep.engine.mechanics.layers.Modification.RemoveAllAbilities]
 *   with `rulesTextOnly` when [landTypes] is non-empty — removes the lands' printed abilities, not
 *   granted ones (an empty [landTypes] is a full, timestamped removal; see below). The new basic land type's intrinsic mana ability
 *   (e.g. "{T}: Add {R}" for Mountain) is *not* removed: it is derived from the projected
 *   subtypes by `IntrinsicManaAbilities`, which takes priority over ability suppression.
 *
 * @property filter Which lands are affected (e.g. all nonbasic lands — [GroupFilter] over
 *   `GameObjectFilter.NonbasicLand`, both players' lands).
 * An empty [landTypes] is "loses all land types and abilities" — every land type is removed and
 * none is added (Lithoform Blight, with an `AttachedTo`-scoped land filter for the
 * enchanted land). Non-land subtypes and all card types / supertypes are kept.
 *
 * @property landTypes The basic land type(s) to set (e.g. {"Mountain"}), replacing every land type
 *   the lands had (basic or not, CR 205.3i); empty to remove them all.
 * @property fixedWord The text prints no word for [landTypes], as "the second chosen type" asked about type by
 *   type (Illusionary Terrain), so a text change leaves them (CR 612.2).
 */
@SerialName("SetLandTypesForGroup")
@Serializable
data class SetLandTypesForGroup(
    val filter: GroupFilter,
    val landTypes: Set<String>,
    val fixedWord: Boolean = false
) : StaticAbility {
    override val description: String = buildString {
        append(filter.description)
        if (landTypes.isEmpty()) {
            append(" lose all land types and abilities")
        } else {
            append(" are ")
            append(landTypes.joinToString(" "))
            append(" (they lose all other land types and abilities)")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newLandTypes = if (fixedWord) landTypes else landTypes.replaceTypeWords(replacer)
        return if (newFilter !== filter || newLandTypes != landTypes)
            copy(filter = newFilter, landTypes = newLandTypes) else this
    }
}

/**
 * Animates a group of lands into creatures while keeping them as lands.
 * Used for Ambush Commander: "Forests you control are 1/1 green Elf creatures that are still lands."
 *
 * This generates multiple continuous effects across different layers:
 * - Layer 4 (TYPE): AddType("CREATURE") + AddSubtype for each creature subtype
 * - Layer 5 (COLOR): ChangeColor to the specified colors
 * - Layer 7b (POWER_TOUGHNESS, SET_VALUES): SetPowerToughness
 *
 * @property filter Which lands to animate (e.g., Forests you control)
 * @property power Base power to set
 * @property toughness Base toughness to set
 * @property creatureSubtypes Creature subtypes to add (e.g., ["Elf"])
 * @property colors The animated lands' colors, replacing any they had (CR 105.3); empty leaves them alone
 */
@SerialName("AnimateLandGroup")
@Serializable
data class AnimateLandGroup(
    val filter: GroupFilter,
    val power: Int,
    val toughness: Int,
    val creatureSubtypes: List<String> = emptyList(),
    val colors: Set<Color> = emptySet()
) : StaticAbility {
    override val description: String = buildString {
        append("Lands matching filter are $power/$toughness")
        if (colors.isNotEmpty()) append(" ${colors.joinToString("/") { it.name.lowercase() }}")
        if (creatureSubtypes.isNotEmpty()) append(" ${creatureSubtypes.joinToString(" ")}")
        append(" creatures that are still lands")
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newSubtypes = creatureSubtypes.map { replacer.replaceCreatureType(it) }
        val newColors = colors.replaceColorWords(replacer)
        return if (newFilter !== filter || newSubtypes != creatureSubtypes || newColors != colors)
            copy(filter = newFilter, creatureSubtypes = newSubtypes, colors = newColors) else this
    }
}

/**
 * Transforms the enchanted permanent into a completely different card type identity.
 * Used for Sugar Coat: "Enchanted permanent is a colorless Food artifact..."
 * Used for Imprisoned in the Moon, Darksteel Mutation, Song of the Dryads, etc.
 * Used for Witness Protection: "...is a green and white Citizen creature with base power
 * and toughness 1/1 named Legitimate Businessperson."
 *
 * This generates multiple continuous effects across layers:
 * - Layer 3 (TEXT): SetName to overwrite the object's name (CR 612.8)
 * - Layer 4 (TYPE): SetCardTypes to replace all card types, SetAllSubtypes to replace all subtypes
 * - Layer 5 (COLOR): ChangeColor to set color identity (empty set = colorless)
 *
 * Note: Combine with LoseAllAbilities and GrantActivatedAbility
 * separately for ability removal/granting.
 *
 * @property setCardTypes Card types to set (replaces ALL existing card types). The subtypes of every
 *   card type the object loses go with it unless a remaining type shares them (CR 205.1a) — the engine
 *   prunes them, so "loses all other card types" needs no [setSubtypes].
 * @property setSubtypes Subtypes to set (replaces ALL existing subtypes). A non-empty set
 *   replaces all subtypes; an empty set leaves subtypes unchanged unless [clearSubtypes] is set.
 * @property setColors Colors to set (null = don't change, empty = colorless)
 * @property setName Name to set (null = don't change). Per CR 612.8 the object "loses any
 *   names it had and has only the specified name" — applied at Layer 3 (TEXT), before the
 *   type/color layers. Used by Witness Protection ("named Legitimate Businessperson").
 * @property setCreatureSubtypes Creature types to set, replacing only the existing **creature** types
 *   and leaving every card type, supertype and non-creature subtype in place (CR 205.1a). This is the
 *   "is a [creature type]" wording with no card type named — Ichthyomorphosis's "is a blue Fish",
 *   Lignify's "is a Treefolk": an enchanted artifact creature stays an artifact, an Equipment keeps
 *   its Equipment subtype. Use it *instead of* `setCardTypes = {"CREATURE"}` + [setSubtypes], which
 *   is the "is a [type] creature" wording that loses all other card types (Eaten by Piranhas).
 *   Empty = don't change creature types.
 * @property clearSubtypes When true, removes all subtypes (used with `setSubtypes = emptySet()`
 *   to express "has no subtypes" — e.g. the Enduring cycle's enchantment-only return, which
 *   strips Sheep/Glimmer). Distinguishes "clear subtypes" from "don't change subtypes".
 * @property filter What this ability applies to
 */
@SerialName("TransformPermanent")
@Serializable
data class TransformPermanent(
    val setCardTypes: Set<String> = emptySet(),
    val setSubtypes: Set<String> = emptySet(),
    val setColors: Set<Color>? = null,
    val setName: String? = null,
    val clearSubtypes: Boolean = false,
    val filter: GroupFilter = GroupFilter.attachedCreature(),
    val setCreatureSubtypes: Set<String> = emptySet(),
    /** Removes only creature subtypes, preserving artifact, enchantment and land subtypes. */
    val clearCreatureSubtypes: Boolean = false
) : StaticAbility {
    override val description: String = buildString {
        if (clearCreatureSubtypes && setCreatureSubtypes.isEmpty()) append("loses all creature types")
        else append("is ")
        if (setColors?.isEmpty() == true) append("a colorless ")
        else if (setColors != null) append("a ${setColors.joinToString("/") { it.name.lowercase() }} ")
        if (setSubtypes.isNotEmpty()) append(setSubtypes.joinToString(" "))
        if (setCreatureSubtypes.isNotEmpty()) append(setCreatureSubtypes.joinToString(" "))
        if (setCardTypes.isNotEmpty()) {
            if (setSubtypes.isNotEmpty() || setCreatureSubtypes.isNotEmpty()) append(" ")
            append(setCardTypes.joinToString(" ") { it.lowercase() })
        }
        if (setName != null) append(" named $setName")
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newCreatureSubtypes = setCreatureSubtypes.map { replacer.replaceCreatureType(it) }.toSet()
        val newSetSubtypes = setSubtypes.mapTo(linkedSetOf(), replacer::replaceCreatureType)
        val newSetColors = setColors?.replaceColorWords(replacer)
        return if (newFilter !== filter || newCreatureSubtypes != setCreatureSubtypes ||
            newSetSubtypes != setSubtypes || newSetColors != setColors)
            copy(filter = newFilter, setCreatureSubtypes = newCreatureSubtypes, setSubtypes = newSetSubtypes,
                setColors = newSetColors) else this
    }
}

/**
 * A matching source deals damage as though it were colorless (Ghostly Flame). This is a rule
 * about damage, not a layer-5 change to the source's characteristics.
 */
@SerialName("ColorlessDamageSources")
@Serializable
data class ColorlessDamageSources(val colors: Set<Color>) : StaticAbility {
    override val description: String =
        "${colors.joinToString(" and/or ") { it.name.lowercase() }} permanents and spells are colorless sources of damage"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val changed = colors.mapTo(linkedSetOf()) { replacer.replaceColor(it) }
        return if (changed == colors) this else copy(colors = changed)
    }
}
