package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.core.Zone

/**
 * Facade object providing convenient access to filter types.
 *
 * Used for:
 * - Card filters in search effects
 * - Creature filters in static abilities
 * - Permanent filters for targeting
 *
 * Usage:
 * ```kotlin
 * Filters.Creature
 * Filters.BasicLand
 * Filters.Group.creaturesYouControl
 * ```
 */
object Filters {

    // =========================================================================
    // Card Filters (for search/library effects)
    // =========================================================================

    /**
     * Any card.
     */
    val AnyCard: GameObjectFilter = GameObjectFilter.Any

    /**
     * Creature card.
     */
    val Creature: GameObjectFilter = GameObjectFilter.Creature

    /** Creature (card) with no abilities — see [CardPredicate.HasNoAbilities]. */
    val CreatureWithNoAbilities: GameObjectFilter =
        GameObjectFilter.Creature.withCardPredicate(CardPredicate.HasNoAbilities)

    /**
     * Land card.
     */
    val Land: GameObjectFilter = GameObjectFilter.Land

    /**
     * Basic land card.
     */
    val BasicLand: GameObjectFilter = GameObjectFilter.BasicLand

    /**
     * Plains card (for Gift of Estates, etc.).
     */
    val PlainsCard: GameObjectFilter = GameObjectFilter.Land.withSubtype("Plains")

    /**
     * Island card.
     */
    val IslandCard: GameObjectFilter = GameObjectFilter.Land.withSubtype("Island")

    /**
     * Swamp card.
     */
    val SwampCard: GameObjectFilter = GameObjectFilter.Land.withSubtype("Swamp")

    /**
     * Mountain card.
     */
    val MountainCard: GameObjectFilter = GameObjectFilter.Land.withSubtype("Mountain")

    /**
     * Forest card.
     */
    val ForestCard: GameObjectFilter = GameObjectFilter.Land.withSubtype("Forest")

    /**
     * Instant card.
     */
    val Instant: GameObjectFilter = GameObjectFilter.Instant

    /**
     * Sorcery card.
     */
    val Sorcery: GameObjectFilter = GameObjectFilter.Sorcery

    /**
     * Kindred card (CR 308) — a card type a non-creature card carries alongside its other type.
     */
    val Kindred: GameObjectFilter = GameObjectFilter.Kindred

    /**
     * Card that has an Adventure (adventurer card), regardless of which face it shows.
     */
    val HasAdventure: GameObjectFilter = GameObjectFilter.Any.withCardPredicate(CardPredicate.HasAdventure)

    /**
     * Double-faced card (CR 712.1) — a card with a face on each side, whether nonmodal
     * ("transforming") or modal. A whole-card characteristic, so it reads the same in every zone and
     * after a transform. "If it's a double-faced card, you may transform it."
     */
    val DoubleFaced: GameObjectFilter = GameObjectFilter.Any.withCardPredicate(CardPredicate.IsDoubleFaced)

    /**
     * Instant card, sorcery card, or a card that has an Adventure — Frantic Firebolt's graveyard tally.
     */
    val InstantSorceryOrAdventure: GameObjectFilter = GameObjectFilter.InstantSorceryOrAdventure

    /**
     * Permanent card.
     */
    val Permanent: GameObjectFilter = GameObjectFilter.Permanent

    /**
     * Nonland permanent card.
     */
    val NonlandPermanent: GameObjectFilter = GameObjectFilter.NonlandPermanent

    /**
     * One category for each basic land type, including lands without the basic supertype.
     * These are the expansion of "each basic land type", so changing a printed type word
     * must not replace one of the categories (as it would for an explicit "Island").
     */
    val BasicLandTypes: List<GameObjectFilter> = GameObjectFilter.BasicLandTypeCategories

    /**
     * One filter per **permanent type** (CR 110.4), in the order the rules list them — the
     * canonical expansion of "of each permanent type" (Liliana, Dreadhorde General's −9).
     *
     * A permanent with several types satisfies each of them, and one that has lost all its
     * permanent types (CR 110.4c) satisfies none — both fall out of matching each filter
     * independently.
     */
    val PermanentTypes: List<GameObjectFilter> = GameObjectFilter.PermanentTypeCategories

    /**
     * Card with a specific subtype.
     */
    fun WithSubtype(subtype: String): GameObjectFilter = GameObjectFilter.Any.withSubtype(subtype)

    /**
     * Card with a specific color.
     */
    fun WithColor(color: Color): GameObjectFilter = GameObjectFilter.Any.withColor(color)

    /**
     * Green creature card (for Natural Order).
     */
    val GreenCreature: GameObjectFilter = GameObjectFilter.Creature.withColor(Color.GREEN)

    /**
     * Outlaw creature — Assassin, Mercenary, Pirate, Rogue, or Warlock.
     * See [Subtype.Companion.OUTLAW_TYPES] for the canonical list.
     */
    val OutlawCreature: GameObjectFilter = GameObjectFilter.Creature.withAnyOfSubtypes(Subtype.OUTLAW_TYPES)

    /**
     * Non-outlaw creature — has none of Assassin, Mercenary, Pirate, Rogue, Warlock.
     */
    val NonOutlawCreature: GameObjectFilter = GameObjectFilter.Creature.notAnyOfSubtypes(Subtype.OUTLAW_TYPES)

    /**
     * Card with mana value at most N.
     */
    fun ManaValueAtMost(max: Int): GameObjectFilter = GameObjectFilter.Any.manaValueAtMost(max)


    // =========================================================================
    // Static-ability filter aliases (for equipment/auras and self-grants)
    // =========================================================================

    /** The creature this equipment/aura is attached to. */
    val AttachedCreature: GroupFilter = GroupFilter.attachedCreature()

    /** The creature this equipment is equipped to. */
    val EquippedCreature: GroupFilter = GroupFilter.attachedCreature()

    /** The creature this aura is enchanting. */
    val EnchantedCreature: GroupFilter = GroupFilter.attachedCreature()

    /** The source permanent itself. */
    val Self: GroupFilter = GroupFilter.source()

    /** All creatures the controller controls. */
    val AllControlledCreatures: GroupFilter = GroupFilter.AllCreaturesYouControl

    // =========================================================================
    // Unified Filters (NEW - composable predicate-based filtering)
    // =========================================================================

    /**
     * Unified filter namespace providing composable, predicate-based filters.
     *
     * Usage:
     * ```kotlin
     * // Simple type filter
     * Filters.Unified.creature
     *
     * // Creature with specific properties
     * Filters.Unified.creature.withColor(Color.BLACK).tapped()
     *
     * // Complex filter
     * Filters.Unified.creature.powerAtMost(2).opponentControls()
     * ```
     */
    object Unified {
        // Type filters
        val any: GameObjectFilter = GameObjectFilter.Any
        val creature: GameObjectFilter = GameObjectFilter.Creature
        val land: GameObjectFilter = GameObjectFilter.Land
        val basicLand: GameObjectFilter = GameObjectFilter.BasicLand
        val artifact: GameObjectFilter = GameObjectFilter.Artifact
        val enchantment: GameObjectFilter = GameObjectFilter.Enchantment
        val planeswalker: GameObjectFilter = GameObjectFilter.Planeswalker
        val battle: GameObjectFilter = GameObjectFilter.Battle
        val instant: GameObjectFilter = GameObjectFilter.Instant
        val sorcery: GameObjectFilter = GameObjectFilter.Sorcery
        val permanent: GameObjectFilter = GameObjectFilter.Permanent
        val nonlandPermanent: GameObjectFilter = GameObjectFilter.NonlandPermanent
        val instantOrSorcery: GameObjectFilter = GameObjectFilter.InstantOrSorcery

        // Builder functions
        fun withColor(color: Color): GameObjectFilter = GameObjectFilter.Any.withColor(color)
        fun withSubtype(subtype: String): GameObjectFilter = GameObjectFilter.Any.withSubtype(subtype)
        fun withSubtype(subtype: Subtype): GameObjectFilter = GameObjectFilter.Any.withSubtype(subtype)
        fun withKeyword(keyword: Keyword): GameObjectFilter = GameObjectFilter.Any.withKeyword(keyword)
        fun manaValueAtMost(max: Int): GameObjectFilter = GameObjectFilter.Any.manaValueAtMost(max)
        fun manaValueAtLeast(min: Int): GameObjectFilter = GameObjectFilter.Any.manaValueAtLeast(min)
    }

    /**
     * Group filter namespace for mass effects (damage to all creatures, etc.).
     *
     * Usage:
     * ```kotlin
     * // All creatures
     * Filters.Group.allCreatures
     *
     * // Creatures you control
     * Filters.Group.creaturesYouControl
     *
     * // Other creatures with flying
     * Filters.Group.allCreatures.withKeyword(Keyword.FLYING).other()
     * ```
     */
    object Group {
        val allCreatures: GroupFilter = GroupFilter.AllCreatures
        val creaturesYouControl: GroupFilter = GroupFilter.AllCreaturesYouControl
        val creaturesOpponentsControl: GroupFilter = GroupFilter.AllCreaturesOpponentsControl
        val otherCreatures: GroupFilter = GroupFilter.AllOtherCreatures
        val otherCreaturesYouControl: GroupFilter = GroupFilter.OtherCreaturesYouControl
        val attackingCreatures: GroupFilter = GroupFilter.AttackingCreatures
        val blockingCreatures: GroupFilter = GroupFilter.BlockingCreatures
        val tappedCreatures: GroupFilter = GroupFilter.TappedCreatures
        val untappedCreatures: GroupFilter = GroupFilter.UntappedCreatures
        val allPermanents: GroupFilter = GroupFilter.AllPermanents
        val permanentsYouControl: GroupFilter = GroupFilter.AllPermanentsYouControl
        val allArtifacts: GroupFilter = GroupFilter.AllArtifacts
        val allEnchantments: GroupFilter = GroupFilter.AllEnchantments
        val allLands: GroupFilter = GroupFilter.AllLands

        // Builder for custom group filters
        fun creatures(builder: GameObjectFilter.() -> GameObjectFilter = { this }): GroupFilter =
            GroupFilter(GameObjectFilter.Creature.builder())

        fun permanents(builder: GameObjectFilter.() -> GameObjectFilter = { this }): GroupFilter =
            GroupFilter(GameObjectFilter.Permanent.builder())
    }

    /**
     * Target filter namespace for targeting effects.
     *
     * Usage:
     * ```kotlin
     * // Target creature
     * Filters.Target.creature
     *
     * // Target tapped creature
     * Filters.Target.tappedCreature
     *
     * // Target creature in graveyard
     * Filters.Target.creatureInGraveyard
     * ```
     */
    object Target {
        // Battlefield targets
        val creature: TargetFilter = TargetFilter.Creature
        val creatureYouControl: TargetFilter = TargetFilter.CreatureYouControl
        val creatureOpponentControls: TargetFilter = TargetFilter.CreatureOpponentControls
        val otherCreature: TargetFilter = TargetFilter.OtherCreature
        val tappedCreature: TargetFilter = TargetFilter.TappedCreature
        val untappedCreature: TargetFilter = TargetFilter.UntappedCreature
        val attackingCreature: TargetFilter = TargetFilter.AttackingCreature
        val blockingCreature: TargetFilter = TargetFilter.BlockingCreature
        val permanent: TargetFilter = TargetFilter.Permanent
        val nonlandPermanent: TargetFilter = TargetFilter.NonlandPermanent
        val artifact: TargetFilter = TargetFilter.Artifact
        val enchantment: TargetFilter = TargetFilter.Enchantment
        val land: TargetFilter = TargetFilter.Land
        val planeswalker: TargetFilter = TargetFilter.Planeswalker
        val battle: TargetFilter = TargetFilter.Battle

        // Graveyard targets
        val cardInGraveyard: TargetFilter = TargetFilter.CardInGraveyard
        val creatureInGraveyard: TargetFilter = TargetFilter.CreatureInGraveyard
        val instantOrSorceryInGraveyard: TargetFilter = TargetFilter.InstantOrSorceryInGraveyard

        // Stack targets
        val spellOnStack: TargetFilter = TargetFilter.SpellOnStack
        val creatureSpellOnStack: TargetFilter = TargetFilter.CreatureSpellOnStack
        val noncreatureSpellOnStack: TargetFilter = TargetFilter.NoncreatureSpellOnStack

        // Builder for custom target filters
        fun creature(builder: GameObjectFilter.() -> GameObjectFilter): TargetFilter =
            TargetFilter(GameObjectFilter.Creature.builder())

        fun permanent(builder: GameObjectFilter.() -> GameObjectFilter): TargetFilter =
            TargetFilter(GameObjectFilter.Permanent.builder())

        fun inZone(zone: Zone, builder: GameObjectFilter.() -> GameObjectFilter = { this }): TargetFilter =
            TargetFilter(GameObjectFilter.Any.builder(), zone = zone)
    }
}
