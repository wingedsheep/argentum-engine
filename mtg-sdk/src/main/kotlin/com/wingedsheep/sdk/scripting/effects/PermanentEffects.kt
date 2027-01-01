package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.text.replaceColorNames
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import com.wingedsheep.sdk.scripting.text.replaceWords
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Permanent State Transformation Effects
// (animation, morph, equipment, exile-on-leave)
// =============================================================================

/**
 * Target land becomes an X/Y creature until end of turn. It's still a land.
 * Used for Kamahl, Fist of Krosa: "{G}: Target land becomes a 1/1 creature until end of turn. It's still a land."
 *
 * Creates two floating effects:
 * 1. Layer.TYPE + AddType("Creature") - adds the Creature type
 * 2. Layer.POWER_TOUGHNESS + Sublayer.SET_VALUES + SetPowerToughness - sets base P/T
 *
 * @property target The land to animate
 * @property power The base power to set
 * @property toughness The base toughness to set
 * @property duration How long the effect lasts
 */
@SerialName("AnimateLand")
@Serializable
data class AnimateLandEffect(
    val target: EffectTarget,
    val power: Int = 1,
    val toughness: Int = 1,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${target.description} becomes a $power/$toughness creature")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
        append(". It's still a land.")
    }
}

/**
 * Target permanent becomes a creature with specified characteristics until end of turn.
 * More general than AnimateLandEffect — can also remove types (e.g., Planeswalker),
 * grant keywords, set subtypes, and change color.
 *
 * Used for Sarkhan, the Dragonspeaker's +1: "becomes a legendary 4/4 red Dragon creature
 * with flying, indestructible, and haste."
 *
 * Creates floating effects across multiple layers:
 * - Layer.TYPE: AddType("CREATURE"), RemoveType for each removeType, SetCreatureSubtypes
 * - Layer.COLOR: ChangeColor if colors specified
 * - Layer.ABILITY: GrantKeyword for each keyword
 * - Layer.POWER_TOUGHNESS + Sublayer.SET_VALUES: SetPowerToughness
 *
 * @property target The permanent to animate
 * @property power The base power to set (a [DynamicAmount]; use `DynamicAmount.Fixed(n)` for a
 *   constant — Sarkhan's "4/4 Dragon" — or a live amount like `X plus 1` for Fractalize's Fractal).
 *   The amount is evaluated once when the effect resolves and stamped as a fixed base-P/T floating
 *   effect (CR 613.4c — the value is locked in when the effect starts applying), so it does not keep
 *   recomputing if the underlying amount changes later.
 * @property toughness The base toughness to set (a [DynamicAmount]; same evaluation as [power]).
 * @property keywords Keywords to grant (e.g., flying, indestructible, haste)
 * @property creatureTypes Creature subtypes to *set*, replacing all existing subtypes (e.g.,
 *   "Dragon"; "Fractal" loses all other creature types — Layer 4 set effect)
 * @property removeTypes Types to remove (e.g., "PLANESWALKER")
 * @property removeSubtypes Subtypes to remove, keeping every other subtype — "it isn't an
 *   Equipment" when an Equipment animates itself (Dancing Sword). Card types go in [removeTypes];
 *   replacing *all* creature subtypes is [creatureTypes].
 * @property colors Colors to set, replacing all existing colors (null = keep existing). An explicit
 *   set loses all other colors (e.g. green+blue for a Fractal).
 * @property imageUri Optional *display-only* card-image override shown for the animated permanent
 *   while the effect lasts (e.g. a token's art for a creature that becomes that token type —
 *   Fractalize's Fractal). Purely cosmetic: it changes no characteristic, only what the client
 *   renders, and reverts together with the rest of the animate when [duration] expires. `null`
 *   keeps the permanent's own art.
 * @property duration How long the effect lasts
 */
@SerialName("BecomeCreature")
@Serializable
data class BecomeCreatureEffect(
    val target: EffectTarget = EffectTarget.Self,
    val power: DynamicAmount,
    val toughness: DynamicAmount,
    val keywords: Set<Keyword> = emptySet(),
    val creatureTypes: Set<String> = emptySet(),
    val removeTypes: Set<String> = emptySet(),
    /**
     * Additional card types to grant alongside CREATURE (added, not replaced — the permanent keeps
     * its existing types). Use for "becomes a 2/2 Assembly-Worker **artifact** creature. It's still
     * a land" (Mishra's Factory): `addTypes = setOf("ARTIFACT")`. The CREATURE type is always
     * granted; list any other type here.
     */
    val addTypes: Set<String> = emptySet(),
    val colors: Set<String>? = null,
    val imageUri: String? = null,
    val duration: Duration = Duration.EndOfTurn,
    /**
     * Optional dynamic base power. When non-null, the Layer 7b base-P/T floating effect uses
     * [SerializableModification.SetPowerToughnessDynamic] with this amount instead of the fixed
     * [power], recomputed continuously at projection. Use `DynamicAmount.EntityProperty(
     * EffectTarget.AffectedEntity, EntityNumericProperty.ManaValue)` for "power equal to its
     * mana value" (Xenic Poltergeist). Both [dynamicPower] and [dynamicToughness] must be supplied
     * together; the fixed [power]/[toughness] then serve only as the rules-text display.
     */
    val dynamicPower: DynamicAmount? = null,
    /** Optional dynamic base toughness — see [dynamicPower]. */
    val dynamicToughness: DynamicAmount? = null,
    val removeSubtypes: Set<String> = emptySet()
) : Effect {
    override val description: String = buildString {
        val ptText = if (dynamicPower != null && dynamicToughness != null) "*/*"
            else "${power.description}/${toughness.description}"
        append("${target.description} becomes a $ptText ")
        if (addTypes.isNotEmpty()) append("${addTypes.joinToString(" ") { it.lowercase() }} ")
        append("creature")
        if (creatureTypes.isNotEmpty()) append(" ${creatureTypes.joinToString("/")}")
        if (keywords.isNotEmpty()) append(" with ${keywords.joinToString(", ") { it.name.lowercase() }}")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newPower = power.applyTextReplacement(replacer)
        val newToughness = toughness.applyTextReplacement(replacer)
        val newDynamicPower = dynamicPower?.applyTextReplacement(replacer)
        val newDynamicToughness = dynamicToughness?.applyTextReplacement(replacer)
        val newColors = colors?.replaceColorNames(replacer)
        val newCreatureTypes = creatureTypes.mapTo(linkedSetOf(), replacer::replaceCreatureType)
        val newRemoveSubtypes = removeSubtypes.mapTo(linkedSetOf(), replacer::replaceCreatureType)
        val newKeywords = keywords.replaceWords(replacer)
        return if (newPower === power && newToughness === toughness && newDynamicPower === dynamicPower &&
            newDynamicToughness === dynamicToughness && newColors == colors && newCreatureTypes == creatureTypes &&
            newRemoveSubtypes == removeSubtypes && newKeywords === keywords) this
        else copy(power = newPower, toughness = newToughness, dynamicPower = newDynamicPower,
            dynamicToughness = newDynamicToughness, colors = newColors, creatureTypes = newCreatureTypes,
            removeSubtypes = newRemoveSubtypes, keywords = newKeywords)
    }
}

/**
 * Target permanent becomes an artifact with a fixed set of card types and subtypes, optionally
 * losing all other card types and abilities and gaining a single activated ability — modeled as
 * continuous floating effects keyed to that entity (Layer 4 type/subtype, Layer 5 color, Layer 6
 * "lose all abilities"), plus a [com.wingedsheep.sdk.scripting.ActivatedAbility] grant.
 *
 * The general "becomes a Treasure/Food/Clue/artifact" transform — name the mechanic, not the
 * card. Vraska, the Silencer uses it to make a returned dead creature "a Treasure artifact with
 * '{T}, Sacrifice this artifact: Add one mana of any color', and it loses all other card types"
 * with [duration] = `Duration.Permanent`. Pair with a graveyard→battlefield return.
 *
 * Differs from [BecomeCreatureEffect] (which adds CREATURE + sets P/T): this *replaces* all card
 * types with [cardTypes] and all subtypes with [subtypes] (CR 613.4 Layer 4 set effects), so the
 * resulting permanent is exactly the named artifact, nothing more.
 *
 * @property target The permanent to transform
 * @property cardTypes Card types to set, replacing all existing ones (e.g. `setOf("ARTIFACT")`).
 *   `null` keeps the permanent's existing card types unchanged — used when only subtypes/abilities
 *   change (Ultima's blighted land "loses all land types and abilities" but stays a land and keeps
 *   any other card types such as artifact, per its ruling).
 * @property subtypes Subtypes to set, replacing all existing ones (e.g. `setOf("Treasure")`;
 *   `emptySet()` strips all subtypes — "loses all land types"). `null` keeps the permanent's
 *   existing subtypes unchanged, the sibling of [cardTypes]'s `null` — for a transform that only
 *   renames or grants ("it becomes a legendary creature named Mileva, the Stalwart", Tenth
 *   District Hero, which stays whatever creature types it already had). Distinguishing "set to
 *   nothing" from "don't touch" is why this is nullable rather than defaulting to a no-op.
 * @property colors Colors to set (`emptySet()` = colorless, the default; `null` = keep existing)
 * @property loseAllAbilities Whether the permanent loses all printed/granted-via-projection abilities
 * @property name Name to set, replacing the permanent's own (CR 612.8 — "loses any names it had
 *   and has only the specified name"), applied at Layer 3 (TEXT) before the type/color layers.
 *   `null` keeps the printed name. Used by The Irencrag becoming "Everflame, Heroes' Legacy".
 *   Only supertypes survive a rename, so two same-controller permanents renamed alike can collide
 *   under the legend rule.
 * @property grantedAbility A single activated ability the transformed permanent gains (e.g. the
 *   Treasure sac-for-mana ability). Granted via the durable granted-activated-ability record, so it
 *   survives [loseAllAbilities] (which only strips projected abilities).
 * @property grantedStaticAbilities Static abilities the transformed permanent gains — the static
 *   counterpart to [grantedAbility], for "it gains equip {3} and \"Equipped creature gets +3/+3\"
 *   and loses all other abilities" (The Irencrag). These are appended to the permanent's own
 *   continuous-effect source list, so they project through the layer system (an attached-creature
 *   `ModifyStats` really does pump the equipped creature) and are exempt from this same effect's
 *   [loseAllAbilities] wipe — the permanent is the source of that wipe, and a source's own
 *   continuous effects are never suppressed by it. Because that channel is the permanent's own
 *   component, the grant lasts for as long as the permanent stays on the battlefield: pair it with
 *   `Duration.Permanent`, which has the same lifetime. Shorter durations govern the type/color/
 *   ability-wipe layers only and would leave these grants behind, so the executor ignores them.
 * @property duration How long the transform lasts (`Duration.Permanent` for an indefinite change
 *   that ends only when the permanent leaves the battlefield)
 */
@SerialName("BecomeArtifact")
@Serializable
data class BecomeArtifactEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val cardTypes: Set<String>? = setOf("ARTIFACT"),
    val subtypes: Set<String>? = emptySet(),
    val colors: Set<com.wingedsheep.sdk.core.Color>? = emptySet(),
    val loseAllAbilities: Boolean = true,
    val name: String? = null,
    val grantedAbility: com.wingedsheep.sdk.scripting.ActivatedAbility? = null,
    val grantedStaticAbilities: List<com.wingedsheep.sdk.scripting.StaticAbility> = emptyList(),
    val duration: Duration = Duration.Permanent
) : Effect {
    override val description: String = buildString {
        append("${target.description} becomes ")
        if (colors?.isEmpty() == true) append("a colorless ")
        if (!subtypes.isNullOrEmpty()) append(subtypes.joinToString(" "))
        if (!cardTypes.isNullOrEmpty()) {
            if (!subtypes.isNullOrEmpty()) append(" ")
            append(cardTypes.joinToString(" ") { it.lowercase() })
        }
        if (name != null) append(" named $name")
        val gained = listOfNotNull(grantedAbility?.description) + grantedStaticAbilities.map { it.description }
        if (gained.isNotEmpty()) append(" with ${gained.joinToString(" and ") { "\"$it\"" }}")
        if (loseAllAbilities) append(" and loses all other card types and abilities")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAbility = grantedAbility?.applyTextReplacement(replacer)
        val newStatics = grantedStaticAbilities.applyTextReplacement(replacer)
        val newColors = colors?.replaceColorWords(replacer)
        val newSubtypes = subtypes?.mapTo(linkedSetOf(), replacer::replaceCreatureType)
        return if (newAbility !== grantedAbility || newStatics != grantedStaticAbilities || newColors != colors ||
            newSubtypes != subtypes)
            copy(grantedAbility = newAbility, grantedStaticAbilities = newStatics, colors = newColors,
                subtypes = newSubtypes) else this
    }
}

/**
 * One-shot: animate every permanent matching [filter] into a creature for [duration], setting its
 * base power and toughness to [power]/[toughness] (each a [DynamicAmount] evaluated per affected
 * permanent — e.g. `EntityProperty(AffectedEntity, ManaValue)` for "P/T equal to its mana value")
 * and (optionally) stripping all of its abilities. Implemented as floating continuous effects keyed
 * to the matched set, captured once at resolution time (CR 611.2c — the set of affected permanents
 * is locked in):
 * - Layer 4 (TYPE): AddType("CREATURE")
 * - Layer 6 (ABILITY): RemoveAllAbilities, when [loseAllAbilities]
 * - Layer 7b (POWER_TOUGHNESS, SET_VALUES): base P/T = [power]/[toughness]
 *
 * This is the one-shot, fixed-set companion to expressing the same effect *continuously* through
 * [com.wingedsheep.sdk.scripting.GrantCardType] + [com.wingedsheep.sdk.scripting.LoseAllAbilities] +
 * [com.wingedsheep.sdk.scripting.SetBasePowerToughnessDynamicStatic] group statics on a permanent
 * (which take the same [DynamicAmount] P/T), bundled in one
 * [com.wingedsheep.sdk.scripting.CompositeStaticAbility] so every layer reaches the same objects. Use the statics for the while-on-battlefield behavior;
 * use this effect for the "this effect continues until end of turn" linger when the permanent that
 * generated those statics leaves — Titania's Song: "Each noncreature artifact ... becomes an
 * artifact creature with power and toughness each equal to its mana value. If this enchantment
 * leaves the battlefield, this effect continues until end of turn." Reusable for any "all X become
 * creatures with P/T [formula] (and lose their abilities) until end of turn" effect — name the
 * mechanic, not the card.
 *
 * @property filter Which permanents to animate (evaluated against the battlefield at resolution)
 * @property power Base power each animated permanent is set to (per-entity dynamic value)
 * @property toughness Base toughness each animated permanent is set to (per-entity dynamic value)
 * @property loseAllAbilities Whether the animated permanents also lose all abilities
 * @property duration How long the animation lasts (defaults to end of turn)
 */
@SerialName("MassAnimate")
@Serializable
data class MassAnimateEffect(
    val filter: GameObjectFilter,
    val power: DynamicAmount,
    val toughness: DynamicAmount,
    val loseAllAbilities: Boolean = true,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("Each ${filter.description}")
        if (loseAllAbilities) append(" loses all abilities and")
        append(" becomes a creature with power and toughness set to ${power.description}/${toughness.description}")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }
    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newPower = power.applyTextReplacement(replacer)
        val newToughness = toughness.applyTextReplacement(replacer)
        return if (newFilter === filter && newPower === power && newToughness === toughness) this
        else copy(filter = newFilter, power = newPower, toughness = newToughness)
    }
}

/**
 * Target permanent becomes saddled until end of turn (CR 702.171b). This is the resolving
 * effect of a Saddle ability: it stamps a transient "saddled" marker on the permanent (the
 * engine's `SaddledComponent`), which Mount payoffs read via `Conditions.SourceIsSaddled` /
 * `StatePredicate.IsSaddled`. The marker is engine state, not a copiable value, and is cleared
 * at end-of-turn cleanup or when the permanent leaves the battlefield.
 *
 * Defaults to [EffectTarget.Self] because a Saddle ability always saddles its own source.
 *
 * @property target The permanent to mark as saddled
 */
@SerialName("BecomeSaddled")
@Serializable
data class BecomeSaddledEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String = "${target.description} becomes saddled until end of turn"
}

/**
 * Target Vehicle becomes crewed (CR 702.122e) — the bookkeeping half of a crew ability's
 * resolution, composed after its "becomes an artifact creature until end of turn". Changes no
 * characteristic: it records the resolution and emits the engine's `BecameCrewedEvent`, which
 * "whenever this Vehicle becomes crewed [for the first time each turn]" triggers match. The crew
 * handler composes it; cards don't author it.
 *
 * @property target The Vehicle whose crew ability resolved
 */
@SerialName("BecomeCrewed")
@Serializable
data class BecomeCrewedEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String = "${target.description} becomes crewed"
}

/**
 * Target permanent becomes solved (CR 719.3b) — the resolving effect of a Case's "To solve"
 * triggered ability. Stamps the engine's `SolvedComponent`, which the Case's "Solved —" abilities
 * read back through `Conditions.SourceIsSolved` / `StatePredicate.IsSolved`.
 *
 * The designation is sticky and one-way: once a permanent is solved it stays solved until it
 * leaves the battlefield, so re-solving is a harmless no-op and there is no inverse effect.
 * Like saddled it is engine state rather than a copiable value (CR 719.3b), so copying a solved
 * Case produces an unsolved one.
 *
 * Defaults to [EffectTarget.Self] because a Case's "To solve" trigger always solves its own source;
 * the [target] is parameterized anyway so an outside effect ("solve target Case you control") can
 * reuse it.
 *
 * @property target The permanent to give the solved designation
 */
@SerialName("BecomeSolved")
@Serializable
data class BecomeSolvedEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String = "${target.description} becomes solved"
}

/**
 * Target permanent becomes renowned (CR 702.112b) — the designation half of the renown trigger
 * the engine derives from [com.wingedsheep.sdk.core.Keyword.RENOWN]. Stamps the engine's
 * `RenownedComponent`, which renown payoffs read back through `Conditions.SourceIsRenowned` /
 * `StatePredicate.IsRenowned`.
 *
 * Sticky and one-way like [BecomeSolvedEffect]: once a permanent becomes renowned it stays
 * renowned until it leaves the battlefield, and there is no "unrenown". Renowned is neither an
 * ability nor part of the permanent's copiable values (CR 702.112b), so a copy of a renowned
 * creature is not itself renowned.
 *
 * Defaults to [EffectTarget.Self] because renown always renowns its own source; the [target] is
 * parameterized anyway so an outside effect could reuse it.
 *
 * @property target The permanent to give the renowned designation
 */
@SerialName("BecomeRenowned")
@Serializable
data class BecomeRenownedEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String = "${target.description} becomes renowned"
}

/**
 * Target permanent becomes monstrous (CR 701.37b) — the designation half of the monstrosity
 * keyword action. Stamps the engine's `MonstrousComponent`, which monstrosity payoffs read back
 * through `Conditions.SourceIsMonstrous` / `StatePredicate.IsMonstrous`.
 *
 * Sticky and one-way like [BecomeRenownedEffect]: once a permanent becomes monstrous it stays
 * monstrous until it leaves the battlefield. Monstrous is neither an ability nor part of the
 * permanent's copiable values (CR 701.37b), so a copy of a monstrous creature is not monstrous.
 *
 * Authored through `Effects.Monstrosity(n)` rather than called directly; the [target] is
 * parameterized so an outside effect could reuse it.
 *
 * @property target The permanent to give the monstrous designation
 * @property x The "X" of a "monstrosity X" ability (CR 701.37c: the permanent's other abilities
 *   that refer to X use the value of X as it became monstrous). Evaluated as the permanent becomes
 *   monstrous and carried on the becomes-monstrous event, so a "when this becomes monstrous"
 *   trigger reads it as its own [DynamicAmount.XValue] (Hydra Broodmaster: "create X X/X …
 *   tokens"). Null for a fixed "monstrosity N", which defines no X.
 */
@SerialName("BecomeMonstrous")
@Serializable
data class BecomeMonstrousEffect(
    val target: EffectTarget = EffectTarget.Self,
    val x: DynamicAmount? = null
) : Effect {
    override val description: String = "${target.description} becomes monstrous"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newX = x?.applyTextReplacement(replacer)
        return if (newX === x) this else copy(x = newX)
    }
}

/**
 * "You may activate loyalty abilities of [target] [times] times this turn rather than only once"
 * — a one-shot, per-planeswalker relaxation of the once-per-turn loyalty rule (CR 606.3) for the
 * rest of the turn (Kaito, Dancing Shadow). The per-permanent sibling of the controller-wide
 * static [com.wingedsheep.sdk.scripting.LoyaltyActivationPermission] (Oath of Teferi).
 *
 * Not additive: resolving it twice, or alongside Oath of Teferi, still allows [times]
 * activations — the allowance is the largest one granted, not a sum. Activations already made
 * this turn count against it, so a grant after one activation allows exactly one more. The
 * allowance lapses at end of turn and if the permanent leaves the battlefield (it's a new object).
 *
 * @property target The planeswalker whose loyalty abilities may be activated more often
 * @property times The total number of loyalty activations allowed this turn, or the additional
 * uses granted for the resolving ability when [additionalUsesOfThisAbility] is set.
 */
@SerialName("AllowLoyaltyActivationsThisTurn")
@Serializable
data class AllowLoyaltyActivationsThisTurnEffect(
    val target: EffectTarget = EffectTarget.Self,
    val times: Int = 2,
    val additionalUsesOfThisAbility: Boolean = false
) : Effect {
    init {
        require(times >= if (additionalUsesOfThisAbility) 1 else 2)
        require(!additionalUsesOfThisAbility || target == EffectTarget.Self)
    }

    override val description: String = if (additionalUsesOfThisAbility)
        "you may activate this loyalty ability $times more ${if (times == 1) "time" else "times"} this turn"
    else
        "you may activate loyalty abilities of ${target.description} ${timesWord(times)} this turn rather than only once"

    private fun timesWord(n: Int): String = if (n == 2) "twice" else "$n times"
}

/**
 * Make [target] become prepared (Secrets of Strixhaven). The target must be a permanent whose
 * card has the [com.wingedsheep.sdk.model.CardLayout.PREPARE] layout. Becoming prepared creates a
 * copy of its prepare spell in the controller's exile that may be cast (paying that spell's cost);
 * casting that copy unprepares the creature. A creature that is already prepared does not
 * re-prepare. Used by Leech Collector ("Whenever you gain life for the first time each turn, this
 * creature becomes prepared.").
 */
@SerialName("BecomePrepared")
@Serializable
data class BecomePreparedEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String = "${target.description} becomes prepared"
}

/**
 * Make [target] become unprepared (Secrets of Strixhaven) — the inverse of [BecomePreparedEffect].
 * Strips the target's prepared status: removes its `PreparedComponent` and the cast-from-exile
 * permission for its exile prepare-spell copy (the orphaned copy is then swept by the phantom-copy
 * state-based action). A creature that isn't prepared is unaffected. Used by Biblioplex Tomekeeper
 * ("Target creature becomes unprepared.").
 */
@SerialName("Unprepare")
@Serializable
data class UnprepareEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String = "${target.description} becomes unprepared"
}

/**
 * Turn target creature face down.
 * "Turn target creature with a morph ability face down."
 * Used for Backslide and similar effects.
 */
@SerialName("TurnFaceDown")
@Serializable
data class TurnFaceDownEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    /**
     * What the face-down permanent has besides being a 2/2 creature (CR 708.2a): "It's a 2/2 Cyberman
     * artifact creature" (Cyber Conversion). Part of the face-down status, so it ends when the
     * permanent is turned face up, and nothing gets it if it can't be turned face down.
     */
    val characteristics: EntersWithCharacteristics? = null
) : Effect {
    override val description: String = "Turn ${target.description} face down"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCharacteristics = characteristics?.applyTextReplacement(replacer)
        return if (newCharacteristics !== characteristics) copy(characteristics = newCharacteristics) else this
    }
}

/**
 * Turn target face-down creature face up.
 * "Turn target face-down creature an opponent controls face up."
 * Used for Break Open and similar effects.
 */
@SerialName("TurnFaceUp")
@Serializable
data class TurnFaceUpEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String = "Turn ${target.description} face up"
}

/**
 * Reveal a face-down permanent: make the identity of the card under a face-down permanent
 * public (CR 708 — a face-down permanent's hidden card characteristics are shown to all players).
 * This is purely informational — it does not turn the permanent face up and does not change its
 * game state; it emits a reveal so opponents learn what the permanent is.
 *
 * Models "Reveal target face-down permanent" (Hauntwoods Shrieker). Pair with a
 * [com.wingedsheep.sdk.scripting.conditions.TargetIsCreatureCard] gate + an optional
 * [TurnFaceUpEffect] to express "...If it's a creature card, you may turn it face up." If the
 * target is somehow no longer face down by resolution, the reveal is a no-op.
 *
 * @property target The face-down permanent to reveal (default: this effect's first target).
 */
@SerialName("RevealFaceDownPermanent")
@Serializable
data class RevealFaceDownPermanentEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String = "Reveal ${target.description}"
}

/**
 * Attach this equipment to a target creature.
 * Detaches from the currently equipped creature (if any) before attaching to the new one.
 * "Attach to target creature you control."
 *
 * @property target The creature to attach to
 */
@SerialName("AttachEquipment")
@Serializable
data class AttachEquipmentEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String = "Attach this equipment to ${target.description}"
}

/**
 * Attach a targeted Equipment to a targeted creature.
 * Unlike [AttachEquipmentEffect] which uses the source as the equipment,
 * this effect uses two explicit targets — one for the Equipment, one for the creature.
 * Used for Blacksmith's Talent Level 2: "attach target Equipment you control to up to one
 * target creature you control."
 *
 * @property equipmentTarget The Equipment to attach (e.g., ContextTarget(0))
 * @property creatureTarget The creature to attach it to (e.g., ContextTarget(1))
 */
@SerialName("AttachTargetEquipmentToCreature")
@Serializable
data class AttachTargetEquipmentToCreatureEffect(
    val equipmentTarget: EffectTarget = EffectTarget.ContextTarget(0),
    val creatureTarget: EffectTarget = EffectTarget.ContextTarget(1)
) : Effect {
    override val description: String = "Attach ${equipmentTarget.description} to ${creatureTarget.description}"
}

/**
 * Attach an Aura or Equipment that is already on the battlefield to **another** permanent, or
 * a card in [hostZone], that the effect's controller chooses at resolution — the new host is not a
 * target. Models "Attach target
 * Aura attached to a creature to another creature" (Autumn-Tail, Kitsune Sage; Crown of the Ages)
 * and "Attach it to another permanent it can enchant" (Aura Graft).
 *
 * Only hosts the attachment could legally be attached to are offered (CR 701.3a — an Aura's enchant
 * restriction and protection, an Equipment's "creature" requirement), and the permanent it is
 * currently attached to is excluded ("another"). With no such host the effect does nothing and the
 * attachment stays where it is (CR 701.3b). Hexproof and shroud don't matter: the host isn't targeted.
 *
 * With [from] set, the effect moves **every** attachment in that pipeline collection onto **one**
 * chosen host instead of moving [attachment] — "attach all Auras enchanting target permanent to
 * another permanent with the same controller" (Glamer Spinners). The host must be one that *every*
 * attachment could legally be attached to and none is attached to already; with no such host none
 * of them move (the Glamer Spinners ruling), and an empty collection does nothing.
 *
 * With [hostZone] set to another zone the new host is a **card** there, in any player's zone, instead
 * of a permanent — "attach this Aura to another instant card in a graveyard" (Spellweaver Volute).
 * Only an Aura whose enchant ability names cards in that zone can go there (CR 702.5a), and an Aura
 * attached to nothing may be attached too: its old host left as an earlier part of the same effect.
 *
 * @property attachment The Aura or Equipment to move (e.g. the ability's target). Ignored when
 *   [from] is set.
 * @property hostFilter Which objects are eligible new hosts, before the legality check.
 * @property from Pipeline collection of attachments that all move onto the single chosen host, or
 *   null to move only [attachment].
 * @property hostZone The zone the new host is chosen from.
 */
@SerialName("AttachToChosenHost")
@Serializable
data class AttachToChosenHostEffect(
    val attachment: EffectTarget = EffectTarget.ContextTarget(0),
    val hostFilter: GameObjectFilter = GameObjectFilter.Creature,
    val from: String? = null,
    val hostZone: Zone = Zone.BATTLEFIELD,
    /** Choose from these players instead of objects in [hostZone]. Enchant restrictions still apply. */
    val playerHosts: Player? = null,
    /** Choose uniformly among legal hosts other than the current host. */
    val random: Boolean = false,
    /** "To a land" can keep a surviving host. "To another land" excludes it. */
    val allowCurrentHost: Boolean = false
) : Effect {
    /** What the host is, as printed: "creature", "instant card in a graveyard". */
    val hostDescription: String
        get() = if (playerHosts != null) "player"
            else if (hostZone == Zone.BATTLEFIELD) hostFilter.description
            else "${hostFilter.description} card in ${hostZone.displayName}"

    override val description: String =
        if (from != null) "Attach all those attachments to another $hostDescription"
        else if (allowCurrentHost) "Attach ${attachment.description} to a $hostDescription"
        else "Attach ${attachment.description} to another $hostDescription"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newHostFilter = hostFilter.applyTextReplacement(replacer)
        return if (newHostFilter === hostFilter) this else copy(hostFilter = newHostFilter)
    }
}

/**
 * "This Aura loses its enchant ability and gains 'enchant [filter] put onto the battlefield with
 * this Aura.' … attach this Aura to it." — the reanimation-Aura idiom (Animate Dead, Dance of the
 * Dead, Necromancy) whose printed enchant ability ("Enchant creature card in a graveyard") stops
 * being satisfiable the moment the card it enchants is put onto the battlefield.
 *
 * The source Aura's enchant restriction is **replaced** for as long as it stays on the battlefield:
 * from now on it may only enchant the objects in the pipeline collection [from] (the objects this
 * Aura's ability put onto the battlefield) that still match [filter], each identified as the object
 * it is *now* — one that later leaves and returns is a new object it can't enchant (CR 400.7). The
 * Aura is then attached to the first such object it can legally enchant (CR 701.3a; protection from
 * the Aura's color stops it). Nothing to attach to leaves the Aura where it is — still enchanting
 * the card it enchanted, which its new enchant ability no longer allows, so the CR 704.5m
 * state-based action puts it into its owner's graveyard. The replacement is set either way, which is
 * exactly the Animate Dead ruling: an Aura that can't be attached to the returned creature goes to
 * the graveyard.
 *
 * Compose after the move that returns the card: `gather(FromZone(GRAVEYARD, Each,
 * Creature.attachedToBySource()))` → `move(…, ToZone(BATTLEFIELD, You))` → this effect.
 *
 * @property from The pipeline collection holding the objects put onto the battlefield with this Aura.
 * @property filter What the Aura's new enchant ability requires of them ("enchant **creature** put
 *   onto the battlefield with this Aura").
 */
@SerialName("EnchantPutOntoBattlefield")
@Serializable
data class EnchantPutOntoBattlefieldEffect(
    val from: String,
    val filter: GameObjectFilter = GameObjectFilter.Creature,
    /** If true, the Aura keeps its existing enchant ability and may later move to another host. */
    val keepRestriction: Boolean = false,
) : Effect {
    override val description: String = if (keepRestriction) "attach this Aura to that ${filter.description.lowercase()}" else
        "this Aura loses its enchant ability and gains \"enchant ${filter.description.lowercase()} put onto the " +
            "battlefield with this Aura,\" then attach it to that ${filter.description.lowercase()}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * The source permanent turns itself into an Aura and attaches to an object its ability names: "it
 * becomes an Aura with enchant creature. Manifest the top card of your library and attach this
 * enchantment to it." (the Fate Reforged "Form" cycle).
 *
 * "Becomes an Aura" changes only its enchantment types for as long as it stays on the battlefield
 * (layer 4: Aura replaces any other enchantment type, CR 205.1a; its card types, other subtypes,
 * name and colors are untouched), and its whole enchant ability becomes [enchant]. It keeps its
 * other abilities, so a printed "Enchanted creature has …" static starts applying once it is
 * attached. It is then attached to [attachTo] if it can legally enchant that object (its new
 * enchant ability, protection from it, "can't be enchanted" — CR 701.3a); the attachment isn't
 * targeted. With nothing to attach to (an empty library manifested nothing) it doesn't move
 * (CR 701.3b): it stays an unattached Aura and the CR 704.5m state-based action puts it into its
 * owner's graveyard, as the Form rulings say — as it does an animated one, a creature Aura (CR
 * 303.4d). A no-op when the source has left the battlefield, even if it came back as a new object
 * (the rest of the ability — the manifest — still happens).
 *
 * Neither neighbour takes the axis: [EnchantPutOntoBattlefieldEffect] rebinds a source that is
 * already an Aura to the particular objects its ability returned, and [PutOntoBattlefieldAsAuraEffect]
 * moves a card from another zone onto the battlefield as an Aura that (by default) loses its other
 * abilities. This one changes a permanent already on the battlefield, abilities intact.
 *
 * Compose after the step that makes the host: `Patterns.Library.manifest() then
 * Effects.BecomeAura(GameObjectFilter.Creature, EffectTarget.PipelineTarget("manifested"))`.
 *
 * @property enchant The Aura's new enchant ability ("enchant **creature**").
 * @property attachTo The object to attach it to — a pipeline object the ability just made, or a target.
 */
@SerialName("BecomeAura")
@Serializable
data class BecomeAuraEffect(
    val enchant: GameObjectFilter,
    val attachTo: EffectTarget? = null,
    /** A reversible change to an Aura enchantment, losing the ability that made the change. */
    val endCost: com.wingedsheep.sdk.core.ManaCost? = null
) : Effect {
    override val description: String = buildString {
        val host = enchant.description.lowercase()
        append("It becomes an Aura with enchant $host")
        if (attachTo == null) return@buildString
        append(". Attach it to ")
        // A pipeline object is the one the same ability just made ("that creature"), not a target.
        append(if (attachTo is EffectTarget.PipelineTarget) "that $host" else attachTo.description)
        if (endCost != null) append(". You may pay $endCost to end this effect")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newEnchant = enchant.applyTextReplacement(replacer)
        return if (newEnchant != enchant) copy(enchant = newEnchant) else this
    }
}

/**
 * Unattach an Aura/Equipment from its host without moving it to another zone (CR 701.3d). Removes
 * the [target] attachment's `AttachedToComponent` and drops it from the host's attachment list; a
 * no-op if [target] isn't currently attached to anything. The inverse of [AttachEquipmentEffect] /
 * [AttachTargetEquipmentToCreatureEffect] — used for "unattach it" riders such as Stolen Uniform's
 * reflexive "when you lose control of that Equipment, … unattach it".
 *
 * @property target The attachment to unattach (e.g. [EffectTarget.TriggeringEntity] for "that
 *   Equipment" inside a delayed trigger, or [EffectTarget.Self] when a permanent unattaches itself).
 */
@SerialName("UnattachEquipment")
@Serializable
data class UnattachEquipmentEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String = "Unattach ${target.description}"
}

/**
 * Put a targeted Aura or Equipment card onto the battlefield **attached to a permanent chosen
 * at resolution** — by the effect's controller unless [chooser] names someone else. The card is the [target] (e.g. a targeted
 * Aura/Equipment in a graveyard); the host is chosen as the effect resolves and is therefore
 * NOT a target — only the host filter constrains it ([hostFilter], default "a creature you
 * control"). Models "Return target Aura or Equipment card from your graveyard to the
 * battlefield attached to a creature you control" (One Last Job, Brass Squire-shaped attaches).
 *
 * Unlike the [com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect] aura host choice
 * (Rule 303.4f), which moves a whole pipeline collection at once and is Aura-only (its
 * `auraHostFilter` narrows each Aura's host — Storm Herald), this effect moves one targeted
 * card and works for both Auras and Equipment. Per the One Last
 * Job ruling, the Aura/Equipment must be legally attachable to the chosen host:
 *  - If a legal host exists, the controller chooses one and the card enters attached to it.
 *  - If no legal host exists, an Equipment enters the battlefield unattached, while an Aura
 *    can't enter (it stays in its current zone — Rule 303.4g).
 *
 * @property target The Aura or Equipment card to put onto the battlefield (e.g. a graveyard target).
 * @property hostFilter Which permanents are eligible hosts (default: a creature you control),
 *   read with "you" as the effect's controller.
 * @property chooser Who picks the host. The card still enters under the effect controller's
 *   control whoever picks — Takklemaggot: "that creature's controller chooses a creature …
 *   return this card to the battlefield under your control attached to that creature"
 *   ([Chooser.ControllerOfTriggeringEntity]).
 */
@SerialName("PutOntoBattlefieldAttachedToChosen")
@Serializable
data class PutOntoBattlefieldAttachedToChosenEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val hostFilter: GameObjectFilter = GameObjectFilter.Creature.youControl(),
    val chooser: Chooser = Chooser.Controller,
) : Effect {
    override val description: String =
        "Put ${target.description} onto the battlefield attached to ${hostFilter.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newHostFilter = hostFilter.applyTextReplacement(replacer)
        return if (newHostFilter === hostFilter) this else copy(hostFilter = newHostFilter)
    }
}

/**
 * Mark a permanent so that if it would leave the battlefield, it is exiled instead.
 * Used by Kheru Lich Lord, Whip of Erebos, Sneak Attack, and similar reanimation effects.
 *
 * @property target The permanent to mark
 */
@SerialName("GrantExileOnLeave")
@Serializable
data class GrantExileOnLeaveEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String =
        "If ${target.description} would leave the battlefield, exile it instead of putting it anywhere else"
}

// =============================================================================
// Ability Resolution Tracking
// =============================================================================

/**
 * Increments the ability resolution count on the source permanent.
 * Used for cards that track "the Nth time this ability has resolved this turn"
 * (e.g., Harvestrite Host).
 */
@SerialName("IncrementAbilityResolutionCount")
@Serializable
data object IncrementAbilityResolutionCountEffect : Effect {
    override val description: String = "Track ability resolution"
}

/**
 * Stamps the source permanent as having returned via its Enduring ability (Duskmourn Glimmer
 * cycle). Composed after a return-to-battlefield move so the card's
 * [com.wingedsheep.sdk.scripting.ConditionalStaticAbility] (gated on
 * [com.wingedsheep.sdk.scripting.conditions.SourceReturnedAsEnchantment]) makes the returned
 * permanent an enchantment with no other card types or subtypes. No-op if the source is no
 * longer on the battlefield.
 */
@SerialName("MarkEnduringReturn")
@Serializable
data object MarkEnduringReturnEffect : Effect {
    override val description: String = "It's an enchantment. It's not a creature."
}

/**
 * Records the card most recently selected from the source's linked-exile pile as its "last chosen
 * card", stamping a `ChosenLinkedExileComponent` on the source. Reads the *first* entry of the
 * pipeline collection named [from] (populated by a preceding
 * [com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect]) and remembers that entity id.
 *
 * Backs the choose-from-your-exile step of Koh, the Face Stealer ("Pay 1 life: Choose a creature
 * card exiled with Koh"): a later [com.wingedsheep.sdk.scripting.HasAbilitiesOfChosenLinkedExiledCard]
 * static ability reads that stamp to grant the source the chosen card's activated and triggered
 * abilities. No-op if the source has left the battlefield or the collection is empty.
 *
 * @property from Name of the pipeline collection holding the selected card (its first element is used).
 */
@SerialName("RecordChosenLinkedExile")
@Serializable
data class RecordChosenLinkedExileEffect(
    val from: String,
) : Effect {
    override val description: String = "Note the chosen card"
}

/**
 * Records the cards in the pipeline collection [from] in [permanent]'s linked-exile pile
 * (its `LinkedExileComponent`), so that permanent's own abilities can later name them as "the
 * cards exiled with it" — `CardSource.FromLinkedExile` from a leaves-the-battlefield trigger.
 * Only cards still in exile are linked; nothing moves.
 *
 * Every other linker (`MoveCollection(linkToSource = true)`, `ExileLinkedToSource`, an exile cost
 * with `linkToSource`) files the cards under the *resolving ability's* source. This one is for
 * a pile that belongs to another object: Mechtitan Core exiles itself and four other permanents
 * as a cost, and the Mechtitan token it creates returns those four when *it* leaves —
 * `PipelineTarget(CREATED_TOKENS)` as [permanent], `CardSource.ExiledAsCost` as [from].
 *
 * No-op when [permanent] isn't on the battlefield (the token was never created).
 *
 * @property from Name of the pipeline collection holding the exiled cards.
 * @property permanent The permanent whose linked-exile pile the cards join.
 */
@SerialName("LinkCollectionToPermanent")
@Serializable
data class LinkCollectionToPermanentEffect(
    val from: String,
    val permanent: EffectTarget,
) : Effect {
    override val description: String = "Those cards are exiled with ${permanent.description}"
}

// =============================================================================
// Explore
// =============================================================================

/**
 * Target creature explores.
 *
 * "Reveal the top card of your library. If it's a land card, put it into your hand.
 * Otherwise, put a +1/+1 counter on this creature, then put the card back on top of
 * your library or put it into your graveyard."
 *
 * The exploring player is the controller of the effect (the Map token's controller).
 * The exploring creature is [target].
 *
 * @property target The creature that is exploring.
 */
@SerialName("Explore")
@Serializable
data class ExploreEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    /**
     * Recursion guard for explore-replacement effects
     * ([com.wingedsheep.sdk.scripting.ModifyKeywordAction] over an `ExploredEvent`, CR 614). When a
     * matching replacement is on the battlefield, `ExploreEffectExecutor` re-issues the explore as
     * `Composite(prefixEffect, ExploreEffect(target, replacementsApplied = true))`; the flag on
     * the inner explore stops the same replacement from applying a second time. Defaults to
     * `false` (with `encodeDefaults = false`, no existing explore card's snapshot churns).
     */
    val replacementsApplied: Boolean = false
) : Effect {
    override val description: String = "${target.description} explores"
}

/**
 * Tail marker that emits the "a permanent explored" event (CR 701.44), mirroring
 * [EmitSurveiledEventEffect]. Deferred to the very end of the explore so the event lands in a
 * *completed* resolution batch — the nonland branch of an explore pauses for the top/graveyard
 * choice, and a game event emitted in that paused batch does not reliably fire watcher triggers.
 * The land and empty-library branches emit the event inline (they don't pause), so this marker is
 * appended only to the nonland branch's post-decision effects.
 *
 * @property target The permanent that explored (the trigger's subject).
 * @property revealedCardWasLand `true` land / `false` nonland / `null` no reveal (empty library).
 */
@SerialName("EmitExploredEvent")
@Serializable
data class EmitExploredEventEffect(
    val target: EffectTarget = EffectTarget.Self,
    val revealedCardWasLand: Boolean? = null
) : Effect {
    override val description: String = "${target.description} explored"
}

/**
 * Pair the creature(s) in the [from] collection with this effect's source — the resolution half of
 * soulbond (CR 702.95a). Both halves gain a `PairedComponent` pointing at each other, and a
 * `CreaturesPairedEvent` is emitted so watchers and animations can react.
 *
 * The collection is normally a one-element selection: either the player's pick among unpaired
 * creatures they control (soulbond's first ability) or the creature that just entered (its second).
 * An empty collection is a legal no-op — that is how both "you may" declines and "there was nobody
 * to pair with" land here.
 *
 * CR 702.95c is enforced at execution: if either half is no longer a creature, no longer on the
 * battlefield, or no longer controlled by the ability's controller, *neither* becomes paired.
 * CR 702.95d likewise — an already-paired half is skipped rather than stealing a partner.
 *
 * @property from Collection slot holding the candidate partner (see `PipelineBuilder.pairWithSource`).
 */
@SerialName("PairWithSource")
@Serializable
data class PairWithSourceEffect(
    val from: String
) : Effect {
    override val description: String = "pair this creature with the chosen creature"
}
