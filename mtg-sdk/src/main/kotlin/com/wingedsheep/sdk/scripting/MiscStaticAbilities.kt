package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.effects.ManaSpentAsAnyColor
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.util.numberToWord
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Changes the value a creature contributes when it is tapped to crew a Vehicle or saddle a Mount.
 *
 * This does not change the creature's power or toughness. It only changes the number used while
 * paying a crew or saddle cost. [characteristic] is read from projected state, so counters and
 * continuous effects are reflected before [modifier] is applied.
 *
 * A Pilot that "saddles Mounts and crews Vehicles as though its power were 2 greater" uses
 * `CrewSaddleContribution(modifier = 2)`. A creature that uses its toughness rather than its power
 * uses `CrewSaddleContribution(characteristic = CrewSaddleCharacteristic.TOUGHNESS)`.
 *
 * [costs] names which of the two costs the ability changes. A creature that only "crews Vehicles as
 * though its power were 2 greater" (Giant Ox, Hotshot Mechanic) uses
 * `CrewSaddleContribution(modifier = 2, costs = setOf(CrewSaddleCost.CREW))` and contributes its
 * plain power when saddling.
 */
@SerialName("CrewSaddleContribution")
@Serializable
data class CrewSaddleContribution(
    val characteristic: CrewSaddleCharacteristic = CrewSaddleCharacteristic.POWER,
    val modifier: Int = 0,
    val costs: Set<CrewSaddleCost> = setOf(CrewSaddleCost.CREW, CrewSaddleCost.SADDLE),
    val multiplier: Int = 1
) : StaticAbility {
    override val description: String
        get() {
            val verbs = when (costs) {
                setOf(CrewSaddleCost.CREW) -> "crews Vehicles"
                setOf(CrewSaddleCost.CREW, CrewSaddleCost.STATION) -> "stations Spacecraft and crews Vehicles"
                setOf(CrewSaddleCost.SADDLE) -> "saddles Mounts"
                else -> "saddles Mounts and crews Vehicles"
            }
            return when {
                multiplier != 1 -> {
                    val stat = characteristic.name.lowercase()
                    val scaled = when (multiplier) {
                        2 -> "doubled"
                        3 -> "tripled"
                        else -> "multiplied by $multiplier"
                    }
                    val using = if (characteristic == CrewSaddleCharacteristic.POWER) "as though its power were $scaled"
                    else "using its $stat $scaled"
                    "This creature $verbs $using" + if (modifier == 0) "" else " with a ${modifier.signed()} modifier"
                }
                characteristic == CrewSaddleCharacteristic.TOUGHNESS && modifier == 0 ->
                    "This creature $verbs using its toughness rather than its power"
                characteristic == CrewSaddleCharacteristic.POWER && modifier > 0 ->
                    "This creature $verbs as though its power were $modifier greater"
                else ->
                    "This creature's contribution when it $verbs uses its ${characteristic.name.lowercase()} with a ${modifier.signed()} modifier"
            }
        }

    private fun Int.signed(): String = if (this >= 0) "+$this" else toString()
}

@Serializable
enum class CrewSaddleCharacteristic {
    POWER,
    TOUGHNESS
}

/** The tap-creatures costs a [CrewSaddleContribution] can change: Crew (CR 702.122) and Saddle (CR 702.171). */
@Serializable
enum class CrewSaddleCost {
    CREW,
    SADDLE,
    STATION
}

/**
 * You may remove a [counterType] counter from a [filter] you control rather than pay this Vehicle's
 * crew cost (Heart of Kiran: a loyalty counter from a planeswalker).
 *
 * An alternative cost for the Vehicle's own crew abilities (CR 118.9, applied to activated abilities
 * by CR 602.2b; crew is CR 702.122a): the crew ability is still the one activated — it goes on the
 * stack, the Vehicle becomes crewed when it resolves, and "activate only once each turn" and
 * activation prohibitions still apply — but the counter is removed in place of tapping creatures,
 * so no creature crews it. Removing the counter is not activating a
 * loyalty ability, so a planeswalker that already activated one this turn can still pay it.
 * Mana added to the activation by a cost-modifying static is still charged.
 *
 * The cost removes one [counterType] counter from a single permanent you control matching
 * [filter] — the only shape printed so far. Each eligible permanent is offered as its own crew
 * action, so the payer names which one pays.
 */
@SerialName("AlternativeCrewCost")
@Serializable
data class AlternativeCrewCost(
    val counterType: CounterType,
    val filter: GameObjectFilter
) : StaticAbility {
    /** The cost as a counter-removal atom, so the engine pays it through the shared payment path. */
    val cost: CostAtom.RemoveCounters
        get() = CostAtom.RemoveCounters(counterType, DynamicAmount.Fixed(1), filter)

    override val description: String
        get() = "You may ${cost.description} rather than pay this Vehicle's crew cost"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * You control enchanted permanent.
 * Used for Auras like Annex that steal control of the enchanted permanent.
 */
@SerialName("ControlEnchantedPermanent")
@Serializable
data object ControlEnchantedPermanent : StaticAbility {
    override val description: String = "You control enchanted permanent"
}

/** A layer-two effect whose controller changes as the designation changes holders. */
@Serializable
@SerialName("DesignationControlsEnchantedPermanent")
data class DesignationControlsEnchantedPermanent(
    val designation: com.wingedsheep.sdk.core.PlayerDesignation
) : StaticAbility {
    override val description: String = "${designation.noun.replaceFirstChar { it.uppercase() }} controls enchanted permanent"
}

/**
 * A static ability that only applies when a condition is met.
 * Used for cards like Karakyk Guardian: "hexproof if it hasn't dealt damage yet"
 *
 * The engine checks the condition during state projection and only applies
 * the underlying ability's effect when the condition is true.
 *
 * A [ModifySpellCost] is rejected: costs are priced from the modifiers themselves, so one in here
 * would never apply. It carries its own condition — [ModifySpellCost.onlyIf].
 *
 * @property ability The underlying static ability to apply when condition is met
 * @property condition The condition that must be true for the ability to apply
 */
@SerialName("ConditionalStaticAbility")
@Serializable
data class ConditionalStaticAbility(
    val ability: StaticAbility,
    val condition: Condition
) : StaticAbility {
    init {
        require(ability !is ModifySpellCost) {
            "A ModifySpellCost inside a ConditionalStaticAbility never applies; use ModifySpellCost.onlyIf(condition)"
        }
    }

    override val description: String = "${ability.description} ${condition.description}"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newAbility = ability.applyTextReplacement(replacer)
        val newCondition = condition.applyTextReplacement(replacer)
        return if (newAbility !== ability || newCondition !== condition) copy(ability = newAbility, condition = newCondition) else this
    }
}

/**
 * A static ability that functions from a zone other than the battlefield — "As long as this card
 * is in your graveyard, …" (CR 113.6b: an ability that states which zones it functions in
 * functions only from those zones). Anger: "As long as Anger is in your graveyard and you control
 * a Mountain, creatures you control have haste" is a [GrantKeyword] behind a
 * [ConditionalStaticAbility] ("you control a Mountain"), scoped here to `{GRAVEYARD}`.
 *
 * The static-ability twin of [TriggeredAbility.activeZones] and [ReplacementEffect.activeZones],
 * and read the same way: the *scanner* filters by it. Declaring `{GRAVEYARD}` switches the
 * ability **on** in its owner's graveyard and **off** on the battlefield — a cast Anger grants
 * nothing until it dies, which is what the card says.
 *
 * "You" for the wrapped ability is the card's **owner**: a card in a graveyard has no controller,
 * and CR 108.4a / 109.5 read "you" on such an object as its owner. So "creatures you control"
 * and "you control a Mountain" both resolve against whoever owns the graveyard the card sits in.
 *
 * Why a wrapper and not a field: [ReplacementEffect.activeZones] is a per-subtype field because
 * there are a few dozen replacement types; there are hundreds of [StaticAbility] leaves, and the
 * zone is orthogonal to every one of them — the same reason [ConditionalStaticAbility] wraps
 * rather than adding a `condition` to each leaf. The two closest types are
 * [ConditionalStaticAbility] (a condition can gate an ability that is *already* functioning, but
 * cannot switch one on outside the battlefield — the projector never looks there) and
 * [TriggeredAbility.activeZones] (the same axis, on triggers). Write it through
 * `staticAbility { activeZones = setOf(Zone.GRAVEYARD) }`.
 *
 * **Command zone (eminence).** The Ur-Dragon's "As long as The Ur-Dragon is in the command zone
 * or on the battlefield, other Dragon spells you cast cost {1} less to cast" is
 * `staticAbility { activeZones = setOf(Zone.BATTLEFIELD, Zone.COMMAND) }`: the builder emits the
 * bare ability for the battlefield plus this wrapper over `{COMMAND}`, so the battlefield half
 * stays an ordinary static every battlefield scanner already reads. In the command zone "you" is
 * again the card's owner.
 *
 * **Scope.** Only [SUPPORTED_ZONES] are accepted — the zones the engine scans for these
 * abilities — and only two kinds of wrapped ability function from them: abilities that project
 * through the layer system (keyword grants, stat changes, …), read by the state projector, and
 * spell-cost modifiers ([ModifySpellCost]), read by the cost calculator. A conspiracy in the command
 * zone may also carry [PlayersCantCastSpells] and [SpendAnyManaTypeForSpells]. The engine refuses any
 * other wrapped ability rather than letting it sit inert. Widen the readers and this list
 * together when a card needs it.
 *
 * @property ability The static ability that functions while the card is in one of [activeZones].
 * @property activeZones The zones it functions from; never the battlefield (a static that also
 *   functions on the battlefield is written as the bare ability alongside this wrapper).
 */
@SerialName("ZoneScopedStaticAbility")
@Serializable
data class ZoneScopedStaticAbility(
    val ability: StaticAbility,
    val activeZones: Set<Zone>
) : StaticAbility {
    init {
        require(activeZones.isNotEmpty() && SUPPORTED_ZONES.containsAll(activeZones)) {
            "ZoneScopedStaticAbility.activeZones must be a non-empty subset of $SUPPORTED_ZONES, was $activeZones"
        }
        require(Zone.STACK !in activeZones || ability is ModifySpellCost || ability is GrantActivatedAbility) {
            "Only spell cost modifiers and activated ability grants are read from spells on the stack"
        }
    }

    override val description: String
        get() = "As long as this card is in ${activeZones.joinToString(" or ") { if (it == Zone.GRAVEYARD) "your graveyard" else it.displayName }}, ${ability.description}"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newAbility = ability.applyTextReplacement(replacer)
        return if (newAbility !== ability) copy(ability = newAbility) else this
    }

    companion object {
        /** Per-player zones. The stack is shared and has a separate spell reader. */
        val PLAYER_ZONES: Set<Zone> = setOf(Zone.GRAVEYARD, Zone.COMMAND)
        val SUPPORTED_ZONES: Set<Zone> = PLAYER_ZONES + Zone.STACK
    }
}

/**
 * A single static ability whose one continuous effect spans multiple Rule 613 layers, expressed
 * as a bundle of component static abilities that share one identity (CR 613.6).
 *
 * Per CR 613.6, when an effect applies in several layers/sublayers, the set of objects it affects
 * is locked in as it *first* starts to apply and reused in every later applicable layer — and the
 * effect keeps being applied even if the ability generating it is removed partway through the
 * layer sequence. Authoring such an effect as separate `staticAbility { }` blocks makes the engine
 * treat each layer as an independent effect: it re-resolves its own affected set per layer (so the
 * set can drift between layers) and drops the later-layer parts if the source loses the ability in
 * Layer 6. Bundling the parts here tags them as one grouped effect, so the engine locks the
 * affected set once at the first layer and keeps applying every layer to that same set. Parts with
 * different filters each keep their own set ("this creature gets +2/+2 and creatures you control
 * have vigilance").
 *
 * Used for Bello, Bard of the Brambles: "each ... permanent ... is a 4/4 Elemental creature in
 * addition to its other types and has indestructible [and] haste" — one printed ability touching
 * Layer 4 (type/subtype), Layer 6 (keywords), and Layer 7b (base P/T).
 *
 * The component abilities are the ordinary grant primitives (GrantCardType, GrantSubtype,
 * SetBasePowerToughnessStatic, GrantKeyword, ...), each carrying the shared filter. Only abilities
 * projected through the layer system belong here; abilities handled by other subsystems (e.g.
 * GrantTriggeredAbility, read by TriggerDetector) are not layer effects and stay in their own
 * top-level block. Wrap the whole bundle in a `ConditionalStaticAbility` (or set a `condition` on
 * the `staticAbility { }` block) to gate every layer on the same condition.
 *
 * @property abilities The component static abilities forming this one multi-layer ability.
 */
@SerialName("CompositeStaticAbility")
@Serializable
data class CompositeStaticAbility(
    val abilities: List<StaticAbility>
) : StaticAbility {
    override val description: String = abilities.joinToString("; ") { it.description }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newAbilities = abilities.applyTextReplacement(replacer)
        return if (newAbilities != abilities) copy(abilities = newAbilities) else this
    }
}

/**
 * Whenever enchanted land is tapped for mana, its controller adds additional mana.
 * Used for auras like Elvish Guidance: "Whenever enchanted land is tapped for mana,
 * its controller adds an additional {G} for each Elf on the battlefield."
 *
 * This is a triggered mana ability that resolves immediately (doesn't use the stack).
 * The engine checks for this ability after a mana ability on the enchanted land resolves.
 *
 * @property color The color of additional mana to produce. When `null`, the color is
 *   read from the aura's `CastChoicesComponent` at resolution (e.g., Shimmerwilds Growth).
 *   If the source has no chosen color, no mana is added (per Oracle ruling). Ignored when
 *   [anyColor] is true.
 * @property amount How much additional mana to produce (evaluated dynamically)
 * @property anyColor When true, each unit of the bonus is mana of any color the controller
 *   chooses (a real choice made each time the land is tapped, unit by unit) rather than a
 *   fixed/aura-chosen color — so an [amount] above one is "in any combination of colors".
 *   Used by Fertile Ground ("adds an additional one mana of any color") and Market Festival
 *   ("an additional two mana in any combination of colors"). On a manual tap the controller is
 *   prompted for each unit's color; when auto-tapping for a cost the solver treats every unit
 *   as flexible and supplies whatever colors the cost needs.
 *
 * The aura is the source of the bonus mana (CR 106.3): a snow aura's bonus is snow mana and pays
 * `{S}` (Glittering Frost), whatever the land is.
 */
@SerialName("AdditionalManaOnTap")
@Serializable
data class AdditionalManaOnTap(
    val color: Color? = null,
    val amount: DynamicAmount,
    val anyColor: Boolean = false
) : StaticAbility {
    override val description: String =
        if (anyColor) {
            val fixed = (amount as? DynamicAmount.Fixed)?.amount
            val words = listOf("zero", "one", "two", "three", "four", "five")
            if (fixed == 1) "Whenever enchanted land is tapped for mana, its controller adds an additional one mana of any color"
            else if (fixed != null && fixed in words.indices) "Whenever enchanted land is tapped for mana, its controller adds an additional ${words[fixed]} mana in any combination of colors"
            else "Whenever enchanted land is tapped for mana, its controller adds additional mana in any combination of colors"
        }
        else "Whenever enchanted land is tapped for mana, its controller adds additional mana"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount !== amount) copy(amount = newAmount) else this
    }
}

/**
 * Replaces the mana produced by the enchanted land's own mana abilities with mana
 * of a specific color. The land still taps normally, but whatever color(s) it would
 * produce are swapped for [color] instead.
 *
 * When [color] is `null`, the replacement color is read from the aura's own
 * `CastChoicesComponent` (set via `EntersWithChoice(ChoiceType.COLOR)`) at resolution
 * time. If no color is chosen, no replacement happens and the land produces as normal.
 *
 * This is how Shimmerwilds Growth realises "Enchanted land is the chosen color":
 * a Mountain enchanted with Shimmerwilds Growth (Blue chosen) produces `{U}` when
 * tapped, not `{R}`. Combines naturally with [AdditionalManaOnTap] to stack bonuses
 * in the same color (e.g., `{U}` base + `{U}` bonus = `{U}{U}`).
 *
 * Applies to the source's *own* intrinsic mana abilities only — not to mana produced
 * by any other source.
 */
@SerialName("OverrideEnchantedLandManaColor")
@Serializable
data class OverrideEnchantedLandManaColor(
    val color: Color? = null
) : StaticAbility {
    override val description: String =
        if (color == null) "Enchanted land produces mana of the chosen color instead of its normal output"
        else "Enchanted land produces ${color.name.lowercase()} mana instead of its normal output"
}

/**
 * Whenever a permanent matching [sourceFilter] is tapped for mana, the tapping
 * player (or its controller, see [recipient]) adds [amount] additional mana to their pool.
 *
 * Unifies the "Mana Flare on a filter" and "Badgermole Cub on creature taps" shapes:
 *
 * - **Lavaleaper** ("Whenever a player taps a basic land for mana, that player adds
 *   one mana of any type that land produced") →
 *   `AdditionalManaOnSourceTap(sourceFilter = GameObjectFilter.BasicLand, color = null)`.
 *   `color = null` means **mirror the produced color** — the bonus matches whatever
 *   color the source produced.
 *
 * - **Badgermole Cub** ("Whenever you tap a creature for mana, add an additional {G}") →
 *   `AdditionalManaOnSourceTap(sourceFilter = GameObjectFilter.Creature.youControl(),
 *   color = Color.GREEN)`. The "you tap" wording is captured by the filter's controller
 *   predicate: the source must be controlled by the static-ability controller, and since
 *   only that controller can activate the source's mana ability (mana-ability rules), the
 *   trigger only fires when "you" tap a matching creature.
 *
 * - **Ultima, Origin of Oblivion** ("Whenever you tap a land for {C}, add an additional {C}") →
 *   `AdditionalManaOnSourceTap(sourceFilter = GameObjectFilter.Land.youControl(), color = null,
 *   whenProducing = TappedForManaType.COLORLESS)`. The [whenProducing] gate restricts the trigger
 *   to taps that produced colorless mana, and the mirror form (`color = null`) then mirrors that
 *   {C} back — so a Forest tapped for {G} does NOT fire it, only a {C} tap does.
 *
 * Triggered mana ability — resolves immediately without using the stack (Rule 605.1).
 * Filter matching uses projected state, so animated creature-lands count as creatures
 * and typeshifted lands count under their projected types. The filter's controller
 * predicate is evaluated against the static-ability source's projected controller (i.e.
 * `youControl` means "controlled by you, the controller of this static").
 *
 * @property sourceFilter Which permanents, when tapped for mana, trigger this bonus.
 *   Use `.youControl()` for the "Whenever you tap..." wording.
 * @property color The bonus mana color. `null` means mirror the color the source produced
 *   (used by Lavaleaper). When set, the bonus is always that color regardless of the source.
 * @property amount How many additional mana per tap (default 1).
 * @property rider An optional non-mana side effect resolved inline right after the bonus mana
 *   is added, controlled by the tapping player (so `EffectTarget.Controller` is the tapper and
 *   `EffectTarget.Self` is this static's source). Used by Overabundance ("…and this enchantment
 *   deals 1 damage to the player"). Like the bonus mana itself this is a triggered mana ability
 *   that resolves immediately without the stack, so the rider must not require targeting input.
 *   The rider runs however the source was tapped for mana, manually or to pay a cost.
 * @property whenProducing Restricts which produced-mana types cause the bonus to fire (default
 *   [TappedForManaType.ANY] — the historical behavior). [TappedForManaType.COLORLESS] models
 *   "tap a land for {C}" (Ultima); [TappedForManaType.COLORED] models "tap … for colored mana".
 */
@SerialName("AdditionalManaOnSourceTap")
@Serializable
data class AdditionalManaOnSourceTap(
    val sourceFilter: GameObjectFilter,
    val color: Color? = null,
    val amount: DynamicAmount = DynamicAmount.Fixed(1),
    val rider: Effect? = null,
    val whenProducing: TappedForManaType = TappedForManaType.ANY,
    /** "That player **may** add …": they add all of [amount] or none. Needs a fixed [color]. */
    val optional: Boolean = false,
    /** What the added mana may be spent on (Snowfall: only cumulative upkeep costs). Needs [optional]. */
    val restriction: com.wingedsheep.sdk.scripting.effects.ManaRestriction? = null,
    /** Who adds the bonus: "that player" / "you" (the tapper) or "its controller". */
    val recipient: BonusManaRecipient = BonusManaRecipient.TAPPING_PLAYER,
    /** "Add an additional one mana of any color": the player adding it picks the color (Regal Behemoth). */
    val anyColor: Boolean = false
) : StaticAbility {
    init {
        require(!anyColor || (color == null && !optional && rider == null)) { "An any-color bonus has no fixed color, option or rider" }
        require(!optional || color != null) { "An optional mana bonus needs a fixed color" }
        require(restriction == null || optional) { "Only an optional mana bonus carries a spending restriction" }
    }

    override val description: String = buildString {
        append("Whenever a ")
        append(sourceFilter.description)
        append(" is tapped for ")
        append(
            when (whenProducing) {
                TappedForManaType.ANY -> "mana"
                TappedForManaType.COLORLESS -> "{C}"
                TappedForManaType.COLORED -> "colored mana"
                TappedForManaType.CHOSEN_COLOR -> "mana of the chosen color"
            }
        )
        append(", ")
        when {
            anyColor -> append(
                (if (recipient == BonusManaRecipient.PERMANENT_CONTROLLER) "its controller adds" else "add") +
                    " an additional ${amount.description} mana of any color."
            )
            optional && color != null -> {
                append(if (recipient == BonusManaRecipient.PERMANENT_CONTROLLER) "its controller" else "that player")
                append(" may add an additional ${amount.description} {${color.symbol}}.")
                restriction?.let { append(" ${it.description}.") }
            }
            recipient == BonusManaRecipient.PERMANENT_CONTROLLER -> append(
                when {
                    color != null -> "its controller adds an additional {${color.symbol}}."
                    whenProducing == TappedForManaType.COLORLESS -> "its controller adds an additional {C}."
                    whenProducing == TappedForManaType.CHOSEN_COLOR ->
                        "its controller adds an additional one mana of that color."
                    else -> "its controller adds one mana of any type that source produced."
                }
            )
            color == null && whenProducing == TappedForManaType.COLORLESS ->
                append("add an additional {C}.")
            color == null && whenProducing == TappedForManaType.CHOSEN_COLOR ->
                append("add an additional one mana of that color.")
            color == null ->
                append("that player adds one mana of any type that source produced.")
            else ->
                append("add an additional {${color.symbol}}.")
        }
        if (rider != null) {
            append(" ")
            append(rider.description)
        }
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = sourceFilter.applyTextReplacement(replacer)
        val newAmount = amount.applyTextReplacement(replacer)
        val newRider = rider?.applyTextReplacement(replacer)
        val newRestriction = restriction?.applyTextReplacement(replacer)
        return if (newFilter !== sourceFilter || newAmount !== amount || newRider !== rider ||
            newRestriction !== restriction)
            copy(sourceFilter = newFilter, amount = newAmount, rider = newRider,
                restriction = newRestriction) else this
    }
}

/**
 * Who adds an [AdditionalManaOnSourceTap] bonus. The two differ only when a player taps a permanent
 * someone else controls (Piracy).
 */
@Serializable
enum class BonusManaRecipient {
    /** "Whenever a player taps … for mana, **that player** adds …", or "whenever **you** tap …". */
    TAPPING_PLAYER,

    /** "Whenever … is tapped for mana, **its controller** adds …" (Gauntlet of Might). */
    PERMANENT_CONTROLLER,
}

/**
 * Restricts which produced-mana type fires an [AdditionalManaOnSourceTap] bonus. Modeled as its
 * own type (rather than a nullable [Color]) because "colorless" is not a [Color], and to keep the
 * three cases explicit at the call site.
 */
@Serializable
enum class TappedForManaType {
    /** Any produced mana fires the bonus (the historical, default behavior). */
    ANY,

    /** Only a tap that produced colorless {C} mana fires the bonus (Ultima: "tap a land for {C}"). */
    COLORLESS,

    /** Only a tap that produced colored mana fires the bonus. */
    COLORED,

    /**
     * Only a tap that produced mana of the color **this static's source chose as it entered**
     * (`EntersWithChoice(ChoiceType.COLOR)`) fires the bonus; with `color = null` the bonus is one
     * mana of that chosen color (Caged Sun: "Whenever a land's ability causes you to add one or
     * more mana of the chosen color, add an additional one mana of that color"). A source with no
     * chosen color never fires. Auto-pay predicts the bonus only for sources that produce the
     * chosen color alone (basics); a multi-color source gets it when tapped manually, where the
     * produced color is known.
     */
    CHOSEN_COLOR,
}

/**
 * Creatures dealt damage by this permanent are doomed for the rest of the turn: they can't be
 * regenerated, and if they would die they are exiled instead. Runesword's two riders, which the
 * printed card states as separate sentences but which key off the same event and name the same
 * creature.
 *
 * This has to be a static consulted **at damage time**, not a triggered ability. A trigger for
 * "whenever this deals damage to a creature" only resolves after state-based actions have already
 * put the dying creature into its graveyard (CR 704.3), so marking it then is too late to change
 * where it went. Both marks are the same floating effects `Effects.CantBeRegenerated` and
 * `Effects.MarkExileOnDeath` place — Carbonize can compose those after its own damage because that
 * all happens in one resolution; combat damage gives no such window.
 *
 * The two clauses are flags on one ability rather than two abilities because they are one printed
 * rider on one card; a future card wanting only half sets only that half.
 */
/**
 * "This Equipment can be attached only to [filter]." — a printed restriction on what the Equipment
 * carrying it may equip (Konda's Banner: "can be attached only to a legendary creature"; Gate Smasher,
 * O-Naginata). It narrows CR 301.5's "an Equipment can be attached to a creature" for this Equipment,
 * so everything that asks whether an Equipment could equip a permanent honours it:
 *
 *  - An equip ability (or any other attach effect) aimed at a creature that doesn't match does
 *    nothing and the Equipment doesn't move (CR 701.3b). The equip ability's *target* is unchanged —
 *    its "target creature you control" is the keyword's own wording (CR 702.6a).
 *  - An Equipment attached to a permanent that stops matching becomes unattached as a state-based
 *    action (CR 704.5n), exactly like one whose host stops being a creature.
 *
 * [filter] is matched against the would-be host on the *projected* state, with the Equipment as the
 * predicate source and its controller as "you". It is a static ability of the Equipment, so a
 * face-down Equipment or one that has lost all abilities imposes no restriction. Read by
 * `AttachmentMover.equipRestrictionAllows`, never through projection.
 */
@SerialName("EquipmentAttachRestriction")
@Serializable
data class EquipmentAttachRestriction(
    val filter: GameObjectFilter
) : StaticAbility {
    override val description: String = "can be attached only to a ${filter.description}"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

@SerialName("CreaturesDamagedBySourceAreDoomed")
@Serializable
data class CreaturesDamagedBySourceAreDoomed(
    val cantBeRegenerated: Boolean = true,
    val exileInsteadOfDying: Boolean = true
) : StaticAbility {
    override val description: String = buildString {
        append("creatures dealt damage by this ")
        val clauses = buildList {
            if (cantBeRegenerated) add("can't be regenerated this turn")
            if (exileInsteadOfDying) add("are exiled instead of dying this turn")
        }
        append(clauses.joinToString(" and "))
    }
}

/**
 * "Lethal damage dealt to [filter] is determined by their power rather than their toughness"
 * (Zilortha, Strength Incarnate) — a rule modification, not an ability the creatures gain.
 *
 * Every place the engine asks whether damage is lethal reads the matching creature's power instead
 * of its toughness: the lethal-damage state-based action (CR 704.5g), lethal damage when assigning
 * trample or multi-blocker combat damage (CR 702.19b), and excess damage (CR 120.4a — Flame Spill,
 * Hell to Pay). A creature with 0 or less power still needs 1 damage marked on it (704.5g destroys
 * only a creature with damage marked); the 0-toughness state-based action (704.5f) is not about
 * damage and is untouched. Deathtouch still makes any damage lethal.
 *
 * Lowered to a projected flag ([GroupFilter] resolved on projected state, so the affected set is
 * live) that a later "loses all abilities" on an affected creature does not remove — only the
 * source losing its abilities or leaving ends it. Read through
 * `ProjectedState.lethalDamageThreshold`. Closest neighbours: [AssignDamageEqualToToughness] swaps
 * power for toughness on the *dealing* side (how much a creature assigns), not the receiving side;
 * [CantBlock] is the same "group gets a rule flag" shape for a different rule.
 */
@SerialName("LethalDamageDeterminedByPower")
@Serializable
data class LethalDamageDeterminedByPower(
    val filter: GroupFilter = GroupFilter.AllCreaturesYouControl
) : StaticAbility {
    override val description: String =
        "Lethal damage dealt to ${filter.description} is determined by their power rather than their toughness"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Lands matching [filter] produce other mana instead of their normal mana — a replacement on the
 * land's mana ability's output (the land still taps as a mana ability). Three shapes:
 *
 * - **Pulse of Llanowar** — "If a basic land you control is tapped for mana, it produces mana of a
 *   color of your choice instead of any other type": `filter = GameObjectFilter.BasicLand.youControl()`,
 *   [produces] null. The controller chooses the colour each time.
 * - **Deep Water** — "it produces {U} instead of any other type": `produces = ManaSymbol.Colored(BLUE)`,
 *   granted for a turn.
 * - **Quarum Trench Gnomes** — "it produces colorless mana instead of white mana":
 *   `produces = ManaSymbol.Colorless, replaces = WHITE`, granted to the targeted land forever.
 *
 * Checked whenever a land's mana ability resolves (manual taps) and honoured by the ManaSolver when
 * auto-tapping for costs, both folding every matching replacement the same way: fixed ones in
 * battlefield order, free-choice ones last (so a land under both Pulse and the Gnomes can still make
 * any colour — the order its controller would pick, since it offers every other order's options).
 * Unlike [OverrideEnchantedLandManaColor] (a per-aura override) this is filter-based.
 * Contamination's one fixed mana "instead of any other type and amount" is [singleMana]; for a cap that
 * keeps a single mana unchanged and applies only to "two or more mana", see [DampLandManaProduction].
 *
 * @property filter Which lands have their produced mana replaced (matched via projected state from
 *   the static controller's perspective, so `youControl()` means "you, the controller of this
 *   static, control the land").
 */
@SerialName("ReplaceLandManaColor")
@Serializable
data class ReplaceLandManaColor(
    val filter: GameObjectFilter,
    /**
     * The mana a matched land produces instead. Null (the default) keeps Pulse of Llanowar's
     * "mana of a color of your choice", which the engine implements by swapping in an
     * add-one-mana-of-any-color ability. [ManaSymbol.Colored] pins a colour — Deep Water's "it
     * produces {U} instead of any other type" — and [ManaSymbol.Colorless] makes it colorless —
     * Quarum Trench Gnomes' "it produces colorless mana instead of white mana". No other symbol
     * names one mana a land could produce.
     */
    val produces: ManaSymbol? = null,
    /**
     * Only mana of this colour is replaced; the land's other output passes through untouched —
     * Quarum Trench Gnomes replaces *white* mana, so a Plains that also taps for {G} still makes {G}.
     * Null (the default) replaces mana of any type ("instead of any other type").
     */
    val replaces: Color? = null,
    /** Replace colored mana only, leaving {C} intact. A grant binds [produces] to the chosen color. */
    val coloredOnly: Boolean = false,
    /** Replace the whole mana event with one mana, even when its color already matches. */
    val singleMana: Boolean = false,
) : StaticAbility {
    init {
        require(!singleMana || (replaces == null && !coloredOnly)) {
            "Replacing the whole amount requires no input color constraint"
        }
        require(produces == null || produces is ManaSymbol.Colored || produces is ManaSymbol.Colorless) {
            "ReplaceLandManaColor.produces must be a colored or the colorless symbol, was $produces"
        }
    }

    override val description: String = buildString {
        // describeObjectForEvent, not filter.description: it renders the article and puts the
        // controller clause *after* the noun ("a land you control"), where the raw filter
        // description would prefix it ("a you control land").
        append("If ${describeObjectForEvent(filter)} is tapped for mana, it produces ")
        append(
            when (produces) {
                null -> when {
                    singleMana -> "one mana of a color of its controller's choice"
                    coloredOnly -> "mana of the chosen color"
                    else -> "mana of a color of its controller's choice"
                }
                is ManaSymbol.Colorless -> "colorless mana"
                else -> produces.toString()
            }
        )
        append(when {
            replaces != null -> " instead of ${replaces.name.lowercase()} mana"
            singleMana -> " instead of any other type and amount"
            coloredOnly -> " instead of any other color"
            else -> " instead of any other type"
        })
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newReplaces = replaces?.let(replacer::replaceColor)
        return if (newFilter !== filter || newReplaces != replaces)
            copy(filter = newFilter, replaces = newReplaces) else this
    }
}

/**
 * Multiplies the mana a permanent matching [sourceFilter] produces when it is **tapped** for mana:
 * "it produces [multiplier] times as much of that mana instead".
 *
 * The multiplicative sibling of [AdditionalManaOnSourceTap], and it shares that ability's filter
 * convention: the filter is evaluated from the *static-ability source's* projected controller, so
 * `.youControl()` reads as "you, the controller of this static, control the tapped permanent".
 * Since only a permanent's controller can activate its mana abilities, that is exactly the
 * "**If you** tap a basic land for mana" wording of **Virtue of Strength**
 * (`MultiplyManaOnSourceTap(GameObjectFilter.BasicLand.youControl(), multiplier = 3)`) and the
 * "**If you** tap a permanent for mana" of **Nyxbloom Ancient** (`GameObjectFilter.Permanent.youControl()`).
 * Every shape of mana the tapped permanent's ability makes is scaled — a conditional ability's
 * resolving branch and "one mana of each color among …" included.
 *
 * Unlike [AdditionalManaOnSourceTap] this is a **replacement effect on the mana ability's own
 * output** (CR 614), not a triggered mana ability, which has three consequences worth stating:
 *
 * - **The `{T}` symbol is required.** Per the Virtue of Strength rulings, you are only "tapping a
 *   permanent for mana" when you activate a mana ability whose cost includes `{T}`. An untapped
 *   mana ability (Ashnod's Altar's "Sacrifice a creature: Add {C}{C}") is untouched.
 * - **Only the ability's own mana scales.** A bonus added by a separate triggered mana ability
 *   (Lavaleaper, Fertile Ground) is a different ability's output and is *not* multiplied — the
 *   rulings call this out explicitly.
 * - **Multiple instances are cumulative and multiplicative.** Two Virtues of Strength make a
 *   basic land produce nine times as much, not six.
 *
 * Read at every point mana production is computed: [MultiplyManaOnSourceTap] scales the resolving
 * mana effect's amount on the manual-tap path (`ActivateAbilityHandler`), the per-tap `manaAmount`
 * the auto-tap solver budgets with (`ManaSolver`, via `ManaStaticsIndex`), and therefore the
 * `ManaAddedEvent` the client renders.
 *
 * @property sourceFilter Which permanents, when tapped for mana, have their output multiplied.
 * @property multiplier How much to multiply the produced mana by (3 for Virtue of Strength).
 */
@SerialName("MultiplyManaOnSourceTap")
@Serializable
data class MultiplyManaOnSourceTap(
    val sourceFilter: GameObjectFilter,
    val multiplier: Int
) : StaticAbility {
    override val description: String =
        // See ReplaceLandManaColor: the describer keeps "you control" a suffix, not a prefix.
        "If you tap ${describeObjectForEvent(sourceFilter)} for mana, it produces $multiplier times as much of that mana instead"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = sourceFilter.applyTextReplacement(replacer)
        return if (newFilter !== sourceFilter) copy(sourceFilter = newFilter) else this
    }
}

/**
 * Play with the top card of your library revealed.
 * You may play lands and cast spells from the top of your library.
 * Used for Future Sight.
 */
@SerialName("PlayFromTopOfLibrary")
@Serializable
data object PlayFromTopOfLibrary : StaticAbility {
    override val description: String =
        "Play with the top card of your library revealed. You may play lands and cast spells from the top of your library."
}

/**
 * You may play cards from the top of your library, and a spell cast this way is cast with an
 * alternative cost — its mana cost waived ([withoutPayingManaCost]) and/or an [additionalCost]
 * substituted. Gwenom, Remorseless grants this until end of turn: "you may play cards from the top
 * of your library. If you cast a spell this way, pay life equal to its mana value rather than pay
 * its mana cost" (`withoutPayingManaCost = true`, `additionalCost = PayLifeEqualToManaValueOfSpell`).
 *
 * The alternative-cost analogue of [PlayFromTopOfLibrary] (which plays for normal costs) — kept a
 * separate type so the plain data object stays identity-checked. When granted durationally (e.g.
 * via [com.wingedsheep.sdk.scripting.effects.GrantStaticAbilityEffect]) the top-of-library read
 * sites scan `grantedStaticAbilities` for it alongside printed statics.
 *
 * @property withoutPayingManaCost When true, the spell's mana cost is waived (paid as {0}).
 * @property additionalCost An additional cost substituted for the mana cost (e.g. pay life equal to
 *   the spell's mana value). Null for none.
 * @property filter Restrict which cards this permission covers; null = all cards (lands + spells).
 * @property libraryOwner Whose library's top card may be played, read relative to the ability's
 *   holder: [EffectTarget.Controller] (the default) is "your library". Xanathar, Guild Kingpin
 *   grants the permission over a target opponent's library ("you may play the top card of their
 *   library"); the grant pins that player to an [EffectTarget.SpecificEntity] as it resolves. The
 *   played card keeps its owner; the holder casts the spell and controls the resulting permanent.
 * @property withAnyManaColor Mana may be spent as though it were mana of any color to cast a spell
 *   this way (CR 609.4b) — Xanathar's rider. Colored pips relax; a `{C}` pip still needs colorless.
 */
@SerialName("PlayFromTopWithAlternativeCost")
@Serializable
data class PlayFromTopWithAlternativeCost(
    val withoutPayingManaCost: Boolean = false,
    val additionalCost: AdditionalCost? = null,
    val filter: GameObjectFilter? = null,
    val libraryOwner: EffectTarget = EffectTarget.Controller,
    val withAnyManaColor: Boolean = false,
) : StaticAbility {
    override val description: String = buildString {
        if (libraryOwner == EffectTarget.Controller) append("You may play cards from the top of your library")
        else append("You may play the top card of ${libraryOwner.description}'s library")
        if (withoutPayingManaCost || additionalCost != null) {
            append("; a spell cast this way")
            if (withoutPayingManaCost) append(" doesn't pay its mana cost")
            if (additionalCost != null) append(" and instead ${additionalCost.description}")
        }
        if (withAnyManaColor) append(", and you may spend mana as though it were mana of any color to cast spells this way")
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter?.applyTextReplacement(replacer)
        val newCost = additionalCost?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newCost !== additionalCost) {
            copy(filter = newFilter, additionalCost = newCost)
        } else this
    }
}

/**
 * You may cast spells matching a filter from the top of your library.
 * Unlike PlayFromTopOfLibrary, this only allows specific spell types (not all spells/lands).
 * Used for Precognition Field (instant and sorcery only).
 *
 * @property filter The filter that spells on top of library must match to be castable
 * @property additionalCost A cost paid in addition to the spell's other costs when it is cast
 *   through this permission — Falco Spara, Pactweaver's "by removing a counter from a creature you
 *   control in addition to paying their other costs". Not owed when another cost-free permission
 *   (Future Sight, a costless grant) also covers the card. Null for none.
 * @property castThisWayRider What a spell cast from the top through this permission gets — Thundermane
 *   Dragon's "If you cast a creature spell this way, it gains haste until end of turn". The rider's
 *   own filter is the printed "a creature spell". Frozen onto the spell as it is cast, so it holds
 *   even if the granting permanent leaves before the spell resolves; a spell that never resolves
 *   carries nothing. Null for none.
 */
@SerialName("CastSpellTypesFromTopOfLibrary")
@Serializable
data class CastSpellTypesFromTopOfLibrary(
    val filter: GameObjectFilter,
    /**
     * Maximum number of times this specific permanent's permission may be used each turn.
     * Null means unlimited. Usage belongs to the granting object, so a permanent that leaves
     * and returns supplies a fresh permission.
     */
    val maxCastsPerTurn: Int? = null,
    val additionalCost: AdditionalCost? = null,
    val castThisWayRider: ManaSpellRider? = null,
    /** Flash timing applies only to casts from the top via this permission. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val asThoughFlash: Boolean = false,
) : StaticAbility {
    init {
        // The engine grants the rider whenever this permission covers the cast and no other route
        // (a card-specific MayPlay, a payment-changing play-from-top grant) takes it over; a limit
        // or extra cost would need the rider tied to the use that is actually charged.
        require(castThisWayRider == null || (maxCastsPerTurn == null && additionalCost == null)) {
            "castThisWayRider is only supported on unlimited, cost-free top-of-library permissions"
        }
    }
    override val description: String = buildString {
        if (maxCastsPerTurn == 1) {
            append("Once each turn, you may cast a ${filter.description} spell from the top of your library")
        } else {
            append("You may cast ${filter.description} spells from the top of your library")
        }
        if (asThoughFlash) append(" as though they had flash")
        if (additionalCost != null) {
            append(" by ${additionalCost.description.replaceFirstChar { it.lowercase() }} in addition to paying their other costs")
        }
        append(".")
        if (castThisWayRider != null) append(" ${castThisWayRider.castThisWayDescription}.")
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newCost = additionalCost?.applyTextReplacement(replacer)
        val newCastThisWayRider = castThisWayRider?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newCost !== additionalCost || newCastThisWayRider !== castThisWayRider)
            copy(filter = newFilter, additionalCost = newCost, castThisWayRider = newCastThisWayRider) else this
    }
}

/**
 * You may look at the top card of a library any time — your own by default.
 * Unlike PlayFromTopOfLibrary, this only reveals the top card privately to the holder,
 * not to all players. Used for Lens of Clarity, Vizier of the Menagerie, etc.
 *
 * @property libraryOwner Whose library's top card the holder may look at, read relative to the
 *   ability's holder: [EffectTarget.Controller] (the default) is "your library"; a granted copy
 *   aimed at another player names them — Xanathar, Guild Kingpin's "you may look at the top card
 *   of their library any time" — and is pinned to a concrete
 *   [EffectTarget.SpecificEntity] when the grant resolves, since the ability's target is gone by
 *   the time the permission is read.
 */
@SerialName("LookAtTopOfLibrary")
@Serializable
data class LookAtTopOfLibrary(
    val libraryOwner: EffectTarget = EffectTarget.Controller,
) : StaticAbility {
    override val description: String =
        if (libraryOwner == EffectTarget.Controller) "You may look at the top card of your library any time."
        else "You may look at the top card of ${libraryOwner.description}'s library any time."
}

/**
 * You may **plot** (CR 718) the top card of your library if it matches [filter], paying a plot
 * cost equal to its mana cost. The card's own printed plot cost, if any, is unaffected — this
 * grants an *additional* way to plot it (CR 718; Fblthp's ruling: "you may plot that card using
 * its own plot cost or the plot cost given to it by Fblthp").
 *
 * Models Fblthp, Lost on the Range: "The top card of your library has plot. The plot cost is
 * equal to its mana cost. You may plot nonland cards from the top of your library." The two
 * clauses combine to a single capability — plot the top card from the library (filtered to
 * nonland, since plotting a land is meaningless) at its mana cost. Pairs with
 * [LookAtTopOfLibrary] so the controller can see the card to decide.
 *
 * Enumerated by the plot legal-action enumerator and resolved by the plot handler, which moves
 * the card from library → exile (instead of hand → exile) and plots it for its owner. Like the
 * Plot keyword this is a sorcery-speed special action; the card cannot be cast the turn it
 * becomes plotted.
 *
 * @property filter Which top-of-library cards are plottable this way (Fblthp: nonland).
 */
@SerialName("PlotFromTopOfLibrary")
@Serializable
data class PlotFromTopOfLibrary(
    val filter: GameObjectFilter = GameObjectFilter.Nonland
) : StaticAbility {
    override val description: String =
        "The top card of your library has plot. The plot cost is equal to its mana cost. " +
            "You may plot ${filter.description} cards from the top of your library."
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Play with the top card of your library revealed (to all players), without granting any
 * permission to play it from there. Used for Goblin Spy.
 *
 * This is the public-reveal half of [PlayFromTopOfLibrary] with the play permission removed:
 * the controller's top card is shown to everyone, but it can only be played once it's drawn.
 * The engine treats it identically to [PlayFromTopOfLibrary] for *visibility* (the
 * ClientStateTransformer reveals the top card to all players), but unlike that ability it does
 * not appear in any cast/play-from-top permission path.
 */
@SerialName("RevealTopOfLibrary")
@Serializable
data object RevealTopOfLibrary : StaticAbility {
    override val description: String =
        "Play with the top card of your library revealed."
}

/**
 * **Every** player plays with the top card of their library revealed (to all players), without
 * granting anyone permission to play it from there. Used for Wizened Snitches.
 *
 * The all-players sibling of [RevealTopOfLibrary]. The distinction is which libraries are opened,
 * not who may look: both reveal publicly, but [RevealTopOfLibrary] opens only the ability's own
 * controller's library, so it can't spell a symmetric "players play with …" — that wording is one
 * effect covering every player's library regardless of who controls the permanent. Like its
 * sibling it is visibility-only, and grants no play-from-top permission.
 */
@SerialName("PlayersRevealTopOfLibrary")
@Serializable
data object PlayersRevealTopOfLibrary : StaticAbility {
    override val description: String =
        "Players play with the top card of their libraries revealed."
}

/**
 * You may play lands and cast spells matching a filter from the top of your library.
 * Unlike PlayFromTopOfLibrary, this restricts which spells can be cast and which lands can be played.
 * Used for Glarb, Calamity's Augur (mana value 4 or greater).
 *
 * @property spellFilter The filter that spells on top of library must match to be castable, or
 *   `null` for **lands only** — "you may play lands from the top of your library" with no spell
 *   permission at all (Ka-Zar of the Savage Land). Passing a land-shaped filter instead behaves the
 *   same, since a land is never cast, but renders a nonsense description ("cast spells matching
 *   land"), and that description is what the UI shows for a granted ability.
 * @property landFilter The filter a land on top of the library must match to be played this way.
 *   Defaults to every land; Isu the Abominable narrows it to snow lands ("you may play snow lands and
 *   cast snow spells from the top of your library"). Evaluated against the card in the library, so
 *   only printed characteristics are seen.
 * @property castThisWayRider What a spell cast from the top through this permission gets — Mikey & Don,
 *   Party Planners' "If you cast a creature spell this way, that creature enters with an additional
 *   +1/+1 counter on it". The same axis as [CastSpellTypesFromTopOfLibrary.castThisWayRider]: frozen
 *   onto the spell as it is cast, and never given to a spell cast from the top by another route.
 */
@SerialName("PlayLandsAndCastFilteredFromTopOfLibrary")
@Serializable
data class PlayLandsAndCastFilteredFromTopOfLibrary(
    val spellFilter: GameObjectFilter?,
    val landFilter: GameObjectFilter = GameObjectFilter.Land,
    val castThisWayRider: ManaSpellRider? = null,
    /** "Once each turn": one land or spell per turn, counted on the granting permanent (The Fourth Doctor). */
    val oncePerTurn: Boolean = false,
) : StaticAbility {
    override val description: String = buildString {
        append(if (oncePerTurn) "Once each turn, you may play " else "You may play ")
        append(if (landFilter == GameObjectFilter.Land) "lands" else "${landFilter.description}s")
        if (spellFilter != null) append(" and cast spells matching ${spellFilter.description}")
        append(" from the top of your library.")
        if (castThisWayRider != null) append(" ${castThisWayRider.castThisWayDescription}.")
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newSpellFilter = spellFilter?.applyTextReplacement(replacer)
        val newLandFilter = landFilter.applyTextReplacement(replacer)
        val newCastThisWayRider = castThisWayRider?.applyTextReplacement(replacer)
        return if (newSpellFilter !== spellFilter || newLandFilter !== landFilter ||
            newCastThisWayRider !== castThisWayRider)
            copy(spellFilter = newSpellFilter, landFilter = newLandFilter,
                castThisWayRider = newCastThisWayRider) else this
    }
}

/**
 * You may look at face-down creatures you don't control any time.
 * Reveals the identity of opponent's face-down creatures to the controller.
 * Used for Lens of Clarity.
 */
@SerialName("LookAtFaceDownCreatures")
@Serializable
data object LookAtFaceDownCreatures : StaticAbility {
    override val description: String =
        "You may look at face-down creatures you don't control any time."
}

/**
 * "You may look at cards exiled with this creature." — whoever controls the source may look at the
 * face-down cards in its linked-exile pile (`LinkedExileComponent`), and once a player has been
 * allowed to look at such a card they keep the look for as long as it stays exiled, even after they
 * lose control of the source or it leaves the battlefield (Bane Alley Broker ruling, 2013-01-24).
 *
 * Distinct from `MoveCollectionEffect.lookableInExile`, a one-shot stamp for the player who exiled
 * the card at move time: this is a static of the permanent, so a player who gains control of it
 * starts looking at its whole pile. Used for Bane Alley Broker.
 */
@SerialName("MayLookAtLinkedExile")
@Serializable
data object MayLookAtLinkedExile : StaticAbility {
    override val description: String = "You may look at cards exiled with this permanent."
}

/**
 * Your opponents play with their hands revealed.
 * Used for Seer's Vision and similar "opponents reveal hands" enchantments.
 *
 * This is a visibility-only static ability, the opponent-facing sibling of
 * [RevealTopOfLibrary]. Each opponent of this ability's controller plays with their
 * hand publicly visible to that controller. It grants no other game effect.
 *
 * The engine treats it purely as a masking concern: the [com.wingedsheep] ClientStateTransformer
 * reveals an opponent's hand to a viewing player who controls a permanent with this
 * ability. No projector/state change is involved.
 */
@SerialName("OpponentsPlayWithHandsRevealed")
@Serializable
data object OpponentsPlayWithHandsRevealed : StaticAbility {
    override val description: String = "Your opponents play with their hands revealed."
}

/**
 * **Every** player plays with their hand revealed (to all players). Used for Revelation.
 *
 * The all-players sibling of [OpponentsPlayWithHandsRevealed], as [PlayersRevealTopOfLibrary] is
 * of [RevealTopOfLibrary]: whoever controls it, every player's hand is visible to every other
 * player — including the controller's own hand, which [OpponentsPlayWithHandsRevealed] never
 * opens. Visibility-only; it grants no other game effect.
 */
@SerialName("PlayersPlayWithHandsRevealed")
@Serializable
data object PlayersPlayWithHandsRevealed : StaticAbility {
    override val description: String = "Players play with their hands revealed."
}

/**
 * The **holder** plays with their hand revealed (to all players) — "that player plays with their
 * hand revealed this turn" (Sen Triplets). Visibility-only; it grants no other game effect.
 *
 * The self-scoped sibling of [OpponentsPlayWithHandsRevealed] (opens every opponent's hand to its
 * controller) and [PlayersPlayWithHandsRevealed] (opens every hand to everyone): neither can name
 * one player's hand, and a resolved effect that reveals a target player's hand for a duration has
 * nothing else to grant. It is granted onto that player — `Effects.GrantStaticAbility(
 * PlayWithHandRevealed, target = thatPlayer)` — whose grant then lasts the effect's duration.
 */
@SerialName("PlayWithHandRevealed")
@Serializable
data object PlayWithHandRevealed : StaticAbility {
    override val description: String = "You play with your hand revealed."
}

/**
 * The holder may play lands and cast spells from [handOwner]'s hand — "You may play lands and
 * cast spells from that player's hand this turn" (Sen Triplets). The hand sibling of
 * [PlayFromTopWithAlternativeCost], whose `libraryOwner` names the library it opens the same way.
 *
 * Only *where* the card may be played from changes: normal timing and the land-play allowance
 * still apply (CR 305.2 / 307.1 — the card's ruling: "doesn't allow you to play more than one land
 * during your turn or change when you may cast spells"), the holder pays every cost and controls
 * the spell and the permanent it becomes. Abilities of the cards in that hand (cycling, channel)
 * are not opened to the holder.
 *
 * Neither [MayPlayCardsFromExile] (its zones mean the holder's own graveyard/sideboard, or any
 * exile — a hand is always its owner's) nor [PlayFromTopWithAlternativeCost] (one top card, an
 * alternative cost) takes another player's whole hand.
 *
 * @property handOwner Whose hand opens, read relative to the holder. A granted copy names a target
 *   player and is pinned to a concrete [EffectTarget.SpecificEntity] when the grant resolves.
 */
@SerialName("PlayFromHandOf")
@Serializable
data class PlayFromHandOf(
    val handOwner: EffectTarget,
) : StaticAbility {
    override val description: String =
        "You may play lands and cast spells from ${handOwner.description}'s hand."
}

/**
 * You may cast this card from specified zones (e.g., graveyard, exile).
 * This is an intrinsic property of the card, checked when the card is in a matching zone.
 * Used for Squee, the Immortal (graveyard + exile).
 *
 * When [condition] is non-null the self-cast permission is *gated*: the card may be cast from a
 * matching zone only while the condition holds. The condition is evaluated in the casting player's
 * context at cast-legality time (and re-checked when the cast is authorized), so a condition that
 * stops holding immediately revokes the permission. Used by Undead Sprinter (DSK): "You may cast
 * this card from your graveyard if a non-Zombie creature died this turn" —
 * `MayCastSelfFromZones(listOf(Zone.GRAVEYARD), condition = Conditions.NonSubtypeCreatureDiedThisTurn(Subtype.ZOMBIE))`.
 *
 * When [additionalCost] is non-null, casting through this permission requires paying that cost in
 * addition to the card's normal mana cost — mirrors [GrantMayCastFromLinkedExile.additionalCost].
 * Used by Alien Symbiosis (SPM): "You may cast this card from your graveyard by discarding a card
 * in addition to paying its other costs" —
 * `MayCastSelfFromZones(listOf(Zone.GRAVEYARD), additionalCost = Costs.additional.DiscardCards(1))`.
 *
 * Normal timing rules still apply — a creature with no flash is castable this way only at sorcery
 * speed, on the player's turn with an empty stack. The card is cast for its normal mana cost (plus
 * [additionalCost], if any).
 *
 * When [castUsing] is non-null the permission authorizes only a cast that uses that keyword's
 * casting ability — "You may cast this card from your graveyard using its bestow ability"
 * (Detective's Phoenix) is `MayCastSelfFromZones(listOf(Zone.GRAVEYARD), castUsing = Keyword.BESTOW)`.
 * The card is then cast for that ability's price (CR 702.103a: bestow functions in any zone the
 * card could be cast from), never for its normal mana cost. The engine reads only keywords it knows
 * how to cast with ([Keyword.BESTOW], [Keyword.BLITZ]); any other keyword authorizes nothing.
 *
 * When [alternativeManaCost] is non-null the permission's cast pays that cost *rather than* the
 * card's mana cost — an alternative cost (CR 118.9), so it can't be combined with another one, and
 * cost increases and reductions still apply on top of it. It is how the keywordless "You may cast
 * this card from your graveyard by paying {2}{W} rather than paying its mana cost" reads (Raffine's
 * Guidance) — `MayCastSelfFromZones(listOf(Zone.GRAVEYARD), alternativeManaCost = ManaCost.parse("{2}{W}"))`;
 * a non-mana half ("and exiling four other cards from your graveyard", Squee, Dubious Monarch) is
 * [additionalCost]. Unlike escape (CR 702.138) the cast confers no "escaped" designation and the
 * card isn't exiled on resolution. Exclusive with [castUsing], whose ability names its own price.
 * A cast through it is recorded as the `SELF_ZONE` alternative cost, so the printed "If you do, …"
 * rider reads [com.wingedsheep.sdk.dsl.Conditions.SelfZoneCostWasPaid] (Worldheart Phoenix).
 *
 * [exileCastThisWay] is the instant/sorcery exile rider [MayCastFromGraveyard] carries, scoped to
 * this permission: "If you cast this card this way and it would be put into your graveyard, exile
 * it instead" (Glimpse the Cosmos) is `exileCastThisWay = CastThisWayExile.INSTEAD_OF_GRAVEYARD`.
 * It is armed only when the cast goes through this permission, and catches a countered or
 * fizzled spell as well as a resolved one.
 *
 * When [costModification] is non-null, a cast through this permission is priced with that cost
 * change on top of its mana cost — the "if you pay {1} more to cast it for each other creature card
 * in your graveyard" of Risen Executioner is
 * `costModification = CostModification.IncreaseGenericBy(CostReductionSource.Dynamic(DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature.notSourceItself())))`.
 * It is a cost increase (CR 601.2f), not an additional cost, so reductions apply after it and it is
 * owed only by a cast this permission authorizes: a hand cast never pays it. The amount is read with
 * the card itself as the source, so `notSourceItself()` excludes it ("other") even though it still
 * sits in the graveyard while the cast is priced. It is the permission-scoped sibling of a
 * [ModifySpellCost] on [SpellCostTarget.SelfCast], which every cast of the card pays; it reuses
 * that type's [CostModification] vocabulary rather than adding a second one. A cast another
 * permission also authorizes (a graveyard-cast grant, Muldrotha) goes through that one untaxed —
 * each permission is its own authorization, and the caster picks one. Exclusive with [alternativeManaCost] (a
 * priced permission names its whole price) and [castUsing]; never [CostModification.IncreaseLife].
 *
 * [whileSearching] is Panglacial Wurm's "While you're searching your library, you may cast this card
 * from your library" — `MayCastSelfFromZones(listOf(Zone.LIBRARY), whileSearching = true)`. The cast is
 * made as the search effect resolves, before anything is found, for the card's normal costs and
 * ignoring timing; outside such a search the permission authorizes nothing. Only a search of the
 * player's own library counts, whoever's effect causes it, and only cards that search looks at (Aven
 * Mindcensor leaves the top four). It combines with [condition] only.
 *
 * @property zones The zones from which this card may be cast.
 * @property condition Optional gate; null = always available.
 * @property additionalCost Optional additional cost required alongside the card's mana cost (or
 *   [alternativeManaCost]) when cast through this permission; null = no additional cost.
 * @property castUsing The casting ability this permission is restricted to; null = an ordinary
 *   cast (and any alternative cost the card offers).
 * @property alternativeManaCost The mana paid instead of the card's mana cost when cast through
 *   this permission; null = the card's own mana cost.
 * @property exileCastThisWay Which destinations are replaced by exile when an instant or sorcery
 *   cast through this permission leaves the stack.
 * @property costModification The cost change a cast through this permission is priced with; null =
 *   none.
 * @property whileSearching The card may be cast only while its owner is searching their library.
 */
@SerialName("MayCastSelfFromZones")
@Serializable
data class MayCastSelfFromZones(
    val zones: List<Zone>,
    val condition: Condition? = null,
    val additionalCost: AdditionalCost? = null,
    val castUsing: Keyword? = null,
    val alternativeManaCost: ManaCost? = null,
    val exileCastThisWay: CastThisWayExile = CastThisWayExile.NONE,
    val costModification: CostModification? = null,
    val whileSearching: Boolean = false,
) : StaticAbility {
    init {
        require(!whileSearching || zones == listOf(Zone.LIBRARY)) {
            "MayCastSelfFromZones: whileSearching casts from the library being searched, so zones must be [LIBRARY]"
        }
        require(
            !whileSearching || (additionalCost == null && castUsing == null && alternativeManaCost == null &&
                costModification == null && exileCastThisWay == CastThisWayExile.NONE)
        ) { "MayCastSelfFromZones: a whileSearching cast is made for the card's normal costs" }
        require(castUsing == null || alternativeManaCost == null) {
            "MayCastSelfFromZones: castUsing names its own price; it can't also carry an alternativeManaCost"
        }
        require(costModification == null || alternativeManaCost == null) {
            "MayCastSelfFromZones: an alternativeManaCost names the whole price; it can't also carry a costModification"
        }
        require(costModification == null || castUsing == null) {
            "MayCastSelfFromZones: a castUsing cast is priced by its keyword's cost; it can't also carry a costModification"
        }
        require(costModification !is CostModification.IncreaseLife) {
            "MayCastSelfFromZones: costModification prices mana; a life payment belongs in additionalCost"
        }
    }

    override val description: String = buildString {
        if (whileSearching) append("While you're searching your library, you may cast this card from your library")
        else append("You may cast this card from ${zones.joinToString(" or ") { it.displayName }}")
        if (castUsing != null) append(" using its ${castUsing.displayName.lowercase()} ability")
        if (alternativeManaCost != null) {
            if (condition != null) append(" ${condition.description}")
            append(" by paying $alternativeManaCost")
            if (additionalCost != null) append(" and ${additionalCost.description.lowercase()}")
            append(" rather than paying its mana cost")
        } else if (additionalCost != null) append(" by ${additionalCost.description.lowercase()} in addition to paying its other costs")
        if (condition != null && alternativeManaCost == null) append(" ${condition.description}")
        if (costModification != null) append(" if you pay ${describeCostChange(costModification)} to cast it")
        append(".")
        when (exileCastThisWay) {
            CastThisWayExile.NONE -> {}
            CastThisWayExile.INSTEAD_OF_GRAVEYARD ->
                append(" If you cast this card this way and it would be put into your graveyard, exile it instead.")
            CastThisWayExile.INSTEAD_OF_ANY_GRAVEYARD ->
                append(" If you cast this card this way and it would be put into a graveyard, exile it instead.")
            CastThisWayExile.ON_ANY_STACK_EXIT ->
                append(" If you cast this card this way, exile it instead of putting it anywhere else any time it would leave the stack.")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newCondition = condition?.applyTextReplacement(replacer)
        val newAdditionalCost = additionalCost?.applyTextReplacement(replacer)
        val newCostModification = costModification?.applyTextReplacement(replacer)
        return if (newCondition !== condition || newAdditionalCost !== additionalCost ||
            newCostModification !== costModification
        ) {
            copy(condition = newCondition, additionalCost = newAdditionalCost, costModification = newCostModification)
        } else this
    }

    private fun describeCostChange(m: CostModification): String = when (m) {
        is CostModification.IncreaseGeneric -> "{${m.amount}} more"
        is CostModification.IncreaseGenericBy -> "{X} more, where X is ${m.source.description},"
        is CostModification.IncreaseColored -> "${m.symbols} more"
        is CostModification.IncreaseManaPerUnit -> "${m.symbols} more for each ${m.countSource.description}"
        is CostModification.IncreaseGenericPerOtherSpellThisTurn ->
            "{${m.amountPerSpell}} more for each other spell you've cast this turn"
        is CostModification.IncreaseGenericIfAnyTargetMatches ->
            "{${m.amount}} more if it targets ${m.filter.description}"
        is CostModification.ReduceGeneric -> "{${m.amount}} less"
        is CostModification.ReduceGenericBy -> "{X} less, where X is ${m.source.description},"
        is CostModification.ReduceColored -> "${m.symbols} less"
        is CostModification.ReduceColoredPerUnit -> "${m.symbols} less for each ${m.countSource.description}"
        is CostModification.ReduceColoredIfAnyTargetMatches ->
            "${m.symbols} less if it targets ${m.filter.description}"
        is CostModification.MinimumMana -> "at least ${m.amount} mana"
        is CostModification.IncreaseLife -> "${m.amount} life"
    }
}

/**
 * During each of your turns, you may play a land and cast a permanent spell of each
 * permanent type from your graveyard. Each permanent type (artifact, creature, enchantment,
 * land, planeswalker) can only be used once per turn per source of this ability.
 * If a card has multiple permanent types, you choose one as you play it.
 * Used for Muldrotha, the Gravetide.
 */
@SerialName("MayPlayPermanentsFromGraveyard")
@Serializable
data object MayPlayPermanentsFromGraveyard : StaticAbility {
    override val description: String =
        "During each of your turns, you may play a land and cast a permanent spell of each permanent type from your graveyard."
}

/**
 * You may play lands from your graveyard.
 * Used for Crucible of Worlds / Icetill Explorer style effects.
 *
 * Unlike [MayPlayPermanentsFromGraveyard] (Muldrotha), no per-turn usage tracking
 * is needed — the land-drop counter already limits how many lands can be played.
 * Multiple copies are redundant.
 *
 * A [ProjectedStaticAbility]: the engine reads it off the holder's projected statics, so a
 * permanent that *gains* it — from a resolved `GrantStaticAbilityEffect` (Nog, Ambitious Cadet's
 * "gains 'You may play lands from your graveyard'") or a [GrantStaticAbility] — grants it to its
 * controller exactly as a printed one does, and loses it with its other abilities.
 */
@SerialName("MayPlayLandsFromGraveyard")
@Serializable
data object MayPlayLandsFromGraveyard : ProjectedStaticAbility {
    override val description: String = "You may play lands from your graveyard"
}

/**
 * You may play cards in exile matching [filter] — "play", so lands and spells alike (CR 601.3:
 * a permission from an effect is what lets a player cast a card from a zone other than their hand).
 * Exile is the default zone; [zones] widens the same grant to the player's own graveyard and to
 * outside the game (their sideboard) — The Holodeck's "Once during each of your turns, you may play
 * a permanent card you own from outside the game or from your graveyard".
 *
 * Unlike [GrantMayCastFromLinkedExile], the playable set is defined by a *filter over every exile
 * zone* rather than by the cards linked to this permanent. That difference is load-bearing for
 * Tinybones, Bauble Burglar ("During your turn, you may play cards you don't own with stash counters
 * on them from exile") — per its ruling the permission covers every stash-countered card, "regardless
 * of whether they were put there by the Tinybones you currently control or a Tinybones that was
 * previously on the battlefield". Filter-defined also means the grant is naturally live: it appears
 * when the granting permanent enters and disappears when it leaves, with no per-card bookkeeping.
 *
 * The engine turns this into a live
 * [com.wingedsheep.engine.state.permissions.MayPlayPermission] for the ability's controller, so the
 * existing exile play/cast machinery (timing, costs, land drops, cast restrictions) applies
 * unchanged. Nothing is waived: all costs and normal timing rules still hold, which is exactly what
 * Tinybones' second ruling requires (a stash-countered land is playable only during your main phase
 * with an empty stack).
 *
 * @property filter Which exiled cards may be played — e.g.
 *   `GameObjectFilter.Any.ownedByOpponent().withCounter(CounterType.STASH)` for "cards you don't own
 *   with stash counters on them". Ownership predicates work here because cards in exile carry an
 *   owner but no controller.
 * @property condition Optional gate re-evaluated on every read, so the permission opens and closes
 *   with the game state. "During your turn, …" is `Conditions.IsYourTurn`; the same slot expresses
 *   any other qualifier a future card puts on the permission ("as long as you control a Zombie",
 *   "if an opponent lost life this turn"). Mirrors [MayCastSelfFromZones.condition] — a `Condition`
 *   rather than a timing-only boolean, since the restriction axis isn't specific to turns.
 * @property withAnyManaType When true, mana of any type can be spent to cast spells played this way
 *   (CR 118.14 / 609.4b). This rides the permission rather than being a blanket
 *   [SpendAnyManaTypeForSpells] precisely because CR 118.14 scopes the relaxation to spells cast
 *   *through* the permission; it is the same flag [GrantMayPlayFromExileEffect.withAnyManaType] and
 *   `MayPlayPermission.withAnyManaType` already spell, so it maps 1:1 onto engine vocabulary.
 * @property withAnyManaColor The narrower CR 609.4b rider — "you may spend mana as though it were
 *   mana of any color to cast it" (Evelyn, the Covetous): only the colored pips are relaxed, a `{C}`
 *   pip still needs colorless mana. The same pair of flags `GrantMayPlayFromExileEffect` carries.
 * @property spendAsAnyColor The rider when only some mana may stand in for a color —
 *   [ManaSpentAsAnyColor.SNOW] for "you may spend mana from snow sources as though it were mana of
 *   any color to cast those spells" (Draugr Necromancer). The cost isn't rewritten; each colored
 *   pip also accepts that mana. Same field as `GrantMayPlayFromExileEffect.spendAsAnyColor`.
 * @property oncePerTurn "Once each turn, you may play …" (Evelyn, the Covetous): the permission
 *   authorizes one play per turn — a land or a spell, the player's choice. The allowance belongs to
 *   the *granting permanent*, exactly as [GrantMayCastFromLinkedExile.oncePerTurn]'s does: two
 *   granters are two allowances, and one that leaves and returns comes back with a fresh one. A
 *   play is charged to it only when no unlimited grant also covered the card. One allowance
 *   covers every zone in [zones]: The Holodeck's graveyard play and sideboard play share it.
 * @property zones The zones the grant reaches. [Zone.EXILE] means every player's exile (cards
 *   exiled from an opponent's library stay in that player's exile); [Zone.GRAVEYARD] and
 *   [Zone.SIDEBOARD] ("outside the game", CR 400.11a) mean only the granted player's own — "a card
 *   you own". Defaults to exile alone, the shape every exile grant (Tinybones, Evelyn) already has.
 */
@SerialName("MayPlayCardsFromExile")
@Serializable
data class MayPlayCardsFromExile(
    val filter: GameObjectFilter,
    val condition: Condition? = null,
    val withAnyManaType: Boolean = false,
    val withAnyManaColor: Boolean = false,
    val oncePerTurn: Boolean = false,
    val spendAsAnyColor: ManaSpentAsAnyColor? = null,
    val zones: Set<Zone> = setOf(Zone.EXILE),
) : StaticAbility {
    init {
        require(!(withAnyManaColor && spendAsAnyColor != null)) {
            "withAnyManaColor already lets all mana stand in for a color; spendAsAnyColor narrows it — set one"
        }
        require(zones.isNotEmpty() && zones.all { it in PLAYABLE_ZONES }) {
            "MayPlayCardsFromExile.zones must be a non-empty subset of $PLAYABLE_ZONES, was $zones"
        }
    }

    override val description: String = buildString {
        val from = listOfNotNull(
            "from exile".takeIf { Zone.EXILE in zones },
            "from your graveyard".takeIf { Zone.GRAVEYARD in zones },
            "from outside the game".takeIf { Zone.SIDEBOARD in zones },
        ).joinToString(" or ")
        if (oncePerTurn) append("Once each turn, you may play ${filter.description} $from")
        else append("You may play ${filter.description} $from")
        if (condition != null) append(" ${condition.description}")
        if (withAnyManaType) append(", and mana of any type can be spent to cast those spells")
        else if (withAnyManaColor) append(", and you may spend mana as though it were mana of any color to cast it")
        else spendAsAnyColor?.let { append(", and you may spend ${it.description} as though it were mana of any color to cast those spells") }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newCondition !== condition) {
            copy(filter = newFilter, condition = newCondition)
        } else this
    }
}

/** The zones a [MayPlayCardsFromExile] grant can reach. */
private val PLAYABLE_ZONES = setOf(Zone.EXILE, Zone.GRAVEYARD, Zone.SIDEBOARD)

/**
 * Prevents all players from cycling cards.
 * Used for Stabilizer: "Players can't cycle cards."
 *
 * The engine checks for this static ability on any permanent on the battlefield
 * when determining if cycling/typecycling is a legal action.
 */
@SerialName("PreventCycling")
@Serializable
data object PreventCycling : StaticAbility {
    override val description: String = "Players can't cycle cards"
}

/**
 * Activated abilities of permanents matching [filter] can't be activated.
 *
 * Used for Cursed Totem ("Activated abilities of creatures can't be activated") and
 * similar global denial effects (Damping Matrix, Pithing Needle's spiritual ancestor).
 * By default both mana and non-mana activated abilities are blocked, including abilities
 * granted by static effects (e.g., basic-land mana abilities granted to creature-lands
 * while they are creatures).
 *
 * [abilities] picks which kinds of activated ability are blocked ([ActivatedAbilityScope]);
 * `NON_MANA` keeps mana abilities usable — the "… can't be activated unless they're mana
 * abilities" wording (Sharkey, Tyrant of the Shire on opponents' lands). Combine with
 * [filter].opponentControls() to scope the lock to opponents' permanents.
 *
 * Loyalty abilities of planeswalkers and ability costs that only animate a noncreature
 * permanent (e.g., a Vehicle's Crew ability while it is still a Vehicle, not yet a
 * creature) are unaffected — once the source becomes a creature its activated abilities
 * are blocked too. This is enforced by filter-matching against projected state, so
 * type-changing effects flow through correctly.
 *
 * @property filter Which permanents' activated abilities are locked (matched via projected state).
 * @property abilities Which kinds of activated ability are blocked. Defaults to
 *   [ActivatedAbilityScope.ALL] (block everything, the Cursed Totem shape).
 * @property anyZone When true, the lock also reaches abilities of cards outside the battlefield —
 *   cycling and typecycling, channel and other hand abilities, graveyard and command-zone
 *   abilities — matched against the card in its zone. This is the "sources with the chosen name"
 *   wording (Pithing Needle, Sorcerous Spyglass, Disruptor Flute): a source is any object, not
 *   only a permanent. Off (the default), the filter speaks of permanents only — Cursed Totem's
 *   "activated abilities of creatures" never stops a creature card cycling from hand.
 */
@SerialName("PreventActivatedAbilities")
@Serializable
data class PreventActivatedAbilities(
    val filter: GameObjectFilter,
    val abilities: ActivatedAbilityScope = ActivatedAbilityScope.ALL,
    val anyZone: Boolean = false,
    /** Only activations with the source's own {T} symbol in their costs. */
    val tapSymbolOnly: Boolean = false,
    /** The enchanted permanent's controller can ignore this source's restrictions for this turn. */
    val maySacrificeToIgnore: Boolean = false,
    /** Alternatively, the enchanted permanent's controller may exile this many cards from their graveyard. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val exileFromGraveyardToIgnore: Int = 0,
) : StaticAbility {
    init {
        require(exileFromGraveyardToIgnore >= 0 && (!maySacrificeToIgnore || exileFromGraveyardToIgnore == 0)) {
            "An Aura can offer one cost to ignore its restrictions: sacrifice a permanent or exile a positive number of cards"
        }
    }

    val canIgnore: Boolean get() = maySacrificeToIgnore || exileFromGraveyardToIgnore > 0

    override val description: String = if (tapSymbolOnly) {
        "${abilities.phrase.replaceFirstChar { it.uppercase() }} of ${filter.description} with {T} in their costs can't be activated"
    } else when (abilities) {
        ActivatedAbilityScope.ALL -> "Activated abilities of ${filter.description} can't be activated"
        ActivatedAbilityScope.NON_MANA ->
            "Activated abilities of ${filter.description} can't be activated unless they're mana abilities"
        else -> "${abilities.phrase.replaceFirstChar { it.uppercase() }} of ${filter.description} can't be activated"
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Which activated abilities a [GainActivatedAbilitiesOfPermanents] copies off its donors — the
 * printed clause after "has all … abilities of": every one, all but mana abilities (CR 605), all
 * but loyalty abilities (CR 606), or only the loyalty abilities.
 */
@Serializable
enum class CopiedAbilities {
    /** "all activated abilities" — Marvin, Murderous Mimic; Drana and Linvala. */
    ALL,

    /** "all activated abilities … except mana abilities" — Sharkey, Tyrant of the Shire. */
    NON_MANA,

    /** "all activated abilities … except for loyalty abilities" — Scheming Fence. */
    NON_LOYALTY,

    /** "all loyalty abilities" — Nicol Bolas, Dragon-God. */
    LOYALTY;

    /** Whether an ability of this mana/loyalty shape is among the copied ones. */
    fun includes(isManaAbility: Boolean, isLoyaltyAbility: Boolean): Boolean = when (this) {
        ALL -> true
        NON_MANA -> !isManaAbility
        NON_LOYALTY -> !isLoyaltyAbility
        LOYALTY -> isLoyaltyAbility
    }
}

/**
 * Permanents matching [grantedTo] gain copies of the activated abilities of every permanent
 * matching [sourceFilter] (CR 113.7; the copy uses the gaining permanent as its source, so
 * "this permanent" / `SacrificeSelf` / `{T}` in a copied ability refer to the gainer).
 *
 * Models Sharkey, Tyrant of the Shire ("Sharkey has all activated abilities of lands your
 * opponents control except mana abilities") and is the dynamic, copy-from-other-permanents
 * sibling of [GrantActivatedAbility] (which grants one fixed authored ability). For Sharkey:
 * `grantedTo = GroupFilter.source()`, `sourceFilter = GameObjectFilter.Land.opponentControls()`,
 * `abilities = CopiedAbilities.NON_MANA`. Nicol Bolas, Dragon-God ("has all loyalty abilities of
 * all other planeswalkers on the battlefield") is `sourceFilter = GameObjectFilter.Planeswalker`,
 * `abilities = CopiedAbilities.LOYALTY` — a copied loyalty ability is the gainer's own (CR 606.3, 606.4:
 * it shares the gainer's one-loyalty-ability-per-turn limit and pays loyalty off the gainer).
 *
 * The engine recomputes the gained set continuously from projected state, so the gainer's
 * abilities track opponents' lands entering/leaving the battlefield. Both the legal-action
 * enumerator and [com.wingedsheep] ActivateAbilityHandler consult this when computing a
 * permanent's activated abilities, alongside [GrantActivatedAbility].
 *
 * @property grantedTo Which permanents gain the abilities (use [GroupFilter.source] for "this
 *   permanent", or a battlefield-scoped filter for a group).
 * @property sourceFilter Which permanents' printed activated abilities are copied (matched via
 *   projected state).
 * @property abilities Which of the donors' activated abilities are copied — the printed
 *   "except mana abilities" / "except for loyalty abilities" / "all loyalty abilities" clause.
 *   Defaults to [CopiedAbilities.NON_MANA].
 * @property spendAsThoughAnyColor When true, "you may spend mana as though it were mana of any color
 *   to activate those abilities" (Drana and Linvala, Scheming Fence): the copies' colored, hybrid and
 *   Phyrexian requirements accept any mana, while a `{C}` pip still demands colorless mana. Scoped to
 *   the copies — unlike a [SpendAnyManaTypeForActivatedAbilities] on the gainer, it doesn't reach
 *   abilities an Equipment or Aura grants the same permanent.
 */
@SerialName("GainActivatedAbilitiesOfPermanents")
@Serializable
data class GainActivatedAbilitiesOfPermanents(
    val grantedTo: GroupFilter,
    val sourceFilter: GameObjectFilter,
    val abilities: CopiedAbilities = CopiedAbilities.NON_MANA,
    val spendAsThoughAnyColor: Boolean = false
) : StaticAbility {
    override val description: String =
        "${grantedTo.description} ${if (grantedTo.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self) "has" else "have"} all " +
            "${if (abilities == CopiedAbilities.LOYALTY) "loyalty" else "activated"} abilities of ${sourceFilter.description}" +
            when (abilities) {
                CopiedAbilities.NON_MANA -> " except mana abilities"
                CopiedAbilities.NON_LOYALTY -> " except loyalty abilities"
                CopiedAbilities.ALL, CopiedAbilities.LOYALTY -> ""
            } +
            if (spendAsThoughAnyColor) ". You may spend mana as though it were mana of any color to activate those abilities" else ""
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newGrantedTo = grantedTo.applyTextReplacement(replacer)
        val newSource = sourceFilter.applyTextReplacement(replacer)
        return if (newGrantedTo !== grantedTo || newSource !== sourceFilter)
            copy(grantedTo = newGrantedTo, sourceFilter = newSource) else this
    }
}

/**
 * The mana requirements in the activated-ability costs of permanents matching [filter] are relaxed
 * (CR 118.14 / 609.4b). Two printed strengths, chosen by [substituteColor]:
 *
 *  - `substituteColor = null` — **"mana of any type can be spent"**: every colored, hybrid,
 *    Phyrexian and colorless requirement may be paid with any mana at all. Sharkey, Tyrant of the
 *    Shire ("Mana of any type can be spent to activate Sharkey's abilities") and Agatha's Soul
 *    Cauldron, both with `filter = GroupFilter.source()` / a battlefield filter.
 *  - a color — **"you may spend [color] mana as though it were mana of any color"**: only that one
 *    color gains the substitution, and only for *colored* requirements. Quicksilver Elemental
 *    ("You may spend blue mana as though it were mana of any color to pay the activation costs of
 *    this creature's abilities") with `filter = GroupFilter.source(), substituteColor = Color.BLUE`.
 *    Lowered by rewriting each foreign colored pip into a hybrid with the substitute
 *    ([com.wingedsheep.sdk.core.ManaCost.relaxColorsTo]), so it reuses the existing hybrid payment
 *    path rather than adding a second one. Generic and `{C}` requirements are untouched — they are
 *    not colored.
 *
 * Either way the relaxation applies to the mana portion of the ability's cost only — non-mana
 * components (tap, sacrifice, …) are untouched — and is honored by both affordability checks and
 * the mana solver at payment time, through the single `relaxAbilityCostColorsIfAny` seam.
 *
 * @property filter Which permanents' activated-ability mana costs are relaxed (use
 *   [GroupFilter.source] for "this permanent's abilities").
 * @property substituteColor When set, only mana of this color may be spent as though it were mana
 *   of any color. Null (the default) is the stronger "mana of any type can be spent".
 * @property asThoughAnyColor With no [substituteColor]: true is the printed **"you may spend mana as
 *   though it were mana of any color"** (Agatha's Soul Cauldron, Scheming Fence) — any mana pays a
 *   colored, hybrid or Phyrexian requirement, but colorless is a type rather than a color, so a
 *   `{C}` pip still demands colorless mana ([com.wingedsheep.sdk.core.ManaCost.relaxColoredRequirements],
 *   the reading spell-side "as though any color" grants already use). False (the default) is
 *   "mana of any type can be spent" (CR 118.14), which relaxes `{C}` too.
 */
@SerialName("SpendAnyManaTypeForActivatedAbilities")
@Serializable
data class SpendAnyManaTypeForActivatedAbilities(
    val filter: GroupFilter,
    val substituteColor: com.wingedsheep.sdk.core.Color? = null,
    val asThoughAnyColor: Boolean = false
) : StaticAbility {
    init {
        require(substituteColor == null || !asThoughAnyColor) {
            "asThoughAnyColor already lets every color pay; it can't be combined with substituteColor"
        }
    }
    override val description: String =
        if (substituteColor == null && asThoughAnyColor)
            "You may spend mana as though it were mana of any color to activate ${filter.description}'s abilities"
        else if (substituteColor == null)
            "Mana of any type can be spent to activate ${filter.description}'s abilities"
        else
            "You may spend ${substituteColor.name.lowercase()} mana as though it were mana of any " +
                "color to pay the activation costs of ${filter.description}'s abilities"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newSubstituteColor = substituteColor?.let(replacer::replaceColor)
        return if (newFilter !== filter || newSubstituteColor != substituteColor)
            copy(filter = newFilter, substituteColor = newSubstituteColor) else this
    }
}

/**
 * You can spend mana of any type to cast spells matching [filter] (CR 118.14 / 609.4b — the
 * colored, hybrid, Phyrexian and colorless requirements of the spell's mana cost may each be paid
 * with mana of any color or with colorless mana).
 *
 * The spell-side sibling of [SpendAnyManaTypeForActivatedAbilities]. Models Vizier of the
 * Menagerie ("You can spend mana of any type to cast creature spells") with
 * `filter = GameObjectFilter.Creature`.
 *
 * Scope: the relaxation applies to spells cast by *this permanent's controller* — the printed
 * wording is always "**you** can spend …" — and to those spells **wherever they are cast from**
 * (hand, top of library, graveyard, exile). That last part is why this is a static rather than a
 * flag on a cast permission: the per-card
 * [com.wingedsheep.engine.state.permissions.MayPlayPermission] already carries a `withAnyManaType`
 * rider for "cast *that exiled card* with any mana" grants (Taster of Wares, Tinybones), but a
 * blanket "any creature spell you cast" isn't tied to one card in one zone.
 *
 * Only the *mana* portion is relaxed; additional costs are untouched. The relaxation is applied to
 * affordability checks, the auto-tap solver and payment validation — deliberately **not** to the
 * mana cost the client displays, so a creature card still shows its printed `{2}{G}` rather than a
 * misleading `{3}`.
 *
 * @property filter Which spells the caster may pay for with mana of any type.
 * @property asThoughAnyColor True is the printed **"you may spend mana as though it were mana of
 *   any color to cast [these] spells"** (Oath of Nissa, planeswalker spells): any mana pays a
 *   colored, hybrid or Phyrexian requirement, but colorless is a type rather than a color, so a
 *   `{C}` pip still demands colorless mana ([com.wingedsheep.sdk.core.ManaCost.relaxColoredRequirements]).
 *   False (the default) is "mana of any type can be spent" (CR 118.14), which relaxes `{C}` too —
 *   the same axis as [SpendAnyManaTypeForActivatedAbilities.asThoughAnyColor].
 */
@SerialName("SpendAnyManaTypeForSpells")
@Serializable
data class SpendAnyManaTypeForSpells(
    val filter: GameObjectFilter,
    val asThoughAnyColor: Boolean = false
) : StaticAbility {
    override val description: String =
        if (asThoughAnyColor) "You may spend mana as though it were mana of any color to cast ${filter.description} spells"
        else "You can spend mana of any type to cast ${filter.description} spells"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * "For each {[color]} in a cost, you may pay 2 life rather than pay that mana." — the controller of
 * this permanent may pay each [color] mana symbol in any cost *they* pay with 2 life instead
 * (K'rrik, Son of Yawgmoth). Applies to the mana costs of spells they cast and to the activation
 * costs of abilities they activate.
 *
 * It changes only *how* the cost is paid, never the cost itself, so mana value and cost
 * reductions are untouched. Per K'rrik's rulings it never reaches generic mana, and a symbol with a
 * choice of payments — hybrid `{B/R}`, Phyrexian `{B/P}` — may be paid as its [color] half and then
 * with life. Lowered by rewriting each substitutable symbol into the Phyrexian symbol that already
 * means "this mana or 2 life" ([com.wingedsheep.sdk.core.ManaCost.withLifePayable]) once every
 * reduction has been applied, so the existing Phyrexian payment path — explicit life choices,
 * auto-pay's fewest-life fallback, the client's "Pay with life" toggles — carries it.
 *
 * @property color The mana symbol color that may be paid with life.
 */
@SerialName("PayLifeForColoredMana")
@Serializable
data class PayLifeForColoredMana(
    val color: Color
) : StaticAbility {
    override val description: String =
        "For each {${color.symbol}} in a cost, you may pay 2 life rather than pay that mana"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility = this
}

/**
 * The zone changes a [SuppressZoneChangeTriggers] lock covers: a matching permanent *entering*
 * the battlefield (Torpor Orb) and/or a matching permanent *dying* — being put into a graveyard
 * from the battlefield (Hushbringer).
 */
@Serializable
enum class ZoneChangeTriggerCause(val phrase: String) {
    ENTERING("entering the battlefield"),
    DYING("dying")
}

/**
 * Permanents matching [filter] entering the battlefield and/or dying (per [causes]) don't cause
 * abilities to trigger.
 *
 * Models the Torpor Orb family — Torpor Orb / Hushwing Gryff ("Creatures entering don't cause
 * abilities to trigger.") with `filter = GameObjectFilter.Creature`, Tocatli Honor Guard
 * ("Creatures entering the battlefield under your control don't cause abilities to trigger") with
 * `filter = GameObjectFilter.Creature.youControl()`, and Hushbringer ("Creatures entering or dying
 * don't cause abilities to trigger.") with `causes = setOf(ENTERING, DYING)`.
 *
 * **Entering** suppresses every triggered ability that the matching permanent's entry would
 * cause — the entering permanent's own enters-the-battlefield triggers *and* any other permanent's
 * "whenever a [...] enters" trigger whose triggering object is that permanent (per Torpor Orb's
 * Gatherer rulings). The gate is whether the *entering object* matches [filter] in projected state
 * (continuous effects apply — e.g. with March of the Machines an artifact enters as a creature and
 * is suppressed), not what the watching trigger's text names.
 *
 * **Dying** suppresses, per Hushbringer's rulings, every ability that triggers on a matching
 * permanent being put into a graveyard from the battlefield — "dies", "is put into a graveyard from
 * the battlefield" and "leaves the battlefield" abilities, the batched "one or more creatures die"
 * shapes included. The dying object is matched against [filter] by its last-known information (an
 * animated land that dies counts as a creature). These are leaves-the-battlefield abilities, so the
 * lock looks back in time: a creature dying at the same time as the lock's source (including the
 * source itself) is still suppressed. An ability that triggers on a card being put into a graveyard
 * "from anywhere" is not a look-back ability: it is stopped only while the lock's source is still
 * on the battlefield, and never when it is the dying card's own ability. Abilities that trigger on
 * the event that caused the death ("whenever you sacrifice a creature") are untouched.
 *
 * Deliberately **not** affected, matching the rulings:
 *  - Replacement effects (enters with counters, enters tapped, Leyline of the Void exiling a card
 *    that would die) — those are not triggered abilities and run through the replacement layer,
 *    which this never touches.
 *  - "As [this] enters the battlefield" choices (`EntersWithChoice`) — not triggered abilities.
 *  - Triggers caused by any zone change outside [causes], and by any other event (attack
 *    triggers, sacrifice triggers, etc.).
 *
 * The engine evaluates this as a final filtering pass over the batch's pending triggers, so it
 * covers the per-permanent paths, the "one or more permanents entered / died" batch paths, and any
 * duplicated (Panharmonicon-style) copies uniformly. Multiple copies are redundant.
 *
 * @property filter Which entering/dying permanents have their zone change suppressed. Defaults to
 *   [GameObjectFilter.Creature].
 * @property abilitiesOf When set, only triggered abilities *of permanents* matching this filter are
 *   suppressed — matched in projected state against the trigger's source, with this ability's
 *   controller as the reference player, and only while that source is on the battlefield (a
 *   graveyard card's "whenever a creature enters" is not an ability of a permanent). `null`
 *   (default) suppresses every ability, the Torpor Orb shape. Elesh Norn, Mother of Machines —
 *   "Permanents entering don't cause abilities of permanents your opponents control to trigger" —
 *   is `SuppressZoneChangeTriggers(GameObjectFilter.Permanent, abilitiesOf = GameObjectFilter.Permanent.opponentControls())`.
 * @property causes Which zone changes the lock covers; defaults to entering only.
 */
@SerialName("SuppressZoneChangeTriggers")
@Serializable
data class SuppressZoneChangeTriggers(
    val filter: GameObjectFilter = GameObjectFilter.Creature,
    val abilitiesOf: GameObjectFilter? = null,
    val causes: Set<ZoneChangeTriggerCause> = setOf(ZoneChangeTriggerCause.ENTERING)
) : StaticAbility {
    init {
        require(causes.isNotEmpty()) { "SuppressZoneChangeTriggers needs at least one cause" }
    }

    override val description: String = buildString {
        append(filter.description)
        append(" ")
        append(ZoneChangeTriggerCause.entries.filter { it in causes }.joinToString(" or ") { it.phrase })
        append(" don't cause abilities")
        if (abilitiesOf != null) append(" of ${abilitiesOf.description}")
        append(" to trigger")
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newAbilitiesOf = abilitiesOf?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newAbilitiesOf !== abilitiesOf) {
            copy(filter = newFilter, abilitiesOf = newAbilitiesOf)
        } else this
    }
}

/**
 * Prevents mana pools from emptying as steps and phases end.
 * Used for Upwelling: "Players don't lose unspent mana as steps and phases end."
 *
 * The engine checks for this static ability on any permanent on the battlefield at every
 * step/phase-end mana emptying (CR 500.5). While any permanent with this ability is on the
 * battlefield, mana pools are not emptied.
 */
@SerialName("PreventManaPoolEmptying")
@Serializable
data object PreventManaPoolEmptying : StaticAbility {
    override val description: String = "Players don't lose unspent mana as steps and phases end"
}

@SerialName("LoseLifeForUnspentMana")
@Serializable
data object LoseLifeForUnspentMana : StaticAbility {
    override val description: String = "A player losing unspent mana causes that player to lose that much life"
}

/**
 * Converts the controller's would-be-lost unspent mana into mana of [color] instead of emptying it:
 * "If you would lose unspent mana, that mana becomes [color] instead." Ozai, the Phoenix King (red),
 * Omnath, Locus of All (black). A null [color] is colorless — the engine's usual spelling of
 * colorless mana (Kruphix, God of Horizons: "that mana becomes colorless instead").
 *
 * The colour cousin of [PreventManaPoolEmptying]: where Upwelling *keeps* the mana as-is, this
 * *replaces* the emptying event (CR 500.5 — unspent mana empties from each player's mana pool as
 * each step and phase ends) with an equal amount of [color] mana. Scoped to the controller of
 * the permanent bearing the ability, unlike Upwelling's all-players prevention.
 *
 * Only the colour changes. Per Omnath's ruling, mana carrying a spending restriction or a rider keeps
 * it when it changes colour — a restricted unit stays restricted, just recoloured. Colorless mana
 * becomes [color] too; under the colorless form, coloured mana becomes that much colorless mana.
 *
 * The engine checks for this static ability at every step/phase-end mana emptying
 * (`CleanupPhaseManager.emptyManaPools`, and again for firebending mana in `CombatManager.endCombat`).
 */
@SerialName("ConvertEmptyingMana")
@Serializable
data class ConvertEmptyingMana(val color: Color?) : StaticAbility {
    override val description: String =
        "If you would lose unspent mana, that mana becomes ${color?.name?.lowercase() ?: "colorless"} instead"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newColor = color?.let(replacer::replaceColor)
        return if (newColor != color) copy(color = newColor) else this
    }
}

/**
 * The controller doesn't lose unspent mana of [color] as steps and phases end (Electro, Assaulting
 * Battery: "You don't lose unspent red mana as steps and phases end").
 *
 * A single-colour, controller-scoped, *permanent* mana-retention static — the durable static twin of
 * the turn-scoped one-shot [com.wingedsheep.engine.state.components.player.RetainUnspentManaComponent]
 * (The Last Agni Kai). Unlike [PreventManaPoolEmptying] (all colours, all players) and
 * [ConvertEmptyingMana] (converts other colours to one colour), this simply keeps that one colour for
 * the controller and lets every other colour empty normally. The engine merges the colour into the
 * `retain` set at every step/phase-end mana emptying (`CleanupPhaseManager.emptyManaPools`), which is
 * the single path for ordinary mana loss — the combat phase ends through it too, so end-of-combat
 * needs no separate handling (`CombatManager.endCombat` only discards firebending mana).
 */
@SerialName("RetainUnspentColoredMana")
@Serializable
data class RetainUnspentColoredMana(val color: Color) : StaticAbility {
    override val description: String = "You don't lose unspent ${color.name.lowercase()} mana as steps and phases end"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newColor = replacer.replaceColor(color)
        return if (newColor != color) copy(color = newColor) else this
    }
}

/**
 * The "legend rule" (CR 704.5j) doesn't apply to permanents matching [filter] — by default only
 * those the controller of this permanent controls (Spider-Verse: "The 'legend rule' doesn't apply to Spiders you
 * control"). Such permanents are excluded from the legend-rule duplicate grouping in
 * `LegendRuleCheck`, so the controller may keep multiple same-named copies. May be wrapped in a
 * [ConditionalStaticAbility]; `LegendRuleCheck` then honours it only while the condition holds
 * (Brothers Yamazaki: "If there are exactly two permanents named Brothers Yamazaki on the
 * battlefield, …"). [controllerOnly] = false drops "you control": every player's permanents matching
 * [filter] are exempt (Mirror Gallery: "The 'legend rule' doesn't apply").
 */
@SerialName("LegendRuleDoesNotApplyTo")
@Serializable
data class LegendRuleDoesNotApplyTo(
    val filter: GameObjectFilter,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val controllerOnly: Boolean = true,
) : StaticAbility {
    override val description: String = "The \"legend rule\" doesn't apply to ${filter.description}" +
        if (controllerOnly) " you control" else ""

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * [player] skips every [part] for as long as this static applies — "Skip your draw step."
 * (Colfenor's Plans, Necrodominance; [player] = [Player.You]) and "Players skip their untap
 * steps." (Stasis; [Player.Each]). Hellbent's "Skip your upkeep step if you have no cards in hand."
 * (Gibbering Descent) is this inside a [ConditionalStaticAbility].
 *
 * A turn-based read rather than a continuous-projection effect: the engine scans the battlefield
 * (and granted statics) as the step begins, resolving [player] from each source's controller, and
 * proceeds past the step as though it didn't exist (CR 500.11). [ConditionalStaticAbility] and
 * [CompositeStaticAbility] wrappers are unwrapped. Unlike the one-shot and this-turn
 * [com.wingedsheep.sdk.scripting.effects.SkipStepOrPhaseEffect], it is never consumed.
 *
 * Only the beginning phase's three steps have a standing reader
 * ([com.wingedsheep.sdk.core.TurnPart.UNTAP_STEP], [com.wingedsheep.sdk.core.TurnPart.UPKEEP_STEP]
 * and [com.wingedsheep.sdk.core.TurnPart.DRAW_STEP]). An upkeep skip is read as each upkeep step,
 * natural or additional, would begin; one already under way goes on (CR 614.10).
 */
@SerialName("SkipStepOrPhase")
@Serializable
data class SkipStepOrPhase(
    val part: com.wingedsheep.sdk.core.TurnPart,
    val player: Player = Player.You,
) : StaticAbility {
    init {
        require(part in SUPPORTED) { "SkipStepOrPhase supports only $SUPPORTED, not $part" }
    }

    override val description: String = when (player) {
        Player.You -> "Skip your ${part.displayName}"
        else -> "${player.description} skips their ${part.displayName}s"
    }

    companion object {
        /** The parts the engine reads a standing skip for. */
        val SUPPORTED: Set<com.wingedsheep.sdk.core.TurnPart> = setOf(
            com.wingedsheep.sdk.core.TurnPart.UNTAP_STEP,
            com.wingedsheep.sdk.core.TurnPart.UPKEEP_STEP,
            com.wingedsheep.sdk.core.TurnPart.DRAW_STEP,
        )
    }
}

/**
 * Removes the maximum hand size limit for a scoped set of players, by default the controller.
 * Used for cards like Thought Vessel and Reliquary Tower: "You have no maximum hand size";
 * `NoMaximumHandSize(Player.Each)` is Folio of Fancies' "Players have no maximum hand size."
 *
 * The engine reads it from each permanent's *projected* static abilities
 * (`com.wingedsheep.engine.core.MaximumHandSize`), with [player] resolved relative to the
 * holder's controller — so it applies to whoever controls a permanent that has it (or every
 * player in scope) whether it is printed, gained from a resolved effect, or granted by
 * [GrantStaticAbility] ("Enchanted creature has 'You have no maximum hand size'", Nerd Rage) —
 * and stops applying when that permanent loses its abilities.
 *
 * @property player Who has no maximum hand size, relative to the holder's controller
 *   (`You` / `EachOpponent` / `Each`).
 */
@SerialName("NoMaximumHandSize")
@Serializable
data class NoMaximumHandSize(val player: Player = Player.You) : ProjectedStaticAbility {
    override val description: String
        get() = when (player) {
            Player.You -> "You have no maximum hand size"
            Player.Each -> "Players have no maximum hand size"
            Player.EachOpponent -> "Each opponent has no maximum hand size"
            else -> "${player.description.replaceFirstChar { it.uppercase() }} has no maximum hand size"
        }
}

/**
 * Set the maximum hand size of a scoped set of players to a dynamic value.
 *
 * Like [NoMaximumHandSize], this is a turn-based read rather than a continuous-projection
 * effect: the cleanup step ([com.wingedsheep.engine.core.CleanupPhaseManager]) scans the
 * battlefield for this ability and, for each one whose [player] scope (resolved relative to
 * the source's controller) includes the discarding player, evaluates [amount] and discards
 * down to it. It, [NoMaximumHandSize] and [ModifyMaximumHandSize] apply in CR 613.11
 * timestamp order (each static dated by its permanent's battlefield-entry timestamp).
 *
 * Gate it behind a [ConditionalStaticAbility] for "as long as …" forms — the cleanup read
 * unwraps the conditional and evaluates its [Condition] against the source's controller.
 *
 * Example — Winter, Misanthropic Guide ("Delirium — As long as there are four or more card
 * types among cards in your graveyard, each opponent's maximum hand size is equal to seven
 * minus the number of those card types"):
 * ```kotlin
 * ConditionalStaticAbility(
 *     ability = SetMaximumHandSize(
 *         player = Player.EachOpponent,
 *         amount = DynamicAmount.Subtract(
 *             DynamicAmount.Fixed(7),
 *             DynamicAmount.AggregateZone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Any, Aggregation.DISTINCT_TYPES)
 *         )
 *     ),
 *     condition = Conditions.Delirium()
 * )
 * ```
 *
 * @property player Whose maximum hand size is set, resolved relative to the source's
 *   controller (`You` / `EachOpponent` / `Each` / `Any`).
 * @property amount The dynamic maximum hand size (clamped to ≥ 0 by the engine).
 */
@SerialName("SetMaximumHandSize")
@Serializable
data class SetMaximumHandSize(
    val player: Player = Player.You,
    val amount: DynamicAmount
) : StaticAbility {
    override val description: String =
        "${player.possessive.replaceFirstChar { it.uppercase() }} maximum hand size is ${amount.description}"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount !== amount) copy(amount = newAmount) else this
    }
}

/**
 * "Your devotion to each color and each combination of colors is increased by [amount]" (Altar of
 * the Pantheon). Raises every devotion count (CR 700.5) its holder's controller has — devotion to
 * one color, to a combination, and to a chosen color alike — by [amount], once per count however
 * many colors it names, while the holder is on the battlefield face up. Per the Altar's ruling the
 * bonus survives the holder losing its abilities. Read where devotion is counted
 * (`DynamicAmountEvaluator`'s `DynamicAmount.DevotionTo` branch), so a Theros god's "isn't a
 * creature" threshold, Nykthos's mana and every "equal to your devotion" amount see it.
 *
 * It isn't a Rule 613 effect: `StaticAbilityHandler` stamps it as a marker on the printed card as
 * it enters, because devotion is read in the middle of projection (Layer 4, by the gods) — before
 * Layer 6 has assembled projected static abilities. Printed only; it cannot sit behind an
 * "as long as …" gate or be granted.
 *
 * @property amount How much each devotion count rises by (positive).
 */
@SerialName("ModifyDevotion")
@Serializable
data class ModifyDevotion(val amount: Int = 1) : StaticAbility {
    override val description: String =
        "Your devotion to each color and each combination of colors is increased by ${numberToWord(amount)}"
}

/**
 * Raise or lower the maximum hand size of a scoped set of players by a dynamic amount while the
 * holder is on the battlefield and has the ability — "Each opponent's maximum hand size is
 * reduced by seven" (Jin-Gitaxias, Core Augur). [amount] is signed: negative reduces, positive
 * increases.
 *
 * Read at cleanup by `com.wingedsheep.engine.core.MaximumHandSize` off each permanent's
 * *projected* static abilities, with [player] resolved relative to the holder's controller. It
 * joins [SetMaximumHandSize] and [NoMaximumHandSize] in CR 613.11 timestamp order: a later set
 * overrides an earlier reduction, and a player with no maximum hand size has nothing to modify.
 * The result is clamped to ≥ 0 after every effect has applied.
 *
 * @property player Whose maximum hand size changes, relative to the holder's controller.
 * @property amount The signed change (negative reduces).
 */
@SerialName("ModifyMaximumHandSize")
@Serializable
data class ModifyMaximumHandSize(
    val player: Player = Player.You,
    val amount: DynamicAmount
) : ProjectedStaticAbility {
    override val description: String
        get() {
            val whose = player.possessive.replaceFirstChar { it.uppercase() }
            val fixed = amount as? DynamicAmount.Fixed
            return when {
                fixed != null && fixed.amount < 0 -> "$whose maximum hand size is reduced by ${-fixed.amount}"
                fixed != null -> "$whose maximum hand size is increased by ${fixed.amount}"
                else -> "$whose maximum hand size is changed by ${amount.description}"
            }
        }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount !== amount) copy(amount = newAmount) else this
    }
}

/**
 * Reveal the first card the controller draws each turn.
 * Used for Primitive Etchings and similar "reveal as you draw" effects.
 *
 * The engine checks for this static ability during draws. When the controller
 * draws their first card of a turn and this ability is active, the drawn card
 * is revealed (a CardRevealedFromDrawEvent is emitted, naming every source whose
 * reveal applied). A `revealsFirstDraw` trigger is linked to its own source's reveal
 * (CR 607.1 — "this way"), so it fires only when its source is among them.
 *
 * @property yourTurnsOnly "the first card you draw on each of your turns" (Keranos, God of
 *   Storms): the reveal applies only while the controller is the active player.
 * @property optional "You may reveal the first card you draw each turn as you draw it" (God-Eternal
 *   Kefnet): the controller is asked as they draw it, before any later card of the same draw
 *   instruction. Declining means this source didn't reveal it, so its "this way" trigger doesn't
 *   fire — even if another source's mandatory reveal showed the card anyway.
 */
@SerialName("RevealFirstDrawEachTurn")
@Serializable
data class RevealFirstDrawEachTurn(
    val yourTurnsOnly: Boolean = false,
    val optional: Boolean = false
) : StaticAbility {
    override val description: String = buildString {
        append(if (optional) "You may reveal" else "Reveal")
        append(" the first card you draw ")
        append(if (yourTurnsOnly) "on each of your turns" else "each turn")
        if (optional) append(" as you draw it")
    }
}

/**
 * The controller wins the coin flips they make — their flips "come up heads and you win those
 * flips" (CR 705.3, an effect that dictates the result of a flip). Heads is modeled as a won flip
 * throughout the coin-flip plumbing, so this simply forces every affected flip to a win — even a
 * heads-or-tails flip that nobody would otherwise win.
 *
 * Queried by the coin-flip executors ([com.wingedsheep] `FlipCoinExecutor` / `FlipTwoCoinsExecutor` /
 * `FlipCoinsExecutor`) via `CoinFlipModifiers`; it is not a Rule 613 continuous effect, so it maps to
 * no layer (classified as no-op in `StaticAbilityHandler`) — mirroring [RevealFirstDrawEachTurn].
 *
 * @property firstFlipEachTurn When true (Edgar, King of Figaro's Two-Headed Coin — "the first time
 *   you flip one or more coins each turn"), only the controller's *first* coin-flip event of each
 *   turn is forced; later flips that turn are genuinely random. When false, every coin flip the
 *   controller makes is a win ("you win all coin flips").
 */
@SerialName("WinCoinFlips")
@Serializable
data class WinCoinFlips(
    val firstFlipEachTurn: Boolean = false,
) : StaticAbility {
    override val description: String =
        if (firstFlipEachTurn) {
            "The first time you flip one or more coins each turn, those coins come up heads and you win those flips"
        } else {
            "You win all coin flips"
        }
}

/**
 * Each coin the controller would flip is replaced by [coinsPerFlip] coins, all but one of which the
 * controller ignores — Krark's Thumb's "If you would flip a coin, instead flip two coins and ignore
 * one" (CR 614.1a — an "instead" effect is a replacement effect; this one changes *how a flip's
 * result is produced*, and the flip itself still
 * happens, so a "whenever you flip a coin" ability sees exactly one flip per replaced coin).
 *
 * Queried by the coin-flip executors (`FlipCoinExecutor` / `FlipTwoCoinsExecutor` /
 * `FlipCoinsExecutor` / `FlipCoinsUntilLossExecutor`) via `CoinFlipModifiers`, exactly like
 * [WinCoinFlips]; it is not a Rule 613 continuous effect, so it maps to no layer (classified as
 * no-op in `StaticAbilityHandler`).
 *
 * Three consequences of the Krark's Thumb rulings are load-bearing and are what make this a
 * *per-coin* replacement rather than a per-flip-event one:
 *
 * - **It replaces each individual coin, not the instruction.** "If an effect tells you to flip two
 *   coins, you don't flip four coins and ignore any two; you flip two coins, flip two coins, and
 *   then ignore one flip from each pair." So a `FlipCoinsEffect(5)` under one Thumb flips ten coins
 *   as five pairs and keeps one from each.
 * - **All the coins are flipped before any is ignored** — "You will know the results of all
 *   simultaneous flips before choosing which to ignore." The engine therefore flips the whole batch
 *   up front and only then asks, so the flipper always chooses with complete information.
 * - **Instances multiply.** A second Thumb replaces each of the first Thumb's coins in turn, so two
 *   Thumbs flip four coins per original flip and ignore three. `CoinFlipModifiers` multiplies
 *   [coinsPerFlip] across every source the flipper controls rather than summing them.
 *
 * A [WinCoinFlips] replacement that also applies makes every coin in the batch heads, which leaves
 * the flipper nothing to choose — the engine skips the prompt whenever a batch is unanimous.
 *
 * @property coinsPerFlip How many coins are flipped in place of each single coin. Two is the printed
 *   value (Krark's Thumb, and its silver-bordered twin Krark's Other Thumb); the parameter exists so
 *   a future "flip three coins and ignore two" needs no new type. Values below two leave flips alone.
 */
@SerialName("FlipAdditionalCoins")
@Serializable
data class FlipAdditionalCoins(
    val coinsPerFlip: Int = 2,
) : StaticAbility {
    override val description: String =
        "If you would flip a coin, instead flip $coinsPerFlip coins and ignore all but one"
}

/**
 * The die-roll replacement (CR 614.1a — an "instead" effect is a replacement effect): when the
 * controller would roll one or more dice, they roll that many plus [extraDice] instead and ignore
 * the [extraDice] lowest rolls — Pixie Guide's and Barbarian Class's "If you would roll one or more
 * dice, instead roll that many dice plus one and ignore the lowest roll."
 *
 * - **It replaces the instruction, not each die**: "roll two d6" becomes three d6 with the lowest
 *   one ignored, not two pairs.
 * - **Instances add.** The Barbarian Class ruling: with several, "you roll that many additional
 *   dice and ignore that many of the lowest rolls" — so the engine sums [extraDice] across every
 *   source the roller controls.
 * - **An ignored roll never happened** (CR 706.6): it triggers nothing and no effect reads it. The
 *   engine still reports it, flagged ignored, so the log shows what was really rolled. Ties for
 *   lowest need no choice — tied rolls are indistinguishable once only their result matters.
 *
 * Not a Rule 613 continuous effect: `RollDiceExecutor` queries it when it rolls.
 *
 * Closest type: [FlipAdditionalCoins] replaces each *coin* and lets the flipper choose which to
 * keep; dice replace the whole instruction and the kept rolls are fixed by their results.
 *
 * @property extraDice How many additional dice are rolled, and how many of the lowest are ignored.
 */
@SerialName("RollAdditionalDice")
@Serializable
data class RollAdditionalDice(
    val extraDice: Int = 1,
    /** A planar-only replacement ignores chosen dice, never numeric results. */
    val planarOnly: Boolean = false,
    /** A floating player grant. Its controller chooses a roll to ignore, then the grant expires. */
    val nextRollChosenByGrantor: Boolean = false,
) : StaticAbility {
    override val description: String =
        if (nextRollChosenByGrantor) "The next time this player rolls dice this turn, roll $extraDice more and you choose $extraDice to ignore"
        else if (planarOnly) "If you would roll one or more planar dice, roll $extraDice more and ignore $extraDice"
        else if (extraDice == 1) "If you would roll one or more dice, instead roll that many dice plus one and ignore the lowest roll"
        else "If you would roll one or more dice, instead roll that many dice plus $extraDice and ignore the $extraDice lowest rolls"
}

/**
 * Replaces land mana production when a land would produce two or more mana.
 * Used for Damping Sphere: "If a land is tapped for two or more mana, it produces {C} instead
 * of any other type and amount."
 *
 * This is a global replacement effect — it applies to all lands for all players.
 * The engine checks for this when resolving mana abilities from lands. If the mana ability
 * would add 2+ total mana, it instead adds only one colorless mana.
 * The ManaSolver also accounts for this when calculating available mana sources.
 *
 * The threshold is what sets it apart from [ReplaceLandManaColor] with `singleMana`, which replaces
 * every production, one mana included (Contamination).
 */
@SerialName("DampLandManaProduction")
@Serializable
data object DampLandManaProduction : StaticAbility {
    override val description: String = "If a land is tapped for two or more mana, it produces {C} instead of any other type and amount"
}

/**
 * Untap all permanents you control during each other player's untap step — Seedborn Muse — or,
 * with [duringStepsOf] = [Player.EachOpponent], during each *opponent's* untap step (Teferi, Who
 * Slows the Sunset's emblem; the two differ only for a teammate taking its own turn).
 *
 * The engine checks for this static ability during the untap step. When the active
 * player is not the controller of a permanent (or emblem) with this ability, all permanents
 * controlled by the ability's controller are untapped as well.
 *
 * @property duringStepsOf whose untap steps it acts in, relative to its controller:
 *     [Player.Each] (each other player's) or [Player.EachOpponent].
 */
@SerialName("UntapDuringOtherUntapSteps")
@Serializable
data class UntapDuringOtherUntapSteps(
    val duringStepsOf: Player = Player.Each
) : StaticAbility {
    init {
        require(duringStepsOf == Player.Each || duringStepsOf == Player.EachOpponent) {
            "UntapDuringOtherUntapSteps acts in each other player's or each opponent's untap step, not $duringStepsOf"
        }
    }

    override val description: String = "Untap all permanents you control during " +
        (if (duringStepsOf == Player.EachOpponent) "each opponent's" else "each other player's") + " untap step"
}

/**
 * "You draw a card during each opponent's draw step." (Teferi, Who Slows the Sunset's emblem.)
 * The draw-step sibling of [UntapDuringOtherUntapSteps]: a standing static, not a trigger — the
 * controller draws in that step right after the active player's turn-based draw, with no priority
 * between the two draws. Each instance draws one card, so two emblems draw two.
 *
 * Closest types: [UntapDuringOtherUntapSteps] acts on the untap step, not the draw step, and
 * [SkipStepOrPhase] removes a step's action rather than adding one; a draw *trigger* ("at the
 * beginning of each opponent's draw step, draw a card") would use the stack and give priority first.
 *
 * @property duringStepsOf whose draw steps it acts in, relative to its controller:
 *     [Player.Each] (each other player's) or [Player.EachOpponent].
 */
@SerialName("DrawDuringOtherDrawSteps")
@Serializable
data class DrawDuringOtherDrawSteps(
    val duringStepsOf: Player = Player.Each
) : StaticAbility {
    init {
        require(duringStepsOf == Player.Each || duringStepsOf == Player.EachOpponent) {
            "DrawDuringOtherDrawSteps acts in each other player's or each opponent's draw step, not $duringStepsOf"
        }
    }

    override val description: String = "You draw a card during " +
        (if (duringStepsOf == Player.EachOpponent) "each opponent's" else "each other player's") + " draw step"
}

/**
 * Untap permanents matching a filter you control during each other player's untap step.
 * Used for Ivorytusk Fortress (creatures with +1/+1 counters) and similar effects.
 *
 * The engine checks for this static ability during the untap step. When the active
 * player is not the controller of a permanent with this ability, permanents matching
 * the filter controlled by the ability's controller are untapped.
 */
@SerialName("UntapFilteredDuringOtherUntapSteps")
@Serializable
data class UntapFilteredDuringOtherUntapSteps(
    val filter: GameObjectFilter
) : StaticAbility {
    override val description: String = "Untap each ${filter.description} you control during each other player's untap step"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * Untap only the source permanent itself during each other player's untap step.
 * Used for Bender's Waterskin ("Untap this artifact during each other player's untap step")
 * and similar self-scoped untap permanents.
 *
 * The engine checks for this static ability during the untap step. When the active player is not
 * the controller of a permanent with this ability, only that single permanent untaps — unlike
 * [UntapDuringOtherUntapSteps], which untaps every permanent its controller controls.
 *
 * A [ProjectedStaticAbility]: the untap step reads it off each permanent's projected statics, so a
 * permanent that is *granted* it untaps just like one printed with it — Urban Burgeoning's
 * "Enchanted land has 'Untap this land during each other player's untap step'" is
 * `GrantStaticAbility(UntapSelfDuringOtherUntapSteps, Filters.EnchantedCreature)` — and a
 * permanent that loses all its abilities stops untapping.
 */
@SerialName("UntapSelfDuringOtherUntapSteps")
@Serializable
data object UntapSelfDuringOtherUntapSteps : ProjectedStaticAbility {
    override val description: String = "Untap this permanent during each other player's untap step"
}

/** An extra sacrifice for each matching symbol in a spell's mana cost or an activation cost. */
@Serializable
@SerialName("SacrificePerManaSymbol")
data class SacrificePerManaSymbol(val color: Color, val filter: GameObjectFilter) : ProjectedStaticAbility {
    override val description: String =
        "Spells and activated abilities cost an additional sacrifice of a ${filter.description} " +
            "for each {${color.symbol}} in their mana or activation cost"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility =
        copy(color = replacer.replaceColor(color), filter = filter.applyTextReplacement(replacer))
}

/** Replaces this permanent's normal untap with removing all counters of one kind (CR 614). */
@SerialName("ReplaceUntapWithCounterRemoval")
@Serializable
data class ReplaceUntapWithCounterRemoval(val counterType: CounterType) : ProjectedStaticAbility {
    override val description: String =
        "If this permanent would untap during its controller's untap step, remove all ${counterType.printed} counters from it instead"
}

/**
 * Caps how many permanents matching [filter] a player may untap during their own untap step
 * (CR 502.3 — "effects can keep one or more of a player's permanents from untapping"). A global
 * restriction: it applies to every player's untap step, regardless of who controls the source.
 *
 * The active player still chooses *which* of the matching permanents untap: during the untap step
 * the engine lets the player keep at least `(matching that would untap − max)` of them tapped, so
 * no more than [max] ever untap. With fewer than [max] matching permanents tapped, the cap is
 * inert. Multiple copies do not stack to a lower cap unless they name a smaller [max]; the most
 * restrictive applies per filter.
 *
 * Used by Damping Field — "Players can't untap more than one artifact during their untap steps"
 * (`filter = GameObjectFilter.Artifact`, `max = 1`).
 *
 * [players] narrows whose untap steps are capped, resolved relative to the source's controller
 * (default [Player.Each], the global cap). Dovin Baan's emblem — "Your opponents can't untap more
 * than two permanents during their untap steps" — is `players = Player.EachOpponent`, `max = 2`
 * over `GameObjectFilter.Permanent`; the engine reads caps on emblems as well as permanents.
 *
 * `max = 0` is the global "[filter] don't untap during their controllers' untap steps" (Meekstone:
 * creatures with power 3 or greater). With nothing to choose, the engine drops the matching
 * permanents from the untap without a prompt. Unlike a layer-6 `DOESNT_UNTAP` grant, the filter is
 * read at the untap step over the final projected state, so a power filter sees layer-7 changes.
 */
@SerialName("UntapLimitPerStep")
@Serializable
data class UntapLimitPerStep(
    val filter: GameObjectFilter,
    val max: Int,
    val players: Player = Player.Each,
    /** Each affected player chooses one type exempt from this cap before untapping. */
    val exceptChosenType: List<CardType> = emptyList(),
) : StaticAbility {
    init {
        require(exceptChosenType.isEmpty() || max == 0) { "Type selection requires an untap prohibition" }
    }
    override val description: String = when {
        exceptChosenType.isNotEmpty() -> "Each player chooses a type during their untap step " +
            "(${exceptChosenType.joinToString { it.displayName }}). Only permanents of that type can untap."
        max == 0 -> "${filter.description} don't untap during their controllers' untap steps"
        players == Player.Each -> "Players can't untap more than $max ${filter.description} during their untap steps"
        else -> "${players.description.replaceFirstChar { it.uppercase() }} can't untap more than $max " +
            "${filter.description} during their untap steps"
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * A static loyalty-activation permission for permanents matching [filter] — the battlefield
 * counterpart of [com.wingedsheep.sdk.scripting.effects.GrantLoyaltyActivationPermissionEffect],
 * relaxing one or both halves of CR 606.3 for as long as its source's ability applies:
 *
 * - [times] raises the count half: the maximum loyalty activations each turn. Oath of Teferi:
 *   `LoyaltyActivationPermission(times = 2)` over its default planeswalkers you control;
 *   `GameObjectFilter.Any.sourceItself()` expresses Urza, Planeswalker's self-only permission.
 *   Multiple permissions take the largest [times], never their sum.
 * - [instantSpeed] lifts the timing half: activate any time you could cast an instant. The
 *   Wandering Emperor wraps `LoyaltyActivationPermission(GameObjectFilter.Any.sourceItself(),
 *   instantSpeed = true)` in a [ConditionalStaticAbility] on `Conditions.SourceEnteredThisTurn`.
 *
 * Neither axis changes loyalty costs or activation prohibitions.
 */
@SerialName("LoyaltyActivationPermission")
@Serializable
data class LoyaltyActivationPermission(
    val filter: GameObjectFilter = GameObjectFilter.Planeswalker.youControl(),
    val instantSpeed: Boolean = false,
    val times: Int = 1,
) : StaticAbility {
    init {
        require(times >= 1) { "LoyaltyActivationPermission.times must be at least 1, was $times" }
        require(instantSpeed || times >= 2) {
            "LoyaltyActivationPermission must lift timing or allow at least two activations"
        }
    }

    override val description: String
        get() = buildString {
            append("You may activate loyalty abilities of ${filter.description}")
            if (times >= 2) append(if (times == 2) " twice each turn" else " $times times each turn")
            if (instantSpeed) append(" any time you could cast an instant")
            if (times >= 2) append(" rather than only once")
        }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val replaced = filter.applyTextReplacement(replacer)
        return if (replaced !== filter) copy(filter = replaced) else this
    }
}

/**
 * Whether [AdditionalETBOrLTBTriggers] watches the entering side, the leaving side, or both
 * of a permanent's battlefield transit.
 */
@Serializable
enum class BattlefieldDirection {
    /** Permanent entered the battlefield (`ZoneChangeEvent.toZone == Zone.BATTLEFIELD`). */
    @SerialName("Entering")
    ENTERING,

    /** Permanent left the battlefield (`ZoneChangeEvent.fromZone == Zone.BATTLEFIELD`). */
    @SerialName("Leaving")
    LEAVING
}

/**
 * When a permanent matching [filter] crosses the battlefield boundary in one of [directions],
 * triggered abilities of permanents controlled by this ability's controller that fired from
 * that event trigger an additional time per copy. CR 603.2d ("An ability may state that a
 * triggered ability triggers additional times").
 *
 * Models the Panharmonicon family (entering only) and, with `LEAVING` added, Gandalf-the-White-
 * style "entering or leaving the battlefield" doublers. Concrete shapes:
 *  - Panharmonicon — `filter = GameObjectFilter.Any` (creature/artifact only in oracle text;
 *    use a composed filter), default `mustBeYouControl = true`, default `directions = {ENTERING}`.
 *  - Naban, Dean of Iteration — `filter = Creature.withSubtype("Wizard")`, default flags.
 *  - Traveling Chocobo — `filter = Land or Creature.withSubtype("Bird")`, default flags.
 *  - Starfield Vocalist — `filter = GameObjectFilter.Any`, `mustBeYouControl = false`.
 *  - Gandalf the White — `filter = Artifact or Any.legendary()`, `mustBeYouControl = false`,
 *    `directions = setOf(ENTERING, LEAVING)`.
 *
 * @property filter Which permanent's entering/leaving counts as the "cause" event.
 * @property mustBeYouControl When true (default), the cause permanent must be controlled by
 *   this ability's controller — matches the typical "X you control entering" wording. Set to
 *   false when the oracle text omits the "under your control" restriction on the cause
 *   permanent (Starfield Vocalist, Gandalf the White). The triggered ability's source permanent
 *   is always required to be controlled by this ability's controller regardless of this flag —
 *   that part is the "of a permanent you control" half of the oracle text and isn't optional.
 * @property directions Which transit directions are watched. Defaults to `{ENTERING}` (the
 *   Panharmonicon shape). Add `LEAVING` to cover "entering or leaving the battlefield" wording
 *   (Gandalf the White) or stand-alone "leaves the battlefield" doublers.
 *
 * Multiple copies are additive: N copies add N extra firings of each affected trigger.
 */
@SerialName("AdditionalETBOrLTBTriggers")
@Serializable
data class AdditionalETBOrLTBTriggers(
    val filter: GameObjectFilter,
    val mustBeYouControl: Boolean = true,
    val directions: Set<BattlefieldDirection> = setOf(BattlefieldDirection.ENTERING),
    override val description: String = "Triggered abilities trigger an additional time"
) : StaticAbility {
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * If a triggered ability of a permanent matching [sourceFilter] you control triggers,
 * it triggers an additional time.
 *
 * Models Twinflame Travelers ("If a triggered ability of another Elemental you control
 * triggers, it triggers an additional time") and similar effects that double *all* triggers
 * (not just ETB) for a filtered group of permanents.
 *
 * The duplicated trigger inherits the original's source, controller, and trigger context,
 * so it resolves identically to the original — players choose new targets independently
 * for each copy.
 *
 * Multiple copies are additive: N copies cause N+1 total firings.
 *
 * @property sourceFilter Which permanents' triggers get doubled (matched via projected state).
 * @property excludeSelf When true, the static ability's own source is excluded from the filter
 *   (matches the "another" wording in oracle text). Defaults to true.
 * @property alsoSource When true, the doubler *also* doubles its own source's triggered abilities,
 *   independently of [sourceFilter]/[excludeSelf]. Used for "a triggered ability of ~ **or** …"
 *   wordings where the source itself is one of the doubled objects (Cloud, Midgar Mercenary:
 *   "a triggered ability of Cloud or an Equipment attached to it"). Defaults to false.
 * @property condition Optional gate evaluated against the doubler source; the whole ability applies
 *   only while it holds ("As long as Cloud is equipped, …"). A `null` condition always applies.
 */
@SerialName("AdditionalSourceTriggers")
@Serializable
data class AdditionalSourceTriggers(
    val sourceFilter: GameObjectFilter,
    val excludeSelf: Boolean = true,
    val alsoSource: Boolean = false,
    val cause: AbilityTriggerCause? = null,
    val condition: Condition? = null,
    override val description: String = "If a triggered ability of another permanent matching the filter you control triggers, it triggers an additional time"
) : StaticAbility {
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newSourceFilter = sourceFilter.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newSourceFilter === sourceFilter && newCondition === condition) this
        else copy(sourceFilter = newSourceFilter, condition = newCondition)
    }
}

/**
 * If a creature matching [attackerFilter] attacking causes a triggered ability of a permanent
 * you control to trigger, that ability triggers an additional time.
 *
 * This is the "attack-cause" analogue of [AdditionalETBOrLTBTriggers]: instead of doubling triggers
 * caused by a permanent entering the battlefield, it doubles triggers caused by a creature being
 * declared as an attacker (the attackers-declared event). Models Windcrag Siege's Mardu mode:
 * "If a creature attacking causes a triggered ability of a permanent you control to trigger, that
 * ability triggers an additional time."
 *
 * Only triggers belonging to permanents controlled by this ability's controller are doubled, and
 * only triggers that fired from the same attackers-declared event (their triggering entity is one
 * of the declared attackers matching [attackerFilter]). The duplicated trigger inherits the
 * original's source, controller, and triggering attacker, so players choose new targets
 * independently for each copy.
 *
 * [attackerFilter] restricts which attacking creatures cause the doubling. Defaults to
 * [GameObjectFilter.Any] — any creature attacking, matching Windcrag Siege's unrestricted wording.
 *
 * Multiple copies are additive: N copies add N extra firings of each affected trigger.
 */
@SerialName("AdditionalAttackTriggers")
@Serializable
data class AdditionalAttackTriggers(
    val attackerFilter: GameObjectFilter = GameObjectFilter.Any,
    override val description: String = "If a creature attacking causes a triggered ability of a permanent you control to trigger, that ability triggers an additional time"
) : StaticAbility {
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = attackerFilter.applyTextReplacement(replacer)
        return if (newFilter !== attackerFilter) copy(attackerFilter = newFilter) else this
    }
}

/**
 * If you casting or copying a spell matching [spellFilter] causes a triggered ability of a permanent
 * you control to trigger, that ability triggers an additional time (CR 603.2d). The **cast-cause**
 * analogue of [AdditionalAttackTriggers]: models Veyran, Voice of Duality ("If you casting or copying
 * an instant or sorcery spell causes a triggered ability of a permanent you control to trigger, that
 * ability triggers an additional time").
 *
 * Only spell-cast/spell-copied triggered abilities are doubled ("whenever you cast …", magecraft's
 * "cast or copy", prowess, "your second spell each turn") — and only when the spell that caused them
 * matches [spellFilter] and was cast or copied by the doubler's controller (a copy counts as copied
 * by the player who controls it, CR 707.10). A "whenever you cast a spell" ability doubles when that
 * spell is an instant or sorcery even though the ability itself doesn't care about the spell's type.
 * The triggered ability must belong to a permanent the doubler's controller controls — a spell's own
 * "when you cast this spell" ability isn't a permanent's.
 *
 * Multiple copies are additive: N copies add N extra firings of each affected trigger.
 */
@SerialName("AdditionalCastOrCopyTriggers")
@Serializable
data class AdditionalCastOrCopyTriggers(
    val spellFilter: GameObjectFilter = GameObjectFilter.InstantOrSorcery,
    override val description: String =
        "If you casting or copying an instant or sorcery spell causes a triggered ability of a permanent you control to trigger, that ability triggers an additional time"
) : StaticAbility {
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = spellFilter.applyTextReplacement(replacer)
        return if (newFilter !== spellFilter) copy(spellFilter = newFilter) else this
    }
}

/**
 * If you gaining life causes a triggered ability of a permanent you control to trigger, that ability
 * triggers an additional time (CR 603.2d) — Dr. Beverly Crusher. The **life-gain-cause** analogue of
 * [AdditionalCastOrCopyTriggers] and [AdditionalAttackTriggers]: neither takes this axis — their
 * cause is a spell or an attacking creature (an object filter), while the cause here is a player
 * event with nothing to filter, so it carries no parameters, like [AdditionalDungeonRoomTriggers].
 *
 * Only life-gain triggered abilities ("whenever you gain life", "whenever a player gains life",
 * "… for the first time each turn") are doubled, and only for a life-gain event of the doubler's
 * controller — an opponent gaining life never doubles. The triggered ability must belong to a
 * permanent the doubler's controller controls. Multiple copies are additive: N copies add N extra
 * firings of each affected trigger.
 */
@SerialName("AdditionalLifeGainTriggers")
@Serializable
data object AdditionalLifeGainTriggers : StaticAbility {
    override val description: String =
        "If you gaining life causes a triggered ability of a permanent you control to trigger, that ability triggers an additional time"
}

/**
 * If matching damage causes a triggered ability of a permanent you control to trigger, that ability
 * triggers an additional time (CR 603.2d). The **damage-cause** analogue of
 * [AdditionalAttackTriggers] and [AdditionalDeathTriggers]; neither takes this axis, because damage
 * has two ends to match (what deals it and what is dealt it) plus a combat/noncombat kind.
 *
 * - "a creature you control dealing combat damage to a player" (Felix Five-Boots) is
 *   `AdditionalDamageTriggers(sourceFilter = Creature.youControl(), recipient = Recipient.AnyPlayer,
 *   damageType = DamageType.Combat)`.
 * - "a creature you control being dealt damage" (Wayta, Trainer Prodigy) is
 *   `AdditionalDamageTriggers(recipient = Recipient.CreatureYouControl)`.
 *
 * [sourceFilter] `null` means any source. Both ends are read as they were when the damage was dealt
 * (CR 603.10) and relative to this ability's controller. Only abilities that trigger on the damage
 * itself are doubled, not ones that trigger on its results, such as life gained from lifelink.
 * Multiple copies are additive: N copies add N extra firings of each affected trigger.
 */
@SerialName("AdditionalDamageTriggers")
@Serializable
data class AdditionalDamageTriggers(
    val sourceFilter: GameObjectFilter? = null,
    val recipient: Recipient = Recipient.Any,
    val damageType: DamageType = DamageType.Any,
) : StaticAbility {
    override val description: String
        get() {
            val damage = if (damageType == DamageType.Any) "damage" else "${damageType.description} damage"
            val cause = when {
                sourceFilter == null -> "${recipient.description} being dealt $damage"
                recipient == Recipient.Any -> "${sourceFilter.description} dealing $damage"
                else -> "${sourceFilter.description} dealing $damage to ${recipient.description}"
            }
            return "If $cause causes a triggered ability of a permanent you control to trigger, " +
                "that ability triggers an additional time"
        }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newSource = sourceFilter?.applyTextReplacement(replacer)
        val newRecipient = recipient.applyTextReplacement(replacer)
        return if (newSource === sourceFilter && newRecipient === recipient) this
        else copy(sourceFilter = newSource, recipient = newRecipient)
    }
}

/**
 * Room abilities of dungeons you own trigger an additional time (CR 603.2d, 309.4c) — Hama Pashar,
 * Ruin Seeker. The **room-ability** analogue of [AdditionalSourceTriggers]: a dungeon's room abilities
 * trigger from the command zone, where no permanent filter can reach their source, so the scope is
 * fixed — every room ability whose dungeon card is owned by this ability's controller (including the
 * Undercity reached by taking the initiative).
 *
 * Multiple copies are additive: N copies add N extra firings of each room ability.
 */
@SerialName("AdditionalDungeonRoomTriggers")
@Serializable
data object AdditionalDungeonRoomTriggers : StaticAbility {
    override val description: String = "Room abilities of dungeons you own trigger an additional time"
}

/**
 * If a creature dying causes a triggered ability within the doubler's *scope* to trigger, that
 * ability triggers an additional time. The **death-cause** analogue of [AdditionalAttackTriggers]:
 * where that doubles triggers caused by an attack being declared, this doubles triggers caused by a
 * creature being put into a graveyard from the battlefield (CR 603.2d, CR 700.4 "dies").
 *
 * Concrete shapes:
 *  - **Teysa Karlov** ("If a creature dying causes a triggered ability of a permanent you control to
 *    trigger, that ability triggers an additional time") ->
 *    `AdditionalDeathTriggers(permanentsYouControl = GameObjectFilter.Any)`.
 *  - **The Masamune** ("Equipped creature has 'If a creature dying causes a triggered ability of
 *    this creature or an emblem you own to trigger, that ability triggers an additional time.'") ->
 *    modelled as an equipment-level doubler scoped to the attached creature and emblems:
 *    `AdditionalDeathTriggers(attachedCreature = true, includeEmblems = true)`.
 *
 * Only the *death/leave-the-battlefield* triggered abilities of scoped sources are doubled - those
 * that respond to a creature being put into a graveyard from the battlefield ("dies", "leaves the
 * battlefield" by dying). Abilities that respond to the *event that caused* the death (e.g. "whenever
 * you sacrifice a creature") are **not** doubled, per the printed rulings.
 *
 * Multiple copies are additive: N doublers add N extra firings of each affected trigger (N+1 total).
 *
 * Leaves-the-battlefield abilities look back in time (CR 603.10a): a scoped source that left the
 * battlefield in the same event — including the dying creature itself — is judged by its last-known
 * information, and a doubler that left in the same event still applies (Drivnod, Carnage Dominus
 * rulings).
 *
 * @property attachedCreature When true, the scope includes the creature this permanent is attached
 *   to ("this creature" on an Equipment/Aura). Resolved via the doubler source's attachment.
 * @property permanentsYouControl When non-null, the scope includes battlefield permanents the
 *   doubler's controller controls whose projected state matches this filter (Teysa: `Any`).
 * @property includeEmblems When true, the scope also includes emblems owned by the doubler's
 *   controller ("an emblem you own"). No emblem in the engine currently carries a *triggered*
 *   ability (emblems are modelled as static floating effects), so this clause is presently inert
 *   but faithfully modelled and honoured by the detector should a triggered-ability emblem land.
 *
 * The "cause" is always **a creature dying** (a creature being put into a graveyard from the
 * battlefield, continuous effects included - an animated land that dies counts), the printed wording
 * of every card using this ability, so it isn't parameterised.
 */
@SerialName("AdditionalDeathTriggers")
@Serializable
data class AdditionalDeathTriggers(
    val attachedCreature: Boolean = false,
    val permanentsYouControl: GameObjectFilter? = null,
    val includeEmblems: Boolean = false,
    override val description: String =
        "If a creature dying causes a triggered ability of a permanent you control to trigger, that ability triggers an additional time"
) : StaticAbility {
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newControlled = permanentsYouControl?.applyTextReplacement(replacer)
        return if (newControlled !== permanentsYouControl) copy(permanentsYouControl = newControlled) else this
    }
}

/**
 * You may play additional lands on each of your turns (CR 305.2 — a continuous effect that
 * increases the number of lands a player can play). Used for permanents like Hugs, Grisly Guardian
 * and Oracle of Mul Daya; with [affected] = [Player.Each] it is the symmetric "each player may play
 * an additional land on each of their turns" of Rites of Flourishing and Ghirapur Orrery.
 *
 * This is a continuous effect — the bonus applies as long as the permanent is on the
 * battlefield. If the permanent enters mid-turn, the extra land drop is immediately
 * available. If it leaves, the bonus is immediately lost.
 *
 * Multiple copies are additive: two copies yield two additional land drops.
 *
 * A null [count] is "any number of lands" (Fastbond) — not a large constant, so it never
 * overflows when summed with the turn's base drop or other grants; once any applicable grant is
 * unlimited the player's land plays are unbounded for as long as it applies.
 *
 * @property count The number of additional land drops granted each turn (default 1); null for
 *   "any number of lands"
 * @property affected Who gets the extra drops, relative to the source's controller: [Player.You]
 *   (default), [Player.Each], or [Player.EachOpponent].
 *
 * A [ProjectedStaticAbility], read off the holder's projected statics — so one gained from a
 * resolved effect (Nog, Ambitious Cadet) or a [GrantStaticAbility] counts like a printed one, and
 * "you" is the holder's controller.
 */
@SerialName("GrantAdditionalLandDrop")
@Serializable
data class GrantAdditionalLandDrop(
    val count: Int? = 1,
    val affected: Player = Player.You
) : ProjectedStaticAbility {
    init {
        require(count == null || count > 0) { "GrantAdditionalLandDrop.count must be positive or null, was $count" }
        require(affected == Player.You || affected == Player.Each || affected == Player.EachOpponent) {
            "GrantAdditionalLandDrop.affected must be You, Each, or EachOpponent, was $affected"
        }
    }

    override val description: String = run {
        val lands = when (count) {
            null -> "any number of lands"
            1 -> "an additional land"
            else -> "$count additional lands"
        }
        when (affected) {
            Player.Each -> "Each player may play $lands on each of their turns"
            Player.EachOpponent -> "Each opponent may play $lands on each of their turns"
            else -> "You may play $lands on each of your turns"
        }
    }
}

/**
 * If a source you control would deal noncombat damage to an opponent or a permanent
 * an opponent controls, it deals that much damage plus the bonus amount instead.
 *
 * Used for Artist's Talent Level 3 and similar "noncombat damage amplification" effects.
 * This is a static ability on a permanent — the bonus applies as long as the permanent
 * is on the battlefield with this ability active.
 *
 * @property bonusAmount The flat bonus to add to noncombat damage dealt to opponents
 */
@SerialName("NoncombatDamageBonus")
@Serializable
data class NoncombatDamageBonus(
    val bonusAmount: Int,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val excludeSelf: Boolean = false,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val opponentsOnly: Boolean = true,
) : StaticAbility {
    override val description: String = buildString {
        append(if (excludeSelf) "If another" else "If a")
        append(" source you control would deal noncombat damage to ")
        append(if (opponentsOnly) "an opponent or a permanent an opponent controls" else "a permanent or player")
        append(", it deals that much damage plus $bonusAmount instead")
    }
}

/**
 * The controller may activate equip abilities any time they could cast an instant
 * (instant-speed equip). Equip is normally sorcery-speed (CR 702.6e); this lifts the
 * timing restriction for the controller's equip activations.
 *
 * Wrap in [ConditionalStaticAbility] for a gated grant — Forge Anew uses
 * `ConditionalStaticAbility(IsYourTurn, EquipAbilitiesAtInstantSpeed)` for its
 * "During your turn, …" clause. Leonin Shikari-style unconditional grants use it bare.
 */
@SerialName("EquipAbilitiesAtInstantSpeed")
@Serializable
data object EquipAbilitiesAtInstantSpeed : StaticAbility {
    override val description: String = "You may activate equip abilities any time you could cast an instant"
}

/**
 * The controller may pay {0} rather than the equip cost of the first equip ability they activate
 * each turn (Kíli the Resourceful; Forge Anew narrows the usable timing to its controller's turns).
 * The {0} is an alternative cost for the activation and replaces the entire equip cost, including
 * nonmana parts. The engine
 * tracks the activation count via the per-turn `EquipActivationsThisTurnComponent`.
 */
@SerialName("FreeFirstEquipEachTurn")
@Serializable
data object FreeFirstEquipEachTurn : StaticAbility {
    override val description: String = "You may pay {0} rather than pay the equip cost of the first equip ability you activate each turn"
}

/**
 * The controller may pay {0} rather than the [kind] cost of the first [kind] ability they activate each
 * turn. Advancing the Spirit's "during each of your turns" wraps it in a [ConditionalStaticAbility]
 * with `Conditions.IsYourTurn`.
 *
 * The {0} replaces the mana in the cost, before taxes and reductions; other costs are still paid.
 * `ActivateAbility.payPrintedCost` declines it. Either way the activation is the turn's first, and so
 * is one made before this permission existed (`PermanentAbilitiesActivatedThisTurnComponent`).
 */
@SerialName("FreeFirstOnceOnlyAbilityEachTurn")
@Serializable
data class FreeFirstOnceOnlyAbilityEachTurn(val kind: OnceOnlyAbilityKind) : StaticAbility {
    override val description: String =
        "You may pay {0} rather than pay the ${kind.displayName} cost of the first ${kind.displayName} ability you activate each turn"
}

/**
 * The controller may pay {0} rather than pay the cycling costs of the cards they cycle — New
 * Perspectives' "As long as you have seven or more cards in hand, you may pay {0} rather than pay
 * cycling costs", gated with a [ConditionalStaticAbility]. Typecycling is cycling (CR 702.29e), so
 * it is free too, as is cycling granted by another permanent.
 *
 * The {0} is an alternative cost for the activation (CR 601.2f via CR 602.2b): it replaces the
 * printed cycling cost, and cost increases and reductions still apply on top of it — a Tithe Taker
 * tax makes the cycle cost {1}. A cycling cost with {X} is cycled free with X = 0 (an alternative
 * cost without X sets X to 0, CR 107.3); announcing a larger X opts out of the {0} and pays the
 * printed cost.
 *
 * Not [FreeFirstEquipEachTurn] — that is a once-each-turn permission keyed to equip abilities and
 * the per-turn equip counter; not [ReduceActivatedAbilityCost] — a generic-mana reduction can't
 * remove coloured pips, and it isn't an alternative cost.
 */
@SerialName("FreeCyclingCosts")
@Serializable
data object FreeCyclingCosts : StaticAbility {
    override val description: String = "You may pay {0} rather than pay cycling costs"
}

/**
 * The controller may pay {0} rather than pay the [keyword] cost of a payment that keyword's own
 * ability asks for — Thick-Skinned Goblin's "You may pay {0} rather than pay the echo cost for
 * permanents you control". The engine reads it where a [com.wingedsheep.sdk.scripting.effects.PayOrSufferEffect]
 * whose `keyword` is [keyword] resolves — today only `echo(…)` marks its payment, so another
 * keyword here has nothing to waive — and offers the payer three answers: the printed cost, {0},
 * or not paying (Thick-Skinned Goblin ruling, 2006-09-25). Paying {0} *is* paying that cost, so
 * "when this creature's echo cost is paid" (Shah of Naar Isle) triggers either way.
 *
 * "For permanents you control" is the payer's scope, not an extra filter: an upkeep keyword cost
 * (echo) is only ever paid by the controller of the permanent whose ability asks for it, so the
 * grant is checked against the payer. Gate it with a [ConditionalStaticAbility] for an "as long as".
 *
 * Not [FreeCyclingCosts] — cycling is an activated ability the legal-action enumerator prices
 * before activation (and it is no [Keyword]); this is a payment asked for while an ability
 * resolves. Not [FreeFirstEquipEachTurn] — a once-each-turn waiver of an activation cost.
 */
@SerialName("FreeKeywordCosts")
@Serializable
data class FreeKeywordCosts(val keyword: Keyword) : StaticAbility {
    override val description: String = when (keyword) {
        Keyword.ECHO -> "You may pay {0} rather than pay the echo cost for permanents you control"
        else -> "You may pay {0} rather than pay ${keyword.displayName.lowercase()} costs"
    }
}

/**
 * The controller's equip abilities cost [amount] generic mana less to activate (Éowyn, Lady of
 * Rohan: "Equip abilities you activate cost {1} less to activate"). The engine keys this off
 * `ActivatedAbility.isEquipAbility` and reduces only the generic portion of the equip cost,
 * floored at {0}; colored pips are unaffected. Multiple sources stack additively.
 *
 * Controller-scoped: it applies to every equip ability the controller of the granting permanent
 * activates, regardless of which permanent bears the equip ability. Gate it with a
 * [ConditionalStaticAbility] for a "during your turn"-style restriction.
 *
 * When [targetFilter] is set, the reduction applies only to equip abilities whose target matches
 * it, evaluated relative to the permanent bearing this static ability — "Equip abilities you
 * activate **that target ~** cost {N} less" (Cloud, Planet's Champion:
 * `GameObjectFilter.Any.sourceItself()`) or "**that target enchanted creature**" (Strong Back:
 * `GameObjectFilter.Creature.attachedToBySource()`). At payment time the exact target is known and
 * the reduction applies only when it matches; at enumeration time (before the target is chosen) the
 * discounted cost is offered optimistically whenever a creature the controller controls matches, so
 * the ability is never withheld for want of the discount.
 */
@SerialName("ReduceEquipCost")
@Serializable
data class ReduceEquipCost(
    val amount: Int,
    /** Only equip abilities targeting a permanent matching this filter (relative to the bearer); null = any. */
    val targetFilter: GameObjectFilter? = null,
    /**
     * When true, the reduction applies only to the equip abilities of the permanent bearing this
     * static — "This Equipment's equip abilities cost {amount} less to activate" (Firion, Wild Rose
     * Warrior's token) — rather than every equip ability the controller activates (Éowyn). Scoped
     * at the reduction site by matching the grant's bearer against the equip ability's source.
     */
    val onlyOwnEquip: Boolean = false,
    /**
     * When true, the reduction skips the equip abilities of the permanent bearing this static —
     * "Equip abilities you activate of **other** Equipment cost {amount} less to activate"
     * (Bladehold War-Whip). The mirror of [onlyOwnEquip], matched at the same reduction site.
     */
    val onlyOtherEquip: Boolean = false
) : StaticAbility {
    init {
        require(!(onlyOwnEquip && onlyOtherEquip)) { "onlyOwnEquip and onlyOtherEquip are mutually exclusive" }
    }

    override val description: String = when {
        onlyOwnEquip -> "This permanent's equip abilities cost {$amount} less to activate"
        onlyOtherEquip -> "Equip abilities you activate of other Equipment cost {$amount} less to activate"
        targetFilter != null ->
            "Equip abilities you activate that target ${describeTarget(targetFilter)} cost {$amount} less to activate"
        else -> "Equip abilities you activate cost {$amount} less to activate"
    }

    // `sourceItself()` describes as a bare predicate ("this"); name the bearer instead.
    private fun describeTarget(filter: GameObjectFilter): String =
        if (filter == GameObjectFilter.Any.sourceItself()) "this permanent" else filter.description

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newTargetFilter = targetFilter?.applyTextReplacement(replacer)
        return if (newTargetFilter === targetFilter) this else copy(targetFilter = newTargetFilter)
    }
}

/**
 * Marked damage isn't removed from this permanent during cleanup steps — an exception to the
 * CR 514.2 turn-based action that normally removes all marked damage. Models Ancient
 * Adamantoise ("Damage isn't removed from this creature during cleanup steps"), whose damage
 * accumulates turn over turn until it becomes lethal.
 *
 * This is a *turn-based read*, not a Rule 613 continuous effect: the cleanup step consults it
 * directly (see [com.wingedsheep.engine.core.CleanupPhaseManager]) rather than projecting a
 * component. Only the CR 514.2 cleanup removal is suppressed — other damage-removal effects
 * (regeneration, "remove all damage") still work, per the card's ruling.
 */
@SerialName("DamagePersistsThroughCleanup")
@Serializable
data object DamagePersistsThroughCleanup : StaticAbility {
    override val description: String = "Damage isn't removed from this permanent during cleanup steps"
}

/** Reveal each draw of the opponent chosen as this permanent entered. */
@SerialName("RevealChosenOpponentDraws")
@Serializable
data object RevealChosenOpponentDraws : StaticAbility {
    override val description: String = "The chosen player reveals each card they draw"
}
