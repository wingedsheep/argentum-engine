package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.effects.ManaSpentAsAnyColor
import com.wingedsheep.engine.state.components.player.RestrictedManaEntry
import com.wingedsheep.engine.mechanics.mana.consume
import kotlinx.serialization.Serializable

/**
 * Represents a player's mana pool.
 * Tracks available mana that can be spent on costs.
 */
/**
 * Context about the spell being cast or the ability being activated, used to evaluate
 * mana spending restrictions.
 *
 * Spell-cast fields (isInstantOrSorcery, isKicked, isCreature, manaValue, hasXInCost,
 * subtypes, isFromExile, [cardTypes]) describe a spell being cast. When [isAbilityActivation]
 * is true, the context instead describes an activated ability being paid for, and
 * [abilitySourceCardTypes] (plus [subtypes] of the source) carry the source's type
 * information for restrictions that check it.
 */
@Serializable
data class SpellPaymentContext(
    val isInstantOrSorcery: Boolean = false,
    val isKicked: Boolean = false,
    val isCreature: Boolean = false,
    val manaValue: Int = 0,
    /**
     * True when the cost being paid contains the {X} mana symbol: the spell's mana cost for a
     * cast, the ability's mana cost for an activation (set by [buildAbilityPaymentContext]).
     * Restrictions that are spell-only ([ManaRestriction.SpellsWithManaValueAtLeast]) also require
     * `!isAbilityActivation`; [ManaRestriction.CostsContainingSymbolOnly] reads [costSymbols].
     */
    val hasXInCost: Boolean = false,
    /**
     * The mana symbols of the cost being paid — the spell's mana cost for a cast, the ability's mana
     * cost for an activation, the effect's cost for a payment asked for at resolution
     * ([forResolutionCost]). Read by [ManaRestriction.CostsContainingSymbolOnly] ("costs that contain
     * {X}" / "{C}"). Empty by default, so a path that doesn't know its cost refuses that mana.
     */
    val costSymbols: Set<ManaSymbol> = emptySet(),
    /**
     * True when the spell being cast is colorless (CR 105.2c). Defaults to false so a cast path
     * that forgets to set it refuses [ManaRestriction.ColorlessSpellsOrAbilitiesOnly] mana rather than
     * letting it pay for a colored spell.
     */
    val isColorless: Boolean = false,
    /**
     * How many colors the spell being cast has (CR 105.2), or `null` when the context doesn't
     * describe a spell's characteristics — which refuses
     * [ManaRestriction.SpellsWithExactColorCount] mana, the same fail-closed default as
     * [isColorless].
     */
    val colorCount: Int? = null,
    /**
     * The colors of the spell being cast (CR 105.2) — the set [colorCount] counts. Read by
     * [ManaRestriction.SpellsWithExactColorCount]'s `includingColor`. Empty by default, so a cast
     * path that forgets to set it refuses color-bound mana rather than letting it pay for a spell
     * of another color.
     */
    val colors: Set<Color> = emptySet(),
    val subtypes: Set<String> = emptySet(),
    val isFromExile: Boolean = false,
    val spellCard: com.wingedsheep.engine.state.ObjectRef? = null,
    val isOwnCommander: Boolean = false,
    /** True when the spell being cast is legendary (has the Legendary supertype). */
    val isLegendary: Boolean = false,
    /** Card types of the spell being cast (empty for non-spell contexts). */
    val cardTypes: Set<com.wingedsheep.sdk.core.CardType> = emptySet(),
    val isAbilityActivation: Boolean = false,
    /** Card types of the source whose ability is being activated (empty for spell-cast contexts). */
    val abilitySourceCardTypes: Set<com.wingedsheep.sdk.core.CardType> = emptySet(),
    /** True when the source whose ability is being activated is a permanent on the battlefield. */
    val isAbilitySourceOnBattlefield: Boolean = false,
    /** The payer controls the source, and someone else owns it. */
    val controlsUnownedSource: Boolean = false,
    /**
     * True when the source whose ability is being activated is colorless (CR 105.2c), read off its
     * projected colors. Defaults to false, so a path that doesn't set it refuses the abilities half
     * of [ManaRestriction.ColorlessSpellsOrAbilitiesOnly].
     */
    val isAbilitySourceColorless: Boolean = false,
    /**
     * True when the spell is being cast from the caster's hand. Defaults to `true` because most
     * spell casts originate from hand and the standard [CastSpellEnumerator] path is hand-only;
     * cast-from-non-hand paths (top of library, exile, graveyard, command zone) must set this to
     * `false` so restrictions like [ManaRestriction.CastFromNonHandOnly] recognize the cast.
     *
     * The field is irrelevant for ability activations because every restriction that reads it
     * also requires `!isAbilityActivation`.
     */
    val isFromHand: Boolean = true,
    /**
     * True when the spell is being cast from the caster's **own** graveyard (flashback, disturb,
     * harmonize, a graveyard-cast permission, …). A card cast out of an opponent's graveyard
     * leaves it false. Read by [ManaRestriction.CastFromGraveyardOnly].
     */
    val isFromGraveyard: Boolean = false,
    /**
     * True when the spell is being cast from **any** player's graveyard — the caster's own or an
     * opponent's. Read by [ManaRestriction.CastFromGraveyardOnly] with `anyGraveyard` ("from a
     * graveyard"), which also accepts [isFromGraveyard] alone: the own-graveyard cast paths
     * (flashback, disturb, harmonize) set only that flag. Independent of it rather than defaulted
     * from it, because `copy(isFromGraveyard = …)` would not carry a derived default along.
     */
    val isFromAnyGraveyard: Boolean = false,
    /** Whether the spell card is owned by someone other than the caster. */
    val notOwnedByCaster: Boolean = false,
    /**
     * True when the spell is being cast for its disturb alternative cost (CR 702.146a). Read by
     * [ManaRestriction.DisturbCostOnly].
     */
    val isDisturbCast: Boolean = false,
    /**
     * True when the payment is for the turn-face-up special action (CR 707.9 / disguise's
     * turn-up). Lets restrictions like [ManaRestriction.TurnPermanentsFaceUpOnly] recognize
     * "spend this mana only to turn permanents face up" (Overgrown Zealot, Creeping Peeper).
     */
    val isTurnFaceUpAction: Boolean = false,
    /**
     * For a turn-face-up payment, the mechanic whose turn-up procedure is being paid for
     * ([com.wingedsheep.engine.state.components.identity.TurnUpProcedure.mechanic]) — `MORPH` is
     * "pay a morph cost". Read by [ManaRestriction.TurnPermanentsFaceUpOnly.procedures]; `null`
     * outside a turn-up, so a narrowed restriction refuses any other payment.
     */
    val turnFaceUpProcedure: com.wingedsheep.sdk.scripting.effects.FaceDownMode? = null,
    /**
     * True when the payment is for the unlock-a-door special action (CR 709.5e). Lets
     * [ManaRestriction.UnlockDoorOnly] recognize "spend this mana only to ... unlock a door"
     * (Creeping Peeper).
     */
    val isUnlockDoorAction: Boolean = false,
    /**
     * True when the payment is for the foretell special action's {2} (CR 702.143a). Lets
     * [ManaRestriction.ForetellOnly] recognize "spend this mana only to foretell a card from your
     * hand" (Karfell Harbinger, Niko Defies Destiny).
     */
    val isForetellAction: Boolean = false,
    /**
     * Keywords of the card being cast (its definition's keywords, including those derived from
     * parameterized keyword abilities such as foretell). Empty for non-spell contexts and for a
     * face-down cast (CR 708.2). Read by [ManaRestriction.SpellsWithKeywordOnly].
     */
    val keywords: Set<com.wingedsheep.sdk.core.Keyword> = emptySet(),
    /**
     * True when the spell being cast is being cast **face down** for its morph (CR 702.37a) or
     * disguise (CR 702.168a) cost. Lets [ManaRestriction.FaceDownSpellsOnly] recognize "spend
     * this mana only to cast face-down spells" (Tin Street Gossip).
     *
     * A face-down spell has no name and no characteristics other than "2/2 creature" (CR 708.2),
     * so [faceDownCast] is the whole context for such a cast — see its factory below.
     */
    val isFaceDownCast: Boolean = false,
    val hasNoAbilities: Boolean = false,
    /**
     * True when the payment is for an **equip** ability (CR 702.6) — the activation whose
     * `ActivatedAbility.isEquipAbility` flag is set. Always implies [isAbilityActivation]; it is a
     * strictly narrower fact about the same activation, which is why
     * [ManaRestriction.EquipAbilityActivationOnly] can't be expressed by the source's card type
     * (an Equipment's equip ability and its other activated abilities share one card type).
     *
     * Built only by [buildAbilityPaymentContext], which every ability-activation path funnels
     * through, so a new activation site can't forget it.
     */
    val isEquipAbilityActivation: Boolean = false,
    /** True when the payment is for a power-up ability (CR 702.193); read by [ManaRestriction.PowerUpOnly]. */
    val isPowerUpActivation: Boolean = false,
    /**
     * True when the payment is for a Class's **level-up** ability (CR 716.2c) — the activation
     * whose effect is a `LevelUpClassEffect`. Like [isEquipAbilityActivation], a strictly narrower
     * fact about an ability activation that [ManaRestriction.ClassLevelUpOnly] reads, set only by
     * [buildAbilityPaymentContext].
     */
    val isClassLevelUpActivation: Boolean = false,
    /**
     * Which mana may be spent **as though it were mana of any color** on this payment
     * (CR 609.4b) — a per-spell permission carried by the cast grant that authorised it:
     * colorless mana ("you may spend colorless mana as though it were mana of any color to cast
     * that spell", Abstruse Appropriation) or mana from snow sources (Draugr Necromancer). Every
     * colored requirement (colored, hybrid, Phyrexian, monocolored-hybrid pips) additionally
     * accepts that mana; `{C}`, `{S}` and generic are untouched. Unlike "mana of any type" this
     * does not rewrite the cost — it widens which mana may pay it — so it is applied in the pool's
     * pip matching and the auto-tap solver rather than to the [com.wingedsheep.sdk.core.ManaCost].
     * Snow substitution needs to know which floating units are snow, so with floating snow mana
     * it takes the unit-exact [allocateFloating] path — for a partial payment too, through
     * [ManaPool.payPartialExactly].
     */
    val spendAsAnyColor: ManaSpentAsAnyColor? = null,
    /** A resolving cumulative upkeep payment, independently of the source’s printed keywords. */
    val isCumulativeUpkeep: Boolean = false,
    /** Only for this payment, mana of this color can stand in for any colored requirement. */
    val substituteColor: Color? = null,
) {
    init {
        require(!isEquipAbilityActivation || isAbilityActivation) {
            "isEquipAbilityActivation implies isAbilityActivation"
        }
        require(!isPowerUpActivation || isAbilityActivation)
        require(!isClassLevelUpActivation || isAbilityActivation) {
            "isClassLevelUpActivation implies isAbilityActivation"
        }
    }

    companion object {
        /**
         * The payment context for the turn-face-up special action (CR 116.2b), carrying which
         * [procedure] is being paid for so restrictions narrowed to "a morph cost" or "a mana cost
         * to turn a manifested creature face up" (Qarsi Deceiver) can tell the routes apart.
         */
        fun turnFaceUp(procedure: com.wingedsheep.sdk.scripting.effects.FaceDownMode): SpellPaymentContext =
            SpellPaymentContext(isTurnFaceUpAction = true, turnFaceUpProcedure = procedure)

        /**
         * The payment context for a face-down cast (morph / disguise). CR 708.2: the spell has no
         * name, no mana cost, no color, and no card types or subtypes other than creature, with
         * power and toughness 2/2. Building it from the *printed* card would let restricted mana
         * keyed to the hidden card's characteristics (Cavern of Souls' chosen type, "creature
         * spells with mana value 4 or greater") pay for a cast that, as far as the rules are
         * concerned, has none of them.
         */
        fun faceDownCast(isFromHand: Boolean = true): SpellPaymentContext = SpellPaymentContext(
            isCreature = true,
            hasNoAbilities = true,
            manaValue = 0,
            isColorless = true,
            colorCount = 0,
            colors = emptySet(),
            cardTypes = setOf(com.wingedsheep.sdk.core.CardType.CREATURE),
            isFromHand = isFromHand,
            isFaceDownCast = true,
        )

        /**
         * The payment context for a mana cost an effect asks for as it resolves ("you may pay
         * {1}{C}", "pay {X}"): neither a spell cast nor an ability activation, so only mana that
         * admits any payment (and negative restrictions, which only a cast can violate) passes —
         * plus [ManaRestriction.CostsContainingSymbolOnly] mana when [cost] carries its symbol,
         * which Cultivator Drone's ruling spells out for Bearer of Silence's cast trigger.
         */
        fun forResolutionCost(cost: ManaCost, cumulativeUpkeep: Boolean = false): SpellPaymentContext =
            SpellPaymentContext(costSymbols = cost.symbols.toSet(), isCumulativeUpkeep = cumulativeUpkeep)

        /**
         * [forResolutionCost] for "you may pay {X}[additionalManaCost]": the payment is generic
         * mana once X is chosen, but the cost being paid contains {X}.
         */
        fun forResolutionXCost(additionalManaCost: ManaCost): SpellPaymentContext =
            SpellPaymentContext(costSymbols = additionalManaCost.symbols.toSet() + ManaSymbol.X)
    }

    /**
     * True when this payment is for *casting a spell*, as opposed to activating an ability, a
     * special action, or any other cost a player is asked to pay. Every spell has at least one
     * card type, and [cardTypes] is documented as empty for non-spell contexts, so the two
     * together are the signal. Read by the negative restrictions, which must let every non-cast
     * spend through rather than falling back to "not the thing I allow, so no".
     */
    val isSpellCast: Boolean get() = !isAbilityActivation && cardTypes.isNotEmpty()
    internal val isUnownedPayment: Boolean get() = (isSpellCast && notOwnedByCaster) ||
        (isAbilityActivation && isAbilitySourceOnBattlefield && controlsUnownedSource)
}

/** Contextless costs may spend tagged unrestricted mana, without admitting spell-only mana. */
internal fun ManaRestriction.isEligibleForPayment(context: SpellPaymentContext?): Boolean =
    if (context == null) this == ManaRestriction.AnySpend || this == ManaRestriction.CannotPayGenericCosts
    else isSatisfiedBy(context)

/**
 * Whether mana under this restriction may pay a generic symbol — `{1}`, `{X}`, or the generic half
 * of a monocolored hybrid (CR 107.4b, 107.4e). False only for [ManaRestriction.CannotPayGenericCosts]
 * (Jegantha, the Wellspring), alone or inside a conjunction; every other restriction gates the
 * payment, not the symbol.
 */
val ManaRestriction.paysGeneric: Boolean
    get() = when (this) {
        is ManaRestriction.CannotPayGenericCosts -> false
        is ManaRestriction.AllOf -> restrictions.all { it.paysGeneric }
        // AnyOf(CannotPayGenericCosts, x) never narrows: either branch may pay generic.
        is ManaRestriction.AnyOf -> restrictions.any { it.paysGeneric }
        // Every other restriction gates the payment, not the symbol.
        else -> true
    }

/**
 * Check whether a mana restriction is satisfied by the spell being cast or ability being activated.
 */
fun ManaRestriction.isSatisfiedBy(context: SpellPaymentContext): Boolean = when (this) {
    is ManaRestriction.AnySpend -> true
    is ManaRestriction.InstantOrSorceryOnly -> !context.isAbilityActivation && context.isInstantOrSorcery
    is ManaRestriction.KickedSpellsOnly -> !context.isAbilityActivation && context.isKicked
    is ManaRestriction.SpellsWithManaValueAtLeast ->
        !context.isAbilityActivation &&
            (!creatureOnly || context.isCreature) &&
            (context.manaValue >= minManaValue || (orXInCost && context.hasXInCost))
    is ManaRestriction.NoncreatureSpellsOnly -> context.isSpellCast && !context.isCreature
    is ManaRestriction.CreatureSpellsOnly -> !context.isAbilityActivation && context.isCreature
    is ManaRestriction.SpellsWithoutAbilitiesOnly -> context.isSpellCast && context.hasNoAbilities
    ManaRestriction.CommanderSpellsOnly -> context.isSpellCast && context.isOwnCommander
    is ManaRestriction.LegendarySpellsOnly ->
        !context.isAbilityActivation && context.isLegendary && (!creatureOnly || context.isCreature)
    is ManaRestriction.ColorlessSpellsOrAbilitiesOnly ->
        if (context.isAbilityActivation) allowAbilities && context.isAbilitySourceColorless &&
            (!permanentSourcesOnly || context.isAbilitySourceOnBattlefield)
        else allowSpells && context.isSpellCast && context.isColorless
    is ManaRestriction.ColoredSpellsOnly ->
        context.isSpellCast && (context.colorCount ?: 0) >= 1 && !(withoutXInCost && context.hasXInCost)
    is ManaRestriction.SpellsWithExactColorCount ->
        context.isSpellCast && context.colorCount == count && (includingColor == null || includingColor in context.colors)
    is ManaRestriction.CostsContainingSymbolOnly -> symbol in context.costSymbols
    is ManaRestriction.SubtypeSpellsOrAbilitiesOnly ->
        (!creatureOnly || (!context.isAbilityActivation && context.isCreature)) &&
            context.subtypes.any { it.equals(subtype, ignoreCase = true) }
    // Bound to SubtypeSpellsOrAbilitiesOnly when the mana is made (ChosenTypeManaRestriction);
    // still unbound means the source never chose a type, so nothing can spend it.
    is ManaRestriction.OfChosenType -> false
    // Bound to SpellsWithExactColorCount when the mana is made, like OfChosenType above.
    is ManaRestriction.SpellsOfChosenColor -> false
    is ManaRestriction.SpecificCard -> context.isSpellCast && context.isFromExile && cardId != null &&
        context.spellCard?.entityId == cardId && context.spellCard?.generation == generation
    is ManaRestriction.CastFromExileOnly -> !context.isAbilityActivation && context.isFromExile
    is ManaRestriction.CastFromGraveyardOnly -> !context.isAbilityActivation &&
        (context.isFromGraveyard || (anyGraveyard && context.isFromAnyGraveyard))
    is ManaRestriction.DisturbCostOnly -> !context.isAbilityActivation && context.isDisturbCast
    is ManaRestriction.CastFromNonHandOnly -> !context.isAbilityActivation && !context.isFromHand
    is ManaRestriction.TurnPermanentsFaceUpOnly -> context.isTurnFaceUpAction &&
        procedures.let { it == null || context.turnFaceUpProcedure in it }
    is ManaRestriction.FaceDownSpellsOnly -> !context.isAbilityActivation && context.isFaceDownCast
    is ManaRestriction.UnlockDoorOnly -> context.isUnlockDoorAction
    is ManaRestriction.ForetellOnly -> context.isForetellAction
    is ManaRestriction.SpellsWithKeywordOnly -> context.isSpellCast && keyword in context.keywords
    is ManaRestriction.AbilityActivationOnly -> context.isAbilityActivation
    is ManaRestriction.CumulativeUpkeepOnly -> context.isCumulativeUpkeep
    is ManaRestriction.EquipAbilityActivationOnly -> context.isEquipAbilityActivation
    is ManaRestriction.PowerUpOnly -> context.isPowerUpActivation
    is ManaRestriction.ClassLevelUpOnly -> context.isClassLevelUpActivation
    is ManaRestriction.AnyOf -> restrictions.any { it.isSatisfiedBy(context) }
    is ManaRestriction.AllOf -> restrictions.all { it.isSatisfiedBy(context) }
    is ManaRestriction.SpellsOnly -> context.isSpellCast
    is ManaRestriction.SpellsNotOwnedByCaster -> context.isSpellCast && context.notOwnedByCaster
    is ManaRestriction.SubtypeSpellsOnly ->
        !context.isAbilityActivation &&
            subtypes.any { sub -> context.subtypes.any { it.equals(sub, ignoreCase = true) } }
    is ManaRestriction.CardTypeSpellsOrAbilitiesOnly ->
        if (context.isAbilityActivation) allowAbilities && (!permanentSourcesOnly || context.isAbilitySourceOnBattlefield) &&
            (cardType in context.abilitySourceCardTypes) != negated
        // Only a spell cast satisfies the spell side: a special action (foretell, turning a
        // permanent face up, unlocking a door) has no card types, which a negated type would
        // otherwise read as "not a creature spell".
        else allowSpells && context.isSpellCast && (cardType in context.cardTypes) != negated
    // Negative restriction: only a spell cast can ever violate it, so every other kind of
    // payment passes untouched.
    is ManaRestriction.CannotCastSpellsOtherThan ->
        !context.isSpellCast || cardTypes.any { it in context.cardTypes }
    // Negative restriction: only a spell cast from hand violates it.
    is ManaRestriction.CannotCastSpellsFromHand -> !context.isSpellCast || !context.isFromHand
    // A symbol-level restriction: every payment admits it, and the generic symbols it can't pay
    // are refused by the spenders through [paysGeneric].
    is ManaRestriction.CannotPayGenericCosts -> true
}

/**
 * The provenance of the mana actually consumed by a single payment: for each producing-source
 * subtype, how many mana units carrying that subtype were spent ([bySubtype]); and the set of
 * producing-source entity ids whose mana was spent ([sourceIds]).
 *
 * Generalizes the old boolean "paid with Treasure mana" tag: Treasure is just one entry
 * (`bySubtype[Subtype.TREASURE]`). Drives:
 *  - `DynamicAmount.ManaSpentFromSubtype` (Bat Colony: "a Bat for each mana from a Cave spent to
 *    cast it") via the per-subtype counts stamped onto the resolving spell/permanent,
 *  - `SpellCastPredicate.PaidWithManaFromSubtype` (Alchemist's Talent: "paid with Treasure mana"),
 *  - `SpellCastPredicate.PaidWithManaFromSource` (Tecutlan / Barracks / Myriad Pools: "cast … using
 *    mana produced by this land").
 *
 * Mana from a source with several subtypes contributes to each of them, so the per-subtype
 * counts need not sum to the total mana spent.
 */
@Serializable
data class SpentManaProvenance(
    val bySubtype: Map<com.wingedsheep.sdk.core.Subtype, Int> = emptyMap(),
    val sourceIds: Set<com.wingedsheep.sdk.model.EntityId> = emptySet(),
    /** Producing-source card type → mana units carrying it (Inga and Esika's "mana from creatures"). */
    val byCardType: Map<com.wingedsheep.sdk.core.CardType, Int> = emptyMap(),
    /** Units produced by a snow source — the "{S} spent" of CR 107.4h. Exact, not proportional. */
    val snow: Int = 0,
    /**
     * The colors of the snow units in [snow] (colorless snow mana adds none) — Boreal Outrider's
     * "{S} of any of that spell's colors was spent".
     */
    val snowColors: Set<Color> = emptySet()
) {
    val isEmpty: Boolean get() = bySubtype.isEmpty() && sourceIds.isEmpty() && byCardType.isEmpty() && snow == 0

    /**
     * The producing-source subtypes that had at least one mana unit spent. `bySubtype` only ever
     * holds positive counts (consumers add an entry only when they consume a unit), so this is just
     * its key set — named here so the cast/resolve paths don't each re-filter for `> 0`.
     */
    val spentSubtypes: Set<com.wingedsheep.sdk.core.Subtype> get() = bySubtype.keys

    /** Sum two snapshots (adding per-subtype and per-card-type counts, unioning source ids). */
    operator fun plus(other: SpentManaProvenance): SpentManaProvenance = when {
        isEmpty -> other
        other.isEmpty -> this
        else -> SpentManaProvenance(
            bySubtype = sumCounts(bySubtype, other.bySubtype),
            sourceIds = sourceIds + other.sourceIds,
            byCardType = sumCounts(byCardType, other.byCardType),
            snow = snow + other.snow,
            snowColors = snowColors + other.snowColors
        )
    }

    companion object {
        private fun <K> sumCounts(a: Map<K, Int>, b: Map<K, Int>): Map<K, Int> =
            if (b.isEmpty()) a else a.toMutableMap().apply { b.forEach { (k, n) -> merge(k, n, Int::plus) } }

        /** One unit's worth of provenance for each tag (a mana unit per tag). */
        fun ofUnits(tags: List<com.wingedsheep.engine.state.components.player.ManaSourceTag>): SpentManaProvenance {
            if (tags.isEmpty()) return SpentManaProvenance()
            val bySubtype = mutableMapOf<com.wingedsheep.sdk.core.Subtype, Int>()
            val byCardType = mutableMapOf<com.wingedsheep.sdk.core.CardType, Int>()
            for (tag in tags) {
                tag.subtypes.forEach { bySubtype.merge(it, 1, Int::plus) }
                tag.cardTypes.forEach { byCardType.merge(it, 1, Int::plus) }
            }
            return SpentManaProvenance(bySubtype, tags.mapTo(mutableSetOf()) { it.sourceId }, byCardType, tags.count { it.isSnow })
        }

        /**
         * Provenance of the restricted units a payment consumed: the multiset difference between
         * the pool's restricted entries [before] and [after] the payment, read off each consumed
         * entry's [RestrictedManaEntry.source].
         */
        fun ofConsumedRestricted(before: List<RestrictedManaEntry>, after: List<RestrictedManaEntry>): SpentManaProvenance {
            if (before.none { it.source != null }) return SpentManaProvenance()
            val remaining = after.toMutableList()
            val consumed = before.filter { entry ->
                val idx = remaining.indexOf(entry)
                if (idx >= 0) { remaining.removeAt(idx); false } else true
            }
            return ofUnits(consumed.mapNotNull { it.source })
                .copy(snowColors = consumed.mapNotNullTo(mutableSetOf()) { e -> e.color.takeIf { e.source?.isSnow == true } })
        }

        /**
         * The unrestricted snow mana a payment took from the floating pool: the drop in each
         * color's snow units between [beforeSnow] and [afterSnow], and the total drop
         * ([beforeTotal] - [afterTotal], colorless snow included).
         */
        fun ofFloatingSnow(beforeSnow: Map<Color, Int>, beforeTotal: Int, afterSnow: Map<Color, Int>, afterTotal: Int) =
            SpentManaProvenance(
                snow = beforeTotal - afterTotal,
                snowColors = beforeSnow.keys.filterTo(mutableSetOf()) { (beforeSnow[it] ?: 0) > (afterSnow[it] ?: 0) }
            )
    }
}

/** [amount] mana of [colors] a payment owes for its `{X}`. See [ManaPool.holdingForX]. */
@Serializable
data class HeldForX(val amount: Int, val colors: Set<Color>)

@Serializable
data class ManaPool(
    val white: Int = 0,
    val blue: Int = 0,
    val black: Int = 0,
    val red: Int = 0,
    val green: Int = 0,
    val colorless: Int = 0,
    val restrictedMana: List<RestrictedManaEntry> = emptyList(),
    /**
     * Provenance of the unrestricted mana currently floating in the pool. See
     * [com.wingedsheep.engine.state.components.player.ManaPoolComponent.manaBySubtype].
     */
    val manaBySubtype: Map<com.wingedsheep.sdk.core.Subtype, Int> = emptyMap(),
    val manaBySource: Map<com.wingedsheep.sdk.model.EntityId, Int> = emptyMap(),
    val manaByCardType: Map<com.wingedsheep.sdk.core.CardType, Int> = emptyMap(),
    /**
     * How many of the floating unrestricted units of each color came from a snow source — the
     * only mana that can pay a `{S}` pip (CR 107.4h). Unlike the proportional provenance counters
     * this is exact per color, because which unit pays `{S}` matters: invariant
     * `snowMana[c] <= get(c)` and [snowColorless] `<= colorless`. Spending a color for anything
     * but `{S}` spends its non-snow units first (see [spend]), so a snow unit survives as long as
     * any plain unit of its color could have been spent instead.
     */
    val snowMana: Map<Color, Int> = emptyMap(),
    /** Exact source snapshots, grouped with each unrestricted unit’s actual color. */
    val manaUnits: List<com.wingedsheep.engine.mechanics.mana.ManaUnit> = emptyList(),
    val snowColorless: Int = 0,
    /**
     * Ephemeral payment configuration, never stored in the player's mana component: required
     * color -> the actual mana that may pay it (`null` = colorless), from [ManaSpendingRules].
     */
    val spendingColors: Map<Color?, Set<Color?>> = emptyMap(),
    /** Payment-specific replacement for [spendingColors] when a scoped grant is active. */
    val unownedSpendingColors: Map<Color?, Set<Color?>>? = null,
    /** Payment-local selection memory, never stored in the player component. */
    val dischargedObligations: Set<String> = emptySet(),
    /** Payment-local: what generic costs must leave for a color-restricted X ([holdingForX]), never stored in the player component. */
    val heldForX: HeldForX? = null,
) {
    /**
     * Whether paying [cost] must go through the substitution-aware matcher: a player-wide
     * [spendingColors] permission, or a per-payment colorless-as-any-color
     * [SpellPaymentContext.spendAsAnyColor] with at least one colored requirement for colorless
     * mana to stand in for.
     */
    private fun substitutes(cost: ManaCost, context: SpellPaymentContext?): Boolean =
        colorsFor(context).isNotEmpty() ||
            ((context?.spendAsAnyColor == ManaSpentAsAnyColor.COLORLESS || context?.substituteColor != null) &&
                cost.symbols.any { it.isColoredRequirement() })

    /**
     * Whether paying [cost] must match exact floating units ([allocateFloating]): activation
     * obligations are outstanding, or snow mana may stand in for a color — only the unit view
     * knows which floating mana came from a snow source.
     */
    private fun allocatesExactly(cost: ManaCost, context: SpellPaymentContext?): Boolean =
        restrictedMana.any { it.obligationIds.isNotEmpty() } ||
            (context?.spendAsAnyColor == ManaSpentAsAnyColor.SNOW && cost.symbols.any { it.isColoredRequirement() } &&
                (snowMana.values.any { it > 0 } || snowColorless > 0 || restrictedMana.any { it.source?.isSnow == true }))

    private fun ManaSymbol.isColoredRequirement(): Boolean =
        this is ManaSymbol.Colored || this is ManaSymbol.Phyrexian || this is ManaSymbol.HybridPair ||
            this is ManaSymbol.MonocolorHybrid

    /**
     * Get amount of mana for a specific color.
     */
    fun get(color: Color): Int = when (color) {
        Color.WHITE -> white
        Color.BLUE -> blue
        Color.BLACK -> black
        Color.RED -> red
        Color.GREEN -> green
    }

    /**
     * Total mana in the pool.
     */
    /**
     * Total unrestricted mana in the pool (does not include restricted mana).
     */
    val total: Int get() = white + blue + black + red + green + colorless

    /**
     * Check if the pool is empty (including restricted mana).
     */
    fun isEmpty(): Boolean = total == 0 && restrictedMana.isEmpty()

    /**
     * Add mana of a specific color.
     */
    fun add(color: Color, amount: Int = 1): ManaPool = when (color) {
        Color.WHITE -> copy(white = white + amount)
        Color.BLUE -> copy(blue = blue + amount)
        Color.BLACK -> copy(black = black + amount)
        Color.RED -> copy(red = red + amount)
        Color.GREEN -> copy(green = green + amount)
    }

    /**
     * Add colorless mana.
     */
    fun addColorless(amount: Int = 1): ManaPool = copy(colorless = colorless + amount)

    /**
     * Add restricted mana to the pool.
     */
    fun addRestricted(
        color: Color?,
        amount: Int,
        restriction: ManaRestriction,
        riders: Set<ManaSpellRider> = emptySet()
    ): ManaPool {
        val entries = (1..amount).map { RestrictedManaEntry(color, restriction, riders) }
        return copy(restrictedMana = restrictedMana + entries)
    }

    /**
     * Spend one unit of restricted mana matching the given color and whose restriction is satisfied by the spell context.
     * Returns null if no matching restricted mana is available.
     */
    fun spendRestricted(color: Color?, context: SpellPaymentContext?, forGeneric: Boolean = false): ManaPool? {
        fun matches(entry: RestrictedManaEntry) = entry.color == color && entry.restriction.isEligibleForPayment(context)
        // A generic symbol takes only mana that may pay generic; any other symbol spends the mana
        // that can't (Jegantha's) first, keeping the flexible units for the generic part.
        val index = if (forGeneric) preferredRestrictedIndex { matches(it) && it.restriction.paysGeneric }
            else preferredRestrictedIndex { matches(it) && !it.restriction.paysGeneric }.takeIf { it >= 0 }
                ?: preferredRestrictedIndex(::matches)
        if (index < 0) return null
        return copy(
            restrictedMana = restrictedMana.toMutableList().apply { removeAt(index) },
            dischargedObligations = dischargedObligations + restrictedMana[index].obligationIds,
        )
    }

    /** Preserve ordinary entry order while preferring an activation not yet used by this payment. */
    private inline fun preferredRestrictedIndex(eligible: (RestrictedManaEntry) -> Boolean): Int {
        var first = -1
        for (index in restrictedMana.indices) {
            val entry = restrictedMana[index]
            if (!eligible(entry)) continue
            if (first < 0) first = index
            if (entry.obligationIds.any { it !in dischargedObligations }) return index
        }
        return first
    }

    /**
     * Count eligible restricted mana of a given color for a spell.
     */
    fun getEligibleRestrictedCount(color: Color?, context: SpellPaymentContext?): Int =
        restrictedMana.count { it.color == color && it.restriction.isEligibleForPayment(context) }

    /**
     * Count all eligible restricted mana (any color) for a spell; [forGeneric] counts only the
     * units that may pay a generic symbol.
     */
    fun getTotalEligibleRestricted(context: SpellPaymentContext?, forGeneric: Boolean = false): Int =
        restrictedMana.count { it.restriction.isEligibleForPayment(context) && (!forGeneric || it.restriction.paysGeneric) }

    /**
     * Remove mana of a specific color — its non-snow units first, so a snow unit stays available
     * for a `{S}` pip whenever a plain unit could pay instead.
     */
    fun spend(color: Color, amount: Int = 1): ManaPool? {
        val current = get(color)
        if (current < amount) return null
        val spent = when (color) {
            Color.WHITE -> copy(white = white - amount)
            Color.BLUE -> copy(blue = blue - amount)
            Color.BLACK -> copy(black = black - amount)
            Color.RED -> copy(red = red - amount)
            Color.GREEN -> copy(green = green - amount)
        }
        val snow = snowMana[color] ?: 0
        val snowSpent = (snow - (current - amount)).coerceAtLeast(0)
        val tagged = spent.copy(manaUnits = manaUnits.consume(color, amount - snowSpent, snowSpent))
        return if (snowSpent == 0) tagged else tagged.copy(snowMana = snowMana.withCount(color, current - amount))
    }

    /**
     * Remove colorless mana — non-snow units first, as [spend] does.
     */
    fun spendColorless(amount: Int = 1): ManaPool? {
        if (colorless < amount) return null
        val snowSpent = (snowColorless - (colorless - amount)).coerceAtLeast(0)
        return copy(colorless = colorless - amount, snowColorless = minOf(snowColorless, colorless - amount),
            manaUnits = manaUnits.consume(null, amount - snowSpent, snowSpent))
    }

    /**
     * Float what one solver-tapped source produced — the units of its color, or its
     * colorless amount — marked as snow when the source was snow, so a `{S}` pip paid from the
     * pool afterwards can find it.
     */
    fun addProduction(production: ManaProduction): ManaPool {
        val color = production.color
        val amount = if (color != null) production.amount else production.colorless
        var added = if (color != null) add(color, amount) else addColorless(amount)
        if (production.snow) added = added.markSnow(color, amount)
        // The other colors of a "two mana of different colors" tap (ManaProduction.extraColors).
        for ((extra, extraAmount) in production.extraColors) {
            added = added.add(extra, extraAmount).let { if (production.snow) it.markSnow(extra, extraAmount) else it }
        }
        return added
    }

    /** Total floating units that came from a snow source. */
    val snowTotal: Int get() = snowColorless + snowMana.values.sum()

    /**
     * Mark [amount] of the floating units of [color] (null = colorless) as produced by a snow
     * source. The mana itself must already be in the pool; the mark is capped at what floats.
     */
    fun markSnow(color: Color?, amount: Int): ManaPool {
        if (amount <= 0) return this
        return if (color == null) copy(snowColorless = minOf(colorless, snowColorless + amount))
        else copy(snowMana = snowMana.withCount(color, minOf(get(color), (snowMana[color] ?: 0) + amount)))
    }

    /**
     * Spend one snow unit to pay a `{S}` pip (CR 107.4h), returning the new pool and the kind
     * spent (null = colorless), or null if no snow mana floats. Colorless snow goes first — it is
     * the kind least likely to be wanted by anything else.
     */
    fun spendSnow(context: SpellPaymentContext? = null): Pair<ManaPool, Color?>? {
        val index = preferredRestrictedIndex { it.source?.isSnow == true && it.restriction.isEligibleForPayment(context) }
        if (index >= 0) {
            val entry = restrictedMana[index]
            return copy(restrictedMana = restrictedMana.toMutableList().apply { removeAt(index) },
                dischargedObligations = dischargedObligations + entry.obligationIds) to entry.color
        }
        if (snowColorless > 0) {
            return copy(colorless = colorless - 1, snowColorless = snowColorless - 1,
                manaUnits = manaUnits.consume(null, 0, 1)) to null
        }
        val color = Color.entries.firstOrNull { (snowMana[it] ?: 0) > 0 } ?: return null
        val unmarked = copy(snowMana = snowMana.withCount(color, snowMana.getValue(color) - 1))
        val spent = unmarked.add(color, -1)
        return spent.copy(manaUnits = manaUnits.consume(color, 0, 1)) to color
    }

    private fun Map<Color, Int>.withCount(color: Color, count: Int): Map<Color, Int> =
        if (count > 0) this + (color to count) else this - color

    /**
     * The ordered units of *unrestricted* floating mana this pool would spend to cover up to
     * [xAmount] of an {X} cost: colorless first (only when X is not color-restricted), then the
     * allowed colors (all colors when [xManaRestriction] is empty). Each element is the color of
     * one unit, or `null` for a colorless unit; the list length is how much of X this pool covers.
     * Restricted/rider mana is not considered.
     *
     * Shared by `CastPaymentProcessor.autoPay` (spends each unit and tallies per-color X spend)
     * and `ActivationAutoTapper.autoTapForManaCost` (uses only the count, to reduce how much X
     * it must tap sources for) so both apply the exact same coverage rule.
     */
    fun xCoveragePlan(xAmount: Int, xManaRestriction: Set<Color>): List<Color?> {
        if (xAmount <= 0) return emptyList()
        val allowed = if (xManaRestriction.isEmpty()) Color.entries else spendingColors.allowedForX(xManaRestriction)
        val plan = ArrayList<Color?>(xAmount)
        var remaining = xAmount
        // Colorless pays generic X, but never a color-restricted X.
        if (xManaRestriction.isEmpty()) {
            val take = minOf(remaining, colorless)
            repeat(take) { plan.add(null) }
            remaining -= take
        }
        for (color in Color.entries) {
            if (remaining <= 0) break
            if (color !in allowed) continue
            val take = minOf(remaining, get(color))
            repeat(take) { plan.add(color) }
            remaining -= take
        }
        return plan
    }

    /**
     * How much of an {X} amount of [xAmount] this pool can cover: eligible restricted mana first
     * (entries whose restriction is satisfied by [spellContext] and — for a color-restricted X —
     * whose color is allowed), then unrestricted mana per [xCoveragePlan]. Mirrors the spending
     * order of `CastPaymentProcessor.autoPay`, so validation counting with this method never
     * accepts an X the payment path can't actually cover from the pool.
     */
    fun xCoverage(xAmount: Int, xManaRestriction: Set<Color>, spellContext: SpellPaymentContext?): Int {
        if (xAmount <= 0) return 0
        val eligibleRestricted = restrictedMana.count { entry ->
            entry.restriction.isEligibleForPayment(spellContext) && entry.restriction.paysGeneric &&
                // A color-restricted X can't be paid with off-color or colorless restricted mana.
                (xManaRestriction.isEmpty() || (entry.color != null && entry.color in spendingColors.allowedForX(xManaRestriction)))
        }
        val fromRestricted = minOf(xAmount, eligibleRestricted)
        val fromUnrestricted = xCoveragePlan(xAmount - fromRestricted, xManaRestriction).size
        return fromRestricted + fromUnrestricted
    }

    /**
     * Check if this pool can pay a mana cost.
     * Eligible tagged mana is considered first; without a context only AnySpend entries qualify.
     */
    fun canPay(cost: ManaCost, spellContext: SpellPaymentContext? = null): Boolean {
        cost.colorlessHybridChoices()?.let { choices -> return choices.any { canPay(it, spellContext) } }
        if (allocatesExactly(cost, spellContext)) return allocateFloating(cost, spellContext) != null
        if (substitutes(cost, spellContext)) {
            return payPartialWithSpending(cost, spellContext, allowMonoHybridGeneric = true).remainingCost.symbols.all { it is ManaSymbol.X }
        }
        var remaining = this

        // First, pay colored costs — try restricted mana first, then unrestricted
        for (symbol in cost.symbols) {
            when (symbol) {
                is ManaSymbol.Colored -> {
                    remaining = remaining.trySpendColored(symbol.color, spellContext) ?: return false
                }
                is ManaSymbol.Colorless -> {
                    remaining = remaining.trySpendColorless(spellContext) ?: return false
                }
                is ManaSymbol.Generic -> {
                    // Will handle in second pass
                }
                is ManaSymbol.X -> {
                    // X is 0 unless specified otherwise
                }
                is ManaSymbol.Hybrid, is ManaSymbol.HybridPhyrexian -> {
                    val spent = remaining.trySpendHybrid(symbol.color1, symbol.color2, spellContext)
                        ?: return false
                    remaining = spent
                }
                is ManaSymbol.Phyrexian -> {
                    remaining = remaining.trySpendColored(symbol.color, spellContext) ?: return false
                }
                is ManaSymbol.MonocolorHybrid -> {
                    // Resolved after strict pips below so a strict pip of the same color claims
                    // its mana first.
                }
                ManaSymbol.Snow -> {
                    // Paid after every colored pip, before generic, so it takes only snow units
                    // nothing stricter wanted.
                }
            }
        }

        // Monocolored hybrids ({2/B}): prefer one mana of the color (cheaper, fewer mana),
        // otherwise treat as the generic amount. Strict pips are already paid above, so spending
        // the color here can't rob them, and any other hybrid can still fall back to generic.
        var monoHybridGeneric = 0
        for (symbol in cost.symbols.filterIsInstance<ManaSymbol.MonocolorHybrid>()) {
            val spent = remaining.trySpendColored(symbol.color, spellContext)
            if (spent != null) remaining = spent else monoHybridGeneric += symbol.generic
        }

        repeat(cost.snowCount) { remaining = remaining.spendSnow(spellContext)?.first ?: return false }

        // Then, pay generic costs with any remaining mana (restricted first, then unrestricted)
        val genericAmount = cost.genericAmount + monoHybridGeneric
        val availableForGeneric = remaining.total + remaining.getTotalEligibleRestricted(spellContext, forGeneric = true)
        if (availableForGeneric < genericAmount) return false

        return true
    }

    /**
     * Try to spend one colored mana, preferring eligible restricted mana first.
     */
    private fun trySpendColored(color: Color, spellContext: SpellPaymentContext?): ManaPool? {
        val fromRestricted = spendRestricted(color, spellContext)
        if (fromRestricted != null) return fromRestricted
        return spend(color)
    }

    /**
     * Try to spend one mana of either color for a hybrid pip: mana that can't pay generic
     * (ManaRestriction.CannotPayGenericCosts) of either color first, then [trySpendColored] in order.
     */
    private fun trySpendHybrid(color1: Color, color2: Color, spellContext: SpellPaymentContext?): ManaPool? {
        for (color in listOf(color1, color2)) {
            val index = restrictedMana.indexOfFirst {
                it.color == color && !it.restriction.paysGeneric && it.restriction.isEligibleForPayment(spellContext)
            }
            if (index >= 0) return spendRestricted(color, spellContext)
        }
        return trySpendColored(color1, spellContext) ?: trySpendColored(color2, spellContext)
    }

    /**
     * Try to spend one colorless mana, preferring eligible restricted mana first.
     */
    private fun trySpendColorless(spellContext: SpellPaymentContext?): ManaPool? {
        val fromRestricted = spendRestricted(null, spellContext)
        if (fromRestricted != null) return fromRestricted
        return spendColorless()
    }

    /**
     * Pay a mana cost, returning the new pool or null if can't pay.
     * Eligible tagged mana is spent first; without a context only AnySpend entries qualify.
     */
    fun pay(cost: ManaCost, spellContext: SpellPaymentContext? = null): ManaPool? {
        cost.colorlessHybridChoices()?.let { choices -> return choices.firstNotNullOfOrNull { pay(it, spellContext) } }
        if (allocatesExactly(cost, spellContext)) return allocateFloating(cost, spellContext)?.pool
        if (substitutes(cost, spellContext)) {
            val partial = payPartialWithSpending(cost, spellContext, allowMonoHybridGeneric = true)
            return partial.newPool.takeIf { partial.remainingCost.symbols.all { it is ManaSymbol.X } }
        }
        if (!canPay(cost, spellContext)) return null

        var remaining = this

        // Pay colored costs — restricted first, then unrestricted
        for (symbol in cost.symbols) {
            when (symbol) {
                is ManaSymbol.Colored -> {
                    remaining = remaining.trySpendColored(symbol.color, spellContext)!!
                }
                is ManaSymbol.Colorless -> {
                    remaining = remaining.trySpendColorless(spellContext)!!
                }
                is ManaSymbol.Generic -> {
                    // Will handle separately
                }
                is ManaSymbol.X -> {
                    // Handled by caller
                }
                is ManaSymbol.Hybrid, is ManaSymbol.HybridPhyrexian -> {
                    remaining = remaining.trySpendHybrid(symbol.color1, symbol.color2, spellContext)!!
                }
                is ManaSymbol.Phyrexian -> {
                    remaining = remaining.trySpendColored(symbol.color, spellContext)!!
                }
                is ManaSymbol.MonocolorHybrid -> {
                    // Resolved after strict pips below (mirrors canPay).
                }
                ManaSymbol.Snow -> {
                    // Paid after the colored pips (mirrors canPay).
                }
            }
        }

        // Monocolored hybrids ({2/B}): prefer one mana of the color, else fall back to generic.
        // Mirrors canPay so a cost canPay accepts is always payable here.
        var monoHybridGeneric = 0
        for (symbol in cost.symbols.filterIsInstance<ManaSymbol.MonocolorHybrid>()) {
            val spent = remaining.trySpendColored(symbol.color, spellContext)
            if (spent != null) remaining = spent else monoHybridGeneric += symbol.generic
        }

        repeat(cost.snowCount) { remaining = remaining.spendSnow(spellContext)!!.first }

        val (afterGeneric, unpaidGeneric) = remaining.payGeneric(cost.genericAmount + monoHybridGeneric, spellContext)
        return afterGeneric.takeIf { unpaidGeneric == 0 }
    }

    /**
     * This pool with the mana a color-restricted `{X}` ("spend only black mana on X", Consume
     * Spirit) still needs held back from generic costs: [xMana] units of [xManaRestriction]'s
     * colors, or as many as there are. X is paid after the rest of the cost, so without this
     * floating {B}{R} pays {1} with the black and leaves the X unpayable. No-op when X takes any mana.
     */
    fun holdingForX(xMana: Int, xManaRestriction: Set<Color>): ManaPool =
        if (xManaRestriction.isEmpty() || xMana <= 0) this
        else copy(heldForX = HeldForX(xMana, spendingColors.allowedForX(xManaRestriction)))

    /**
     * Pay up to [amount] generic: eligible restricted mana first, then colorless, then colored,
     * leaving what [heldForX] keeps. Returns the pool and the generic still owed; [onSpend] hears
     * the color of each unit spent (null for colorless).
     */
    private fun payGeneric(amount: Int, spellContext: SpellPaymentContext?, onSpend: (Color?) -> Unit = {}): Pair<ManaPool, Int> {
        var remaining = this
        var owed = amount
        val held = heldForX
        var spare = if (held == null) 0 else held.colors.sumOf { get(it) } - held.amount + restrictedMana.count {
            it.color in held.colors && it.restriction.isEligibleForPayment(spellContext) && it.restriction.paysGeneric
        }
        fun mayPay(color: Color?) = owed > 0 && (held == null || color !in held.colors || spare > 0)
        fun spent(color: Color?, pool: ManaPool) {
            remaining = pool
            owed--
            if (held != null && color in held.colors) spare--
            onSpend(color)
        }

        for (entry in restrictedMana) {
            if (!mayPay(entry.color) || !entry.restriction.isEligibleForPayment(spellContext) || !entry.restriction.paysGeneric) continue
            remaining.spendRestricted(entry.color, spellContext, forGeneric = true)?.let { spent(entry.color, it) }
        }
        while (owed > 0 && remaining.colorless > 0) spent(null, remaining.spendColorless()!!)
        for (color in Color.entries) {
            while (mayPay(color) && remaining.get(color) > 0) spent(color, remaining.spend(color)!!)
        }
        return remaining to owed
    }

    /**
     * Result of a partial mana payment.
     */
    data class PartialPaymentResult(
        val newPool: ManaPool,
        val remainingCost: ManaCost,
        val manaSpent: ManaPool
    )

    /**
     * The largest part of [cost] the floating pool pays exactly, through [allocateFloating]: pips
     * are kept one at a time, colored requirements before generic, while the kept set stays
     * payable; the rest (and any X) is left for the lands. Used when snow mana may stand in for a
     * color — the greedy partial path below can't see which floating units are snow, so with
     * floating snow {G} and a Swamp it would leave {B}{B} for the Swamp alone. Null when the pool
     * pays none of it.
     */
    private fun payPartialExactly(cost: ManaCost, context: SpellPaymentContext): PartialPaymentResult? {
        val pips = cost.symbols.flatMap { symbol ->
            when (symbol) {
                is ManaSymbol.Generic -> List(symbol.amount) { ManaSymbol.Generic(1) }
                is ManaSymbol.X -> emptyList()
                else -> listOf(symbol)
            }
        }.sortedBy { if (it is ManaSymbol.Generic) 1 else 0 }
        val kept = mutableListOf<ManaSymbol>()
        val unpaid = mutableListOf<ManaSymbol>()
        for (pip in pips) {
            if (allocateFloating(ManaCost(kept + pip), context) != null) kept += pip else unpaid += pip
        }
        if (kept.isEmpty()) return null
        val allocation = allocateFloating(ManaCost(kept), context) ?: return null
        val unpaidGeneric = unpaid.count { it is ManaSymbol.Generic }
        val remaining = unpaid.filter { it !is ManaSymbol.Generic } +
            (if (unpaidGeneric > 0) listOf(ManaSymbol.Generic(unpaidGeneric)) else emptyList()) +
            cost.symbols.filterIsInstance<ManaSymbol.X>()
        return PartialPaymentResult(allocation.pool, ManaCost(remaining), allocation.spent)
    }

    /**
     * Pay as much of a mana cost as possible from this pool.
     * Returns the new pool, the remaining unpaid cost, and the mana that was spent.
     * This is used for AutoPay to use floating mana before tapping lands.
     * Eligible tagged mana is spent first; without a context only AnySpend entries qualify.
     */
    fun payPartial(cost: ManaCost, spellContext: SpellPaymentContext? = null): PartialPaymentResult {
        if (cost.symbols.any { it is ManaSymbol.MonocolorHybrid && it.colorlessAlternative }) {
            allocateFloating(cost, spellContext)?.let {
                return PartialPaymentResult(it.pool, ManaCost(cost.symbols.filterIsInstance<ManaSymbol.X>()), it.spent)
            }
        }
        if (allocatesExactly(cost, spellContext)) {
            allocateFloating(cost, spellContext)?.let {
                return PartialPaymentResult(it.pool, ManaCost(cost.symbols.filterIsInstance<ManaSymbol.X>()), it.spent)
            }
            if (spellContext?.spendAsAnyColor == ManaSpentAsAnyColor.SNOW) {
                payPartialExactly(cost, spellContext)?.let { return it }
            }
        }
        if (substitutes(cost, spellContext)) {
            if (cost.symbols.any { it is ManaSymbol.MonocolorHybrid }) {
                val full = payPartialWithSpending(cost, spellContext, allowMonoHybridGeneric = true)
                if (full.remainingCost.symbols.all { it is ManaSymbol.X }) return full
            }
            return payPartialWithSpending(cost, spellContext)
        }
        var remaining = this
        val unpaidSymbols = mutableListOf<ManaSymbol>()

        // Track mana spent
        var whiteSpent = 0
        var blueSpent = 0
        var blackSpent = 0
        var redSpent = 0
        var greenSpent = 0
        var colorlessSpent = 0

        fun trackColorSpent(color: Color) {
            when (color) {
                Color.WHITE -> whiteSpent++
                Color.BLUE -> blueSpent++
                Color.BLACK -> blackSpent++
                Color.RED -> redSpent++
                Color.GREEN -> greenSpent++
            }
        }

        // Try to pay colored costs first — restricted mana preferred
        for (symbol in cost.symbols) {
            when (symbol) {
                is ManaSymbol.Colored -> {
                    val spent = remaining.trySpendColored(symbol.color, spellContext)
                    if (spent != null) {
                        remaining = spent
                        trackColorSpent(symbol.color)
                    } else {
                        unpaidSymbols.add(symbol)
                    }
                }
                is ManaSymbol.Colorless -> {
                    val spent = remaining.trySpendColorless(spellContext)
                    if (spent != null) {
                        remaining = spent
                        colorlessSpent++
                    } else {
                        unpaidSymbols.add(symbol)
                    }
                }
                is ManaSymbol.Hybrid, is ManaSymbol.HybridPhyrexian -> {
                    val beforeRemaining = remaining
                    val spent = remaining.trySpendHybrid(symbol.color1, symbol.color2, spellContext)
                    if (spent != null) {
                        // Determine which color was used by checking what changed
                        val color1Before = beforeRemaining.get(symbol.color1) +
                            beforeRemaining.restrictedMana.count { it.color == symbol.color1 }
                        val color1After = spent.get(symbol.color1) +
                            spent.restrictedMana.count { it.color == symbol.color1 }
                        if (color1Before > color1After) {
                            trackColorSpent(symbol.color1)
                        } else {
                            trackColorSpent(symbol.color2)
                        }
                        remaining = spent
                    } else {
                        unpaidSymbols.add(symbol)
                    }
                }
                is ManaSymbol.Phyrexian -> {
                    val spent = remaining.trySpendColored(symbol.color, spellContext)
                    if (spent != null) {
                        remaining = spent
                        trackColorSpent(symbol.color)
                    } else {
                        unpaidSymbols.add(symbol)
                    }
                }
                is ManaSymbol.MonocolorHybrid -> {
                    // Spend floating mana of the color if available; otherwise leave the hybrid
                    // unpaid (as-is) so the land solver keeps the color-vs-generic choice rather
                    // than locking it to the generic amount.
                    val spent = remaining.trySpendColored(symbol.color, spellContext)
                    if (spent != null) {
                        remaining = spent
                        trackColorSpent(symbol.color)
                    } else {
                        unpaidSymbols.add(symbol)
                    }
                }
                is ManaSymbol.Generic -> {
                    unpaidSymbols.add(symbol)
                }
                is ManaSymbol.X -> {
                    unpaidSymbols.add(symbol)
                }
                ManaSymbol.Snow -> {
                    // Paid below, once every colored pip has had its claim.
                }
            }
        }

        repeat(cost.snowCount) {
            val paid = remaining.spendSnow(spellContext)
            if (paid == null) {
                unpaidSymbols.add(ManaSymbol.Snow)
            } else {
                remaining = paid.first
                paid.second?.let(::trackColorSpent) ?: colorlessSpent++
            }
        }

        // Now pay generic costs with remaining mana
        var genericRemaining = unpaidSymbols.filterIsInstance<ManaSymbol.Generic>().sumOf { it.amount }
        unpaidSymbols.removeAll { it is ManaSymbol.Generic }

        val (afterGeneric, unpaidGeneric) = remaining.payGeneric(genericRemaining, spellContext) { color ->
            if (color != null) trackColorSpent(color) else colorlessSpent++
        }
        remaining = afterGeneric
        genericRemaining = unpaidGeneric

        // Add remaining generic back to unpaid
        if (genericRemaining > 0) {
            unpaidSymbols.add(ManaSymbol.Generic(genericRemaining))
        }

        return PartialPaymentResult(
            newPool = remaining,
            remainingCost = ManaCost(unpaidSymbols),
            manaSpent = ManaPool(
                white = whiteSpent,
                blue = blueSpent,
                black = blackSpent,
                red = redSpent,
                green = greenSpent,
                colorless = colorlessSpent
            )
        )
    }

    /** Maximum matching of colored pips to actual mana colors; no subset enumeration.
     * Augmenting paths reserve inflexible pips even when flexible ones appear first in the cost.
     * Unpaid pips keep their ORIGINAL symbols, so a later land/payment pass retains every option.
     */
    private fun payPartialWithSpending(
        cost: ManaCost,
        context: SpellPaymentContext?,
        allowMonoHybridGeneric: Boolean = false
    ): PartialPaymentResult {
        val symbols = cost.symbols.filter { it !is ManaSymbol.Generic && it !is ManaSymbol.X && it !is ManaSymbol.Snow }
        val permissions = colorsFor(context).withSubstitute(context?.substituteColor)
        fun options(symbol: ManaSymbol): List<Color?> {
            // Colorless spent as though it were a color comes last: native colors first.
            val anyColorless = context?.spendAsAnyColor == ManaSpentAsAnyColor.COLORLESS
            fun colors(vararg required: Color): List<Color?> {
                val colored = permissions.payableColors(required.asList())
                val colorless = anyColorless || required.any { null in permissions[it].orEmpty() }
                return colored + if (colorless) listOf(null) else emptyList()
            }
            return when (symbol) {
                is ManaSymbol.Colored -> colors(symbol.color)
                is ManaSymbol.Phyrexian -> colors(symbol.color)
                is ManaSymbol.Hybrid, is ManaSymbol.HybridPhyrexian -> colors(symbol.color1, symbol.color2)
                is ManaSymbol.MonocolorHybrid -> if (symbol.colorlessAlternative) colors(symbol.color) + listOf(null)
                    else colors(symbol.color)
                is ManaSymbol.Colorless -> listOf(null) + permissions[null].orEmpty().filterNotNull()
                else -> emptyList()
            }
        }
        val choices = symbols.map(::options)
        val assigned = arrayOfNulls<Color>(symbols.size)
        val matched = BooleanArray(symbols.size)
        val capacities = (Color.entries.map { it as Color? } + null).associateWith { color ->
            val plain = if (color == null) colorless else get(color)
            plain + getEligibleRestrictedCount(color, context)
        }
        val occupants = capacities.keys.associateWith { mutableListOf<Int>() }
        fun augment(pip: Int, visited: MutableSet<Color?>): Boolean {
            for (color in choices[pip]) {
                if (!visited.add(color)) continue
                val used = occupants.getValue(color)
                if (used.size < capacities.getValue(color)) {
                    used.add(pip); assigned[pip] = color; matched[pip] = true
                    return true
                }
                for (other in used.toList()) {
                    if (augment(other, visited)) {
                        used.remove(other); used.add(pip); assigned[pip] = color; matched[pip] = true
                        return true
                    }
                }
            }
            return false
        }
        // A mono-hybrid can use generic instead; give strict pips first claim to colored mana.
        val strictPips = symbols.indices.filter { symbols[it] !is ManaSymbol.MonocolorHybrid }
            .sortedBy { choices[it].size }
        for (i in strictPips + symbols.indices.filter { symbols[it] is ManaSymbol.MonocolorHybrid }) augment(i, mutableSetOf())
        var pool = copy(spendingColors = emptyMap(), unownedSpendingColors = null)
        var spent = EMPTY
        val unpaid = mutableListOf<ManaSymbol>()
        val generic = cost.genericAmount
        for (i in symbols.indices) {
            if (matched[i]) {
                val color = assigned[i]
                pool = if (color == null) pool.trySpendColorless(context)!! else pool.trySpendColored(color, context)!!
                spent = if (color == null) spent.addColorless() else spent.add(color)
            }
        }
        repeat(cost.snowCount) {
            val paid = pool.spendSnow(context)
            if (paid == null) {
                unpaid.add(ManaSymbol.Snow)
            } else {
                pool = paid.first
                spent = paid.second?.let { spent.add(it) } ?: spent.addColorless()
            }
        }
        val genericPartial = pool.payPartial(ManaCost(listOf(ManaSymbol.Generic(generic))), context)
        pool = genericPartial.newPool
        val genericSpent = genericPartial.manaSpent
        spent = Color.entries.fold(spent) { acc, color -> acc.add(color, genericSpent.get(color)) }
            .addColorless(genericSpent.colorless)
        unpaid.addAll(genericPartial.remainingCost.symbols)
        for (i in symbols.indices.filter { !matched[it] }) {
            val symbol = symbols[i]
            // Partial payment must preserve the colored alternative for the later source pass.
            // Full-pool payment can select generic once that entire alternative is available.
            if (allowMonoHybridGeneric && symbol is ManaSymbol.MonocolorHybrid && !symbol.colorlessAlternative) {
                val fallback = ManaCost(listOf(ManaSymbol.Generic(symbol.generic)))
                val paid = pool.payPartial(fallback, context)
                if (paid.remainingCost.isEmpty()) {
                    pool = paid.newPool
                    spent = Color.entries.fold(spent) { acc, color -> acc.add(color, paid.manaSpent.get(color)) }
                        .addColorless(paid.manaSpent.colorless)
                    continue
                }
            }
            unpaid.add(symbol)
        }
        unpaid.addAll(cost.symbols.filterIsInstance<ManaSymbol.X>())
        return PartialPaymentResult(pool.copy(spendingColors = spendingColors, unownedSpendingColors = unownedSpendingColors), ManaCost(unpaid), spent)
    }

    /**
     * Record a spell's floating payment after all pips, including X, have been spent.
     * A tag still floating belongs to a later payment, even if a different source paid this one.
     * Snow is counted separately by color, including snow mana with no source tag.
     */
    internal fun settleCastProvenance(before: ManaPool): Pair<ManaPool, SpentManaProvenance> {
        val (remaining, ordinary) = if (before.manaUnits.isEmpty()) {
            consumeProvenance(before.total - total)
        } else {
            consumeTaggedProvenance(before)
        }
        return remaining to (ordinary +
            SpentManaProvenance.ofConsumedRestricted(before.restrictedMana, restrictedMana) +
            SpentManaProvenance.ofFloatingSnow(before.snowMana, before.snowTotal, snowMana, snowTotal))
    }

    private fun consumeTaggedProvenance(before: ManaPool): Pair<ManaPool, SpentManaProvenance> {
        if (before.total == total) return this to SpentManaProvenance()
        val untaggedSpent = ((before.total - total) - (before.manaUnits.size - manaUnits.size)).coerceAtLeast(0)
        val original = before.manaUnits.map { it.source }
        val left = manaUnits.map { it.source }
        // Only aggregate counts without a corresponding unit use the count-based fallback.
        fun <K> settle(counts: Map<K, Int>, tagged: Map<K, Int>, retained: Map<K, Int>): Pair<Map<K, Int>, Map<K, Int>> {
            val remaining = retained.toMutableMap()
            val consumed = mutableMapOf<K, Int>()
            for ((key, count) in tagged) {
                val spent = count - (retained[key] ?: 0)
                if (spent > 0) consumed[key] = spent
            }
            for ((key, count) in counts) {
                val untagged = count - (tagged[key] ?: 0)
                if (untagged <= 0) continue
                val spent = minOf(untagged, untaggedSpent)
                if (spent > 0) consumed.merge(key, spent, Int::plus)
                if (untagged > spent) remaining.merge(key, untagged - spent, Int::plus)
            }
            return remaining to consumed
        }
        val initial = SpentManaProvenance.ofUnits(original)
        val retained = SpentManaProvenance.ofUnits(left)
        val (subtypes, spentSubtypes) = settle(manaBySubtype, initial.bySubtype, retained.bySubtype)
        val (types, spentTypes) = settle(manaByCardType, initial.byCardType, retained.byCardType)
        val (sources, spentSources) = settle(manaBySource, original.groupingBy { it.sourceId }.eachCount(),
            left.groupingBy { it.sourceId }.eachCount())
        return copy(manaBySubtype = subtypes, manaBySource = sources, manaByCardType = types) to
            SpentManaProvenance(spentSubtypes, spentSources.keys, spentTypes)
    }

    /**
     * Consume mana provenance tags proportional to [unrestrictedSpent] — the count of unrestricted
     * floating mana pulled from the pool by a payment. Each subtype / source / card-type counter is reduced by
     * `min(count, unrestrictedSpent)` (the same greedy, proportional rule the legacy Treasure
     * counter used), and the consumed amounts are returned as a [SpentManaProvenance] so the caller
     * can stamp the spell/event. Restricted units carry their own tag on each entry instead — see
     * [SpentManaProvenance.ofConsumedRestricted].
     */
    fun consumeProvenance(unrestrictedSpent: Int): Pair<ManaPool, SpentManaProvenance> {
        if (unrestrictedSpent <= 0 || (manaBySubtype.isEmpty() && manaBySource.isEmpty() && manaByCardType.isEmpty())) {
            return this to SpentManaProvenance()
        }
        val (newSubtype, consumedSubtypes) = consumeCounts(manaBySubtype, unrestrictedSpent)
        val (newSource, consumedSources) = consumeCounts(manaBySource, unrestrictedSpent)
        val (newCardType, consumedCardTypes) = consumeCounts(manaByCardType, unrestrictedSpent)
        return copy(manaBySubtype = newSubtype, manaBySource = newSource, manaByCardType = newCardType) to
            SpentManaProvenance(consumedSubtypes, consumedSources.keys, consumedCardTypes)
    }

    /** Reduce each counter by `min(count, spent)`; returns the remaining and the consumed counts. */
    private fun <K> consumeCounts(counts: Map<K, Int>, spent: Int): Pair<Map<K, Int>, Map<K, Int>> {
        if (counts.isEmpty()) return counts to emptyMap()
        val consumed = mutableMapOf<K, Int>()
        val remaining = mutableMapOf<K, Int>()
        for ((key, count) in counts) {
            val used = minOf(count, spent)
            if (used > 0) consumed[key] = used
            if (count - used > 0) remaining[key] = count - used
        }
        return remaining to consumed
    }

    /**
     * Empty the mana pool (at end of phases).
     */
    fun empty(): ManaPool = EMPTY

    companion object {
        val EMPTY = ManaPool()
    }
}
