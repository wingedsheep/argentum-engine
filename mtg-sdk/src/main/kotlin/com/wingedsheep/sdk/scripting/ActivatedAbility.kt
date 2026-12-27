package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.manaCostOrNull
import com.wingedsheep.sdk.scripting.effects.AttachEquipmentEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.UnattachEquipmentEffect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import com.wingedsheep.sdk.scripting.util.numberToWord
import com.wingedsheep.sdk.scripting.util.pluralNounPhrase
import com.wingedsheep.sdk.scripting.util.quantify
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.ManaColorSet
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

/**
 * An activated ability is an ability that a player can activate by paying a cost.
 * Format: "[Cost]: [com.wingedsheep.sdk.scripting.effects.Effect]"
 */
@Serializable
data class ActivatedAbility(
    /**
     * Always written: with `encodeDefaults = false` kotlinx decides whether to skip a field by
     * re-evaluating its default, which here would mint an id (and fail outside a card scope) on
     * every encode.
     */
    @OptIn(ExperimentalSerializationApi::class)
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    val id: AbilityId = AbilityId.next(),
    val cost: AbilityCost,
    val effect: Effect,
    val targetRequirements: List<TargetRequirement> = emptyList(),
    val timing: TimingRule = TimingRule.InstantSpeed,
    val restrictions: List<ActivationRestriction> = emptyList(),
    val isManaAbility: Boolean = false,
    val isPlaneswalkerAbility: Boolean = false,
    /**
     * True for the equip ability synthesized by [com.wingedsheep.sdk.dsl.CardBuilder.equipAbility].
     * Lets the engine recognise equip activations for permissions that key off them — e.g.
     * "you may activate equip abilities any time you could cast an instant" (instant-speed equip)
     * and "the first equip ability you activate each turn costs {0}" (Forge Anew).
     */
    val isEquipAbility: Boolean = false,
    /**
     * The quality of an "Equip [quality]" variant (CR 702.6c) — `"Human"` for Dúnedain Blade's
     * *Equip Human {1}*, `"worthy"` for Mjölnir, Hammer of Thor. Null for a plain equip ability and
     * for everything that isn't one.
     *
     * Wording only: the rules half is the [targetRequirements] filter, which is what decides legal
     * targets. This exists so [describeWithCost] can render the printed "Equip [quality] [cost]"
     * line instead of the generated "[cost]: Attach this equipment to …", *and* keep doing so when a
     * cost reduction rewrites the cost — which a static `descriptionOverride` could not.
     */
    val equipQuality: String? = null,
    /**
     * True for the fortify ability synthesized by [com.wingedsheep.sdk.dsl.CardBuilder.fortifyAbility]
     * — CR 702.67a's "Fortify [cost]", the Fortification analog of equip (CR 301.6). Kept apart from
     * [isEquipAbility] on purpose: fortify is a distinct keyword, so nothing that keys off *equip*
     * abilities (instant-speed equip, equip cost reductions, Forge Anew's free first equip, "spend
     * this mana only to activate equip abilities") reaches it. Its only reader is [describeWithCost],
     * which renders the printed "Fortify {3}" line.
     */
    val isFortifyAbility: Boolean = false,
    val activateFromZone: Zone = Zone.BATTLEFIELD,
    /**
     * Count this ability's activations for the turn even though no [restrictions] entry needs the
     * tally. The engine only bookkeeps activations for abilities gated by `OncePerTurn` /
     * `MaxPerTurn`, because that is all anything used to read; Fallen Empires' burnout mana
     * creatures (Farrelite Priest, Initiates of the Ebon Hand) read the count *without* being
     * limited by it — "{1}: Add {W}. If this ability has been activated four or more times this
     * turn, sacrifice this creature at the beginning of the next end step." (the Initiates add
     * {B} rather than {W}; the burnout clause is identical).
     *
     * Opt-in rather than always-on so the per-activation bookkeeping stays off the hot path for
     * the overwhelming majority of abilities that never look at it. Pair with
     * `Conditions.ThisAbilityActivatedThisTurnAtLeast`.
     */
    val trackActivations: Boolean = false,
    val descriptionOverride: String? = null,
    val hasConvoke: Boolean = false,
    /**
     * When true, this ability's mana [cost] is a *waterbend* cost (Avatar: The Last Airbender):
     * while paying it, the controller may tap untapped artifacts and/or creatures they control,
     * each paying for {1} of the generic mana in the cost. Generic-only — a tapped permanent never
     * covers a colored pip. Mirrors [hasConvoke] but the eligible-permanent set is widened to
     * artifacts and payment is restricted to generic. The number of permanents that may be tapped
     * is bounded by the generic mana in the cost (CR: "for each generic mana in that cost").
     */
    val hasWaterbend: Boolean = false,
    /**
     * True for an *exhaust* ability (Avatar: The Last Airbender, returning from Edge of Eternities;
     * CR 702.177). "Exhaust — [cost]: [effect]" means "[cost]: [effect]. Activate only once."
     *
     * This flag is purely the keyword marker: it drives the "Exhaust — " prefix in [description]
     * and lets tooling recognise an exhaust ability. The *rules* meaning — once per the lifetime of
     * this object — is carried by an [ActivationRestriction.Once] in [restrictions], which the
     * `activatedAbility { isExhaust = true }` DSL adds automatically. Per CR 400.7 / 403.4 a
     * permanent that leaves and re-enters the battlefield is a new object whose exhaust abilities may
     * be activated again — exactly what the per-object [ActivationRestriction.Once] tracker provides
     * (it lives on the permanent entity and resets on a new entity), so no game-scoped tracking is
     * needed.
     */
    val isExhaust: Boolean = false,
    /**
     * True for a *power-up* ability (Marvel Super Heroes; CR 702.193). "Power-up — [cost]: [effect]"
     * means "[cost]: [effect]. If this permanent entered this turn, this ability's cost is reduced
     * by this permanent's mana cost. Activate this ability only once."
     *
     * Two of those three clauses are carried elsewhere, so this flag is the keyword marker plus the
     * switch for the third:
     *  - **"Activate only once"** is an [ActivationRestriction.Once] in [restrictions], which the
     *    `powerUpAbility(cost) { }` DSL adds automatically — the same arrangement [isExhaust] uses,
     *    and per CR 400.7 a permanent that leaves and re-enters is a new object whose power-up may
     *    be activated again, which the per-object `Once` tracker gives for free.
     *  - **The cost reduction** is the part that needs this flag: the engine reduces the activation
     *    cost by the source's own printed mana cost, pip-wise per CR 702.193b / 118.7
     *    ([com.wingedsheep.sdk.core.ManaCost.subtract]), but only while the source entered this
     *    turn. It is deliberately *not* modelled as [genericCostReduction], which is generic-only
     *    (CR 118.7a) and so could not express Thanos's `{C}{W}{U}{B}{R}{G}` − `{R}{W}{B}`.
     *
     * The flag also lets other cards name the mechanic — Hulk, Gamma Goliath ("power-up abilities of
     * other creatures you control cost {3} less") and Kang the Conqueror ("power-up abilities can't
     * be activated") both need to pick power-up abilities out of every other activated ability.
     */
    val isPowerUp: Boolean = false,
    /**
     * The keyword ability this activated ability *is*, when it is one — e.g. [Keyword.NINJUTSU] for
     * the hand ability `ninjutsu("{cost}")` builds (CR 702.49a: "Ninjutsu is an activated
     * ability…"). Null for an ordinary activated ability.
     *
     * It is how other cards name a keyword's activations without caring about the cost: "whenever
     * you activate a ninjutsu ability" (Satoru Umezawa — [EventPattern.AbilityActivatedEvent.keywords]),
     * "whenever you activate an eternalize or embalm ability" (Vizier of the Anointed) and "ninjutsu
     * abilities you activate cost {1} less" (Silver-Fur Master — [ReduceActivatedAbilityCost.keyword]).
     * Set today by `ninjutsu`, `embalm` and `eternalize`, and by the engine on the ability a cycling or
     * typecycling activation puts on the stack ([Keyword.CYCLING]). A *granted* copy of the ability (Satoru's
     * "each creature card in your hand has ninjutsu", Cursecloth Wrappings' granted embalm) carries
     * the same marker, so it counts too.
     */
    val keyword: Keyword? = null,
    /**
     * True for a *boast* ability (Kaldheim, returning in Marvel Super Heroes; CR 702.142).
     * "Boast — [cost]: [effect]" means "[cost]: [effect]. Activate only if this creature attacked
     * this turn and only once each turn."
     *
     * Like [isExhaust] and [isPowerUp] this flag is only the keyword marker — it drives the
     * "Boast — " prefix in [description] and lets tooling recognise the mechanic. Both rules
     * clauses are ordinary [restrictions] the `activatedAbility { isBoast = true }` DSL adds:
     *  - **"only once each turn"** is [ActivationRestriction.OncePerTurn];
     *  - **"only if this creature attacked this turn"** is an
     *    [ActivationRestriction.OnlyIfCondition] over `Conditions.SourceAttackedThisTurn`.
     *
     * Nothing bespoke is needed for either: "attacked this turn" is already tracked per creature
     * for the whole turn (it survives the end of combat, so a boast may be activated in the
     * postcombat main phase or the end step), and the per-turn activation counter already backs
     * every other "activate only once each turn" ability. Note boast is *once each turn*, not
     * exhaust's once ever, which is why it does not reuse [ActivationRestriction.Once].
     */
    val isBoast: Boolean = false,
    /** When true, prevents auto-pass whenever this ability is available.
     *  Used for abilities that interact with transient game state the player would miss,
     *  such as copying a spell on the stack. */
    val holdPriority: Boolean = false,
    /** When non-null, reduces the generic-mana portion of [cost] at activation time by the
     *  amount returned for the source. Used by cards like The Dominion Bracelet whose
     *  granted activated ability "costs {X} less to activate, where X is this creature's power."
     *  Per Scryfall ruling, the reduced cost is locked in before costs are paid. */
    val genericCostReduction: DynamicAmount? = null,
    /**
     * "This ability costs [ConditionalCostReduction.reduction] less to activate if
     * [ConditionalCostReduction.condition]" — Kami of Jealous Thirst's "{4}{B}: … This ability costs
     * {4}{B} less to activate if you've drawn three or more cards this turn."
     *
     * Unlike [genericCostReduction] the reduction is a whole [ManaCost], subtracted pip-wise per
     * CR 118.7 ([ManaCost.subtract]): colored pips remove matching colored pips, and anything
     * unmatched spills onto generic. The condition is evaluated against the ability's source and
     * controller when the cost is totalled (CR 601.2f via CR 602.2b), so the enumerator's offered
     * price and the handler's charged price agree.
     */
    val conditionalCostReduction: ConditionalCostReduction? = null,
    /**
     * Colors that may be spent on the `{X}` portion of this ability's cost.
     * Empty means no restriction (the default). Used for abilities like Atalya, Samite
     * Master ("Spend only white mana on X"). Honored by the mana solver and the
     * activated-ability payment path.
     */
    val xManaRestriction: Set<Color> = emptySet(),
    /**
     * "Spend only mana of [payOnlyWithManaOf] to activate this ability" — the restriction on the
     * mana *paid* for the ability's own cost, the payment-side twin of a [ManaRestriction] on mana
     * a source *produces*. Throne of Eldraine's "{3}, {T}: Draw two cards. Spend only mana of the
     * chosen color to activate this ability" is `payOnlyWithManaOf = ManaColorSet.SourceChosenColor`.
     *
     * Every generic symbol of the cost is paid with mana of the resolved color instead of any mana
     * (`{3}` becomes `{U}{U}{U}` for a blue choice) — applied last in the shared effective-cost
     * pipeline, after reductions, so the offered price, the affordability gate, auto-tap and the
     * charged price all see the same cost; colored symbols already require their own color and
     * `{C}` stays colorless. The set resolves the way a mana ability's does ([ManaColorSet]) against
     * the source: one color recolors the generic part, two become hybrid symbols. A set that
     * resolves to nothing (a color never chosen), or a pip only other mana pays ([com.wingedsheep.sdk.core.ManaCost.payableOnlyWith]
     * returns null), makes the ability unactivatable — it fails closed instead of being relaxed to
     * "any mana". Not supported on mana abilities. `null` (the default) is every other ability: any
     * mana may pay.
     */
    val payOnlyWithManaOf: ManaColorSet? = null,
    /**
     * Minimum legal value for the `{X}` in this ability's cost (CR 601.2b analogue for activated
     * abilities). Defaults to 0. Set to 1 for "X can't be 0" abilities (Gogo, Master of Mimicry:
     * "{X}{X}, {T}: … X can't be 0."). The activated-ability X-choice decision clamps its lower
     * bound to this value. When X is the size of an [AbilityCost.ExileXFromGraveyard] selection
     * (no `{X}` mana), it floors that selection instead — "Exile one or more creature cards from
     * your graveyard" (Corpseweft) is `minimumXValue = 1`.
     */
    val minimumXValue: Int = 0,
    /** Roll this die as a cost. Its result fixes the ability's X even if the ability is copied. */
    val rollForX: Int? = null,
    /**
     * The value of the `{X}` in this ability's activation cost, **defined by the ability's own
     * text** (CR 107.3c) instead of chosen by its controller (CR 107.3a).
     *
     * Soul Foundry's "{X}, {T}: Create a token that's a copy of the exiled card. X is the mana
     * value of that card." is the shape: the cost is printed as `{X}`, but the player never picks
     * a number — the imprinted card decides it. Elite Arcanist, Prototype Portal and Caller of the
     * Untamed are the same template, and any "X is …" clause attached to an activation cost fits.
     *
     * Mechanically this is a *substitution*, not a cost reduction and not a new mana atom: the
     * amount is evaluated against the source permanent and folded into the cost's `{X}` symbols
     * with [com.wingedsheep.sdk.core.ManaCost.withXAs] before affordability, the X-choice pause,
     * or payment ever look at it. Three consequences fall out of that and are the contract here:
     *  - the ability is offered at its *resolved* price (`{3}, {T}` for an imprinted three-drop),
     *    while its oracle text keeps saying `{X}`;
     *  - there is no "choose X" prompt, and [minimumXValue] does not apply — a defined X is not a
     *    choice to clamp;
     *  - the same number is bound as the activation's X value, so every other X-linked cost
     *    ([AbilityCost.PayXLife], [AbilityCost.ExileXFromGraveyard],
     *    `CostAtom.RemoveCounters(count = XValue)`) and any `DynamicAmount.XValue` read in the
     *    effect see it too (CR 107.3i, 107.3k).
     *
     * X is fixed as the ability is activated, which is when it is paid; an amount that resolves to
     * nothing (Soul Foundry with no imprint, because the controller declined or the card left
     * exile) evaluates to 0, leaving a `{0}, {T}` ability that is legal to activate and simply
     * does nothing — the printed behaviour.
     */
    val xDefinedAs: DynamicAmount? = null,
    /**
     * Choose one player from this group, without targeting, as the ability is announced.
     * Evaluate [xDefinedAs] from that player's perspective. Only X is bound by this choice,
     * so the ability itself and any references to "you" still belong to the activator.
     */
    val xPlayerChoices: Player? = null,
    /** Announce a matching exiled card without targeting it. Its mana value gives X (CR 107.3c). */
    val xExiledCardChoices: GameObjectFilter? = null,
    /**
     * When true, this activated ability can't be copied by effects that copy abilities (CR 707.10e).
     * The engine tags the ability instance on the stack with a can't-be-copied marker so a
     * copy-ability effect (e.g. another Gogo, Master of Mimicry) produces no copy of it. Models
     * "This ability can't be copied."
     */
    val cantBeCopied: Boolean = false,
    /** "Activate only as an instant" on a mana ability requires priority even though it bypasses the stack. */
    val requiresPriority: Boolean = false
) : TextReplaceable<ActivatedAbility> {
    init {
        require(xExiledCardChoices == null || (xDefinedAs != null && !isManaAbility && xPlayerChoices == null)) {
            "An exiled card may define X for a non-mana ability with no player choice"
        }
        require(xPlayerChoices == null || (
            xDefinedAs != null && !isManaAbility && xPlayerChoices in setOf(Player.Each, Player.EachOpponent)
        )) { "xPlayerChoices needs a non-mana ability with X defined for a player or opponent" }
        // Only the non-mana activation pipeline applies payOnlyWithManaOf; a mana ability would
        // silently ignore it, so refuse the combination when the card is built.
        require(payOnlyWithManaOf == null || !isManaAbility) {
            "payOnlyWithManaOf is not supported on mana abilities"
        }
        // The activation path draws a random target only when it is the ability's one target and
        // no mode adds more; beside other targets the controller would silently pick it instead.
        val modeTargets = (effect as? com.wingedsheep.sdk.scripting.effects.ModalEffect)
            ?.modes?.flatMap { it.targetRequirements }.orEmpty()
        require((targetRequirements + modeTargets).none { it.chooser == TargetChooser.Random } ||
            (targetRequirements.size == 1 && modeTargets.isEmpty() && !isManaAbility)) {
            "A TargetChooser.Random target must be a non-mana activated ability's only target requirement"
        }
        require(targetRequirements.count { it.chooser == TargetChooser.ControllingOpponent } <= 1 &&
            modeTargets.none { it.chooser == TargetChooser.ControllingOpponent }) {
            "An ability takes at most one TargetChooser.ControllingOpponent target, and never on a mode"
        }
    }

    /** Backward-compatible secondary constructor for single-target abilities. */
    constructor(
        id: AbilityId,
        cost: AbilityCost,
        effect: Effect,
        targetRequirement: TargetRequirement?,
        timing: TimingRule = TimingRule.InstantSpeed,
        restrictions: List<ActivationRestriction> = emptyList(),
        isManaAbility: Boolean = false,
        isPlaneswalkerAbility: Boolean = false,
        activateFromZone: Zone = Zone.BATTLEFIELD,
        descriptionOverride: String? = null
    ) : this(
        id = id,
        cost = cost,
        effect = effect,
        targetRequirements = listOfNotNull(targetRequirement),
        timing = timing,
        restrictions = restrictions,
        isManaAbility = isManaAbility,
        isPlaneswalkerAbility = isPlaneswalkerAbility,
        activateFromZone = activateFromZone,
        descriptionOverride = descriptionOverride
    )

    /** Convenience accessor for single-target abilities. */
    val targetRequirement: TargetRequirement?
        get() = targetRequirements.firstOrNull()

    /**
     * Which "activate only once" keyword this ability is — [isExhaust], [isPowerUp] or [isBoast] —
     * or null for an ordinary activated ability. The one place that maps the three keyword
     * markers onto [OnceOnlyAbilityKind], so a card naming the mechanic ("whenever you activate a
     * boast ability", "Creatures you control can boast twice") reads it the same way everywhere.
     */
    val onceOnlyKind: OnceOnlyAbilityKind?
        get() = when {
            isExhaust -> OnceOnlyAbilityKind.EXHAUST
            isPowerUp -> OnceOnlyAbilityKind.POWER_UP
            isBoast -> OnceOnlyAbilityKind.BOAST
            else -> null
        }

    /**
     * Whether this ability, granted by another permanent, refers to that permanent in its cost, targets or
     * effect ("Put a blood counter on Rakdos Riteknife", "Sacrifice Blazing Torch"). The same ability granted
     * by two permanents is then two different abilities rather than two copies of one.
     */
    val namesGranter: Boolean by lazy(LazyThreadSafetyMode.PUBLICATION) {
        namesGrantingPermanent(Json.encodeToJsonElement(serializer(), this))
    }

    val description: String
        get() = descriptionOverride ?: describeWithCost(cost)

    /**
     * Render this ability's menu text against a (possibly cost-reduced) [effectiveCost], applying
     * the keyword-action prefixes in printed order: "Exhaust — Waterbend {N}: ...". The legal-action
     * enumerator calls this when a cost reduction means the printed [cost] no longer matches what the
     * player will pay, so the rebuilt label keeps the same prefixes the [description] getter shows.
     *
     * Power-up matters here more than the other prefixes: its cost reduction applies on the turn the
     * permanent entered, so the printed cost and the payable cost differ on exactly the turn the
     * player is most likely to activate it, and the menu must show the reduced one.
     */
    fun describeWithCost(effectiveCost: AbilityCost): String {
        // A waterbend cost renders as "Waterbend {N}" (the keyword action precedes the cost).
        val base = effectiveCost.description.ifEmpty { "{0}" }
        // An equip ability is *printed* as "Equip [cost]" (CR 702.6a) or "Equip [quality] [cost]"
        // (CR 702.6c) — never as the attach effect's generated text. Rendering it here rather than
        // via a per-card descriptionOverride means Eowyn's discount and Forge Anew's free first
        // equip rewrite the cost in the menu, which a static override could not.
        //
        // A non-mana equip cost takes the printed em dash instead of a space — "Equip—Sacrifice a
        // creature" (Demonmail Hauberk, Dissection Tools), not "Equip Sacrifice a creature".
        //
        // Fortify (CR 702.67a) is printed the same way: "Fortify {3}".
        if (isEquipAbility || isFortifyAbility) {
            val keyword = if (isFortifyAbility) "Fortify" else "Equip" + (equipQuality?.let { " $it" } ?: "")
            return if (effectiveCost.manaCostOrNull != null) "$keyword $base" else "$keyword—$base"
        }
        val costText = if (hasWaterbend) "Waterbend $base" else base
        // An exhaust, power-up or boast ability prefixes its keyword before the (already
        // waterbend-prefixed) cost. Exhaust and power-up never co-occur — both mean "activate only
        // once" — and boast is a third, mutually exclusive keyword over the same slot.
        val prefixed = when {
            isExhaust -> "Exhaust — $costText"
            isPowerUp -> "Power-up — $costText"
            isBoast -> "Boast — $costText"
            else -> costText
        }
        return "$prefixed: ${effect.description}"
    }

    override fun applyTextReplacement(replacer: TextReplacer): ActivatedAbility {
        val newCost = cost.applyTextReplacement(replacer)
        val newEffect = effect.applyTextReplacement(replacer)
        val newTargetReqs = targetRequirements.applyTextReplacement(replacer)
        val newRestrictions = restrictions.applyTextReplacement(replacer)
        val newEquipQuality = equipQuality?.let(replacer::replaceCreatureType)
        val newGenericReduction = genericCostReduction?.applyTextReplacement(replacer)
        val newConditionalReduction = conditionalCostReduction?.applyTextReplacement(replacer)
        val newXMana = xManaRestriction.replaceColorWords(replacer)
        val newDefinedX = xDefinedAs?.applyTextReplacement(replacer)
        val newXExiled = xExiledCardChoices?.applyTextReplacement(replacer)
        val newPayOnlyWithManaOf = payOnlyWithManaOf?.applyTextReplacement(replacer)
        return if (newCost !== cost || newEffect !== effect || newTargetReqs !== targetRequirements ||
            newRestrictions !== restrictions || newEquipQuality != equipQuality ||
            newGenericReduction !== genericCostReduction || newConditionalReduction !== conditionalCostReduction ||
            newXMana != xManaRestriction || newDefinedX !== xDefinedAs ||
            newXExiled !== xExiledCardChoices || newPayOnlyWithManaOf !== payOnlyWithManaOf)
            copy(cost = newCost, effect = newEffect, targetRequirements = newTargetReqs,
                restrictions = newRestrictions, equipQuality = newEquipQuality,
                genericCostReduction = newGenericReduction, conditionalCostReduction = newConditionalReduction,
                xManaRestriction = newXMana, xDefinedAs = newDefinedX, xExiledCardChoices = newXExiled,
                payOnlyWithManaOf = newPayOnlyWithManaOf) else this
    }

    companion object {

        /** Pipeline binding shared by the cost and the resolving effect. */
        const val X_EXILED_CARD = "xExiledCard"

        /**
         * The ability "Equip [cost]" *is* — CR 702.6a's "attach this Equipment to target creature you
         * control. Activate only as a sorcery."
         *
         * Equip is a keyword ability the SDK **lowers** rather than stores: a card writes
         * `equipAbility("{1}")` and gets `CardDefinition.equipCost` plus this synthesized ability.
         * The lowering lives here rather than inside [com.wingedsheep.sdk.dsl.CardBuilder.equipAbility]
         * because it has a second caller — Argentum Assay reads the printed "Equip {1}" line back into
         * a model and compares it against the hand-written card — and two implementations of one
         * lowering is exactly the drift that gate exists to catch. `equipAbility` is still the way a
         * *card* spells it; this is the shared body underneath, and the reason it is public.
         *
         * [quality] is the wording of an "Equip [quality]" variant (CR 702.6c) and [targetFilter] is
         * its rules half; see `CardBuilder.equipAbility` for why the two are unchecked against each
         * other and which test holds them honest.
         *
         * [id] is a parameter because no printed word determines it: a card mints one from the DSL's
         * counter, and a parser that reproduced a counter would be reading construction order rather
         * than a card.
         */
        fun equip(
            cost: ManaCost,
            quality: String? = null,
            targetFilter: TargetFilter = TargetFilter.CreatureYouControl,
            genericCostReduction: DynamicAmount? = null,
            id: AbilityId = AbilityId.next(),
        ): ActivatedAbility = equip(AbilityCost.Atom(CostAtom.Mana(cost)), quality, targetFilter, genericCostReduction, id)

        /**
         * [equip] with a cost that isn't a printed mana cost — the "equip {X}, where X is that
         * artifact's mana value" Bludgeon Brawl grants ([AbilityCost.OwnManaValue]). A granted
         * equip ability has no `CardDefinition.equipCost` to record, so only this body is shared.
         */
        fun equip(
            cost: AbilityCost,
            quality: String? = null,
            targetFilter: TargetFilter = TargetFilter.CreatureYouControl,
            genericCostReduction: DynamicAmount? = null,
            id: AbilityId = AbilityId.next(),
        ): ActivatedAbility {
            val label = equipTargetLabel(quality)
            return ActivatedAbility(
                id = id,
                cost = cost,
                effect = AttachEquipmentEffect(EffectTarget.BoundVariable(label)),
                targetRequirements = listOf(TargetObject(filter = targetFilter, id = label)),
                isManaAbility = false,
                isEquipAbility = true,
                equipQuality = quality,
                timing = TimingRule.SorcerySpeed,
                genericCostReduction = genericCostReduction,
            )
        }

        /**
         * The ability "Fortify [cost]" *is* — CR 702.67a's "attach this Fortification to target land
         * you control. Activate only as a sorcery." The Fortification analog of [equip] (CR 301.6),
         * lowered the same way and for the same reason: one body shared by
         * [com.wingedsheep.sdk.dsl.CardBuilder.fortifyAbility] and any reader of the printed line.
         *
         * The attach itself is the same [AttachEquipmentEffect] equip uses — "attach this permanent
         * to the target" — and the engine's attachment rules (CR 301.6, 704.5n) decide that a
         * Fortification's host must be a land. Unlike equip there is no `CardDefinition` cost field
         * and no quality variant: no printed card has either.
         */
        fun fortify(
            cost: ManaCost,
            id: AbilityId = AbilityId.next(),
        ): ActivatedAbility = ActivatedAbility(
            id = id,
            cost = AbilityCost.Atom(CostAtom.Mana(cost)),
            effect = AttachEquipmentEffect(EffectTarget.BoundVariable(FORTIFY_TARGET_LABEL)),
            targetRequirements = listOf(TargetObject(filter = TargetFilter.LandYouControl, id = FORTIFY_TARGET_LABEL)),
            isManaAbility = false,
            isFortifyAbility = true,
            timing = TimingRule.SorcerySpeed,
        )

        /**
         * The two abilities "Reconfigure [cost]" *is* (CR 702.151a): "[Cost]: Attach this permanent
         * to another target creature you control. Activate only as a sorcery" and "[Cost]: Unattach
         * this permanent. Activate only if this permanent is attached to a creature and only as a
         * sorcery." Lowered here rather than in [com.wingedsheep.sdk.dsl.CardBuilder.reconfigure] for
         * the same reason as [equip]: a reader of the printed line needs the same body.
         *
         * Neither is an equip ability (rulings: equip cost reductions and instant-speed-equip
         * permissions don't reach reconfigure), so neither sets [isEquipAbility]. What stops the
         * permanent being a creature while attached isn't part of either ability — it is the
         * engine's rule for attaching an Equipment that has the [com.wingedsheep.sdk.core.Keyword.RECONFIGURE]
         * keyword (CR 702.151b), which applies however it became attached.
         *
         * Each ability is labelled with the printed keyword ("Reconfigure {2}: …"), the way an equip
         * ability renders "Equip {1}", so the activation menu names the mechanic the card prints.
         *
         * [attachId] and [unattachId] are parameters for the reason [equip]'s id is.
         */
        fun reconfigure(
            cost: ManaCost,
            attachId: AbilityId = AbilityId.next(),
            unattachId: AbilityId = AbilityId.next(),
        ): List<ActivatedAbility> = listOf(
            ActivatedAbility(
                id = attachId,
                cost = AbilityCost.Atom(CostAtom.Mana(cost)),
                effect = AttachEquipmentEffect(EffectTarget.BoundVariable(RECONFIGURE_TARGET_LABEL)),
                targetRequirements = listOf(
                    TargetObject(filter = TargetFilter.OtherCreatureYouControl, id = RECONFIGURE_TARGET_LABEL)
                ),
                timing = TimingRule.SorcerySpeed,
                descriptionOverride = "Reconfigure $cost: Attach to target creature you control",
            ),
            ActivatedAbility(
                id = unattachId,
                cost = AbilityCost.Atom(CostAtom.Mana(cost)),
                effect = UnattachEquipmentEffect(EffectTarget.Self),
                timing = TimingRule.SorcerySpeed,
                descriptionOverride = "Reconfigure $cost: Unattach from the creature",
                restrictions = listOf(
                    ActivationRestriction.OnlyIfCondition(
                        EntityMatches(EffectTarget.Self, GameObjectFilter.Any.attachedTo(GameObjectFilter.Creature))
                    )
                ),
            ),
        )

        /** The label a reconfigure attach ability's target requirement and its attach effect share. */
        const val RECONFIGURE_TARGET_LABEL: String = "another creature you control"

        /** The label a fortify ability's target requirement and its attach effect share. */
        const val FORTIFY_TARGET_LABEL: String = "land you control"

        /**
         * The label an equip ability's target requirement carries, which doubles as the name of the
         * bound variable the attach effect reads. One function because both halves must use the same
         * string or the effect reads a slot nothing declared. "Equip planeswalker" (Luxior) names a
         * card type rather than qualifying "creature", so its target is a planeswalker you control.
         * "Equip creature token" (Team Pennant) already names its noun, so it isn't suffixed again.
         */
        fun equipTargetLabel(quality: String?): String = when (quality) {
            null -> "creature you control"
            "planeswalker" -> "planeswalker you control"
            "creature token" -> "creature token you control"
            else -> "$quality creature you control"
        }
    }
}

/**
 * Costs for activated abilities.
 */
@Serializable
sealed interface AbilityCost : TextReplaceable<AbilityCost> {
    val description: String

    /**
     * A single shared payable thing — see [CostAtom]. Carries the payable concepts that mean the
     * same in any cost context (pay mana, pay life, sacrifice/tap/return permanents, discard cards,
     * exile from a zone). The activated-ability-specific costs — [Free], [Tap]/[Untap], the
     * X-variable costs, the self-referential sacrifice/exile costs, counter removal, [Loyalty],
     * [Composite], and named mechanics ([Forage], [Blight], [Craft]) — stay as their own subtypes.
     * Ability-cost text leads a clause, so the description is the atom's phrase capitalized.
     */
    @SerialName("CostAtomWrapper")
    @Serializable
    data class Atom(val atom: CostAtom) : AbilityCost {
        override val description: String get() = atom.description.replaceFirstChar { it.uppercase() }

        override fun applyTextReplacement(replacer: TextReplacer): AbilityCost {
            val newAtom = atom.applyTextReplacement(replacer)
            return if (newAtom !== atom) copy(atom = newAtom) else this
        }
    }

    /** No cost ({0}) — the ability is free to activate */
    @SerialName("CostFree")
    @Serializable
    data object Free : AbilityCost {
        override val description: String = "{0}"
    }

    /** Tap the permanent ({T}) */
    @SerialName("CostTap")
    @Serializable
    data object Tap : AbilityCost {
        override val description: String = "{T}"
    }

    /** Untap the permanent ({Q}) */
    @SerialName("CostUntap")
    @Serializable
    data object Untap : AbilityCost {
        override val description: String = "{Q}"
    }

    /**
     * Exert this permanent (CR 701.43a) — choose to have it not untap during your next untap
     * step. Always payable: a permanent can be exerted even if it's untapped or was already
     * exerted this turn (701.43b); exerting it more than once before the next untap step doesn't
     * stack multiple skips (they all expire at that same untap step). Used as a component of an
     * activated ability's cost — e.g. Arena of Glory's "{R}, {T}, Exert this land: ...". Distinct
     * from the "you may exert [this] as it attacks" attack-cost template (701.43d), which is a
     * separate optional-cost-to-attack shape ([com.wingedsheep.sdk.scripting.ExertAsItAttacks]), not an ability cost.
     */
    @SerialName("CostExert")
    @Serializable
    data object Exert : AbilityCost {
        override val description: String = "Exert this permanent"
    }

    /**
     * Pay X life, where X is the value chosen for the ability's `{X}` mana cost.
     *
     * Mirrors [ExileXFromGraveyard]: an X-linked variable cost that reads the chosen
     * X (`CostPaymentChoices.xValue`) at payment time. Used by abilities like
     * "{X}{B}, {T}, Pay X life: ..." (Krumar Initiate) where the life payment must
     * equal the X paid for the mana cost. The legal-action enumerator caps the
     * affordable X by the controller's life total (you can't pay more life than you
     * have, and must survive at 1+).
     */
    @SerialName("CostPayXLife")
    @Serializable
    data object PayXLife : AbilityCost {
        override val description: String = "Pay X life"
    }

    /**
     * Exile X cards from graveyard, where X is the ability's X value.
     * Used for abilities like Necropolis Fiend: "{X}, {T}, Exile X cards from your graveyard"
     *
     * @property filter Which cards can be exiled
     * @property linkToSource When true, the exiled cards join the *source permanent's* linked-exile
     *   pile ([com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent]), so another
     *   ability printed on it can name "the cards exiled with it" (CR 607.2a) — Ludevic,
     *   Necrogenius's transform cost feeds Olag's "becomes a copy of a creature card exiled with
     *   it". The [com.wingedsheep.sdk.scripting.costs.CostAtom.CollectEvidence.linkToSource] twin;
     *   off by default, so an ordinary cost exiles the cards and forgets them.
     */
    @SerialName("CostExileXFromGraveyard")
    @Serializable
    data class ExileXFromGraveyard(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val linkToSource: Boolean = false,
    ) : AbilityCost {
        override val description: String = "Exile X ${filter.description}s from your graveyard"

        override fun applyTextReplacement(replacer: TextReplacer): AbilityCost {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Discard X cards, where X is the ability's X value — "{4}{B}{B}{B}, Discard X cards: …"
     * (Gix, Yawgmoth Praetor).
     *
     * The hand-side twin of [ExileXFromGraveyard]: X *is* the size of the selection. With no `{X}`
     * in the mana cost the engine pauses for the cards (any number of matching cards in hand,
     * including none) and binds X to how many were chosen — the value of a variable defined by a
     * cost choice is announced as the ability is activated (CR 601.2b via CR 602.2b). With a `{X}`
     * alongside it, the mana X fixes the count and the selection must be exactly that many.
     * The discard fires discard triggers (it is a discard, CR 701.9).
     *
     * With `count = 1` a single card is discarded and X is *measured* off it instead — "Discard a
     * card with mana value X" (Kozilek, the Great Distortion) is `count = 1` with
     * [com.wingedsheep.sdk.scripting.costs.VariableCostMeasure.TOTAL_MANA_VALUE]. Without `{X}` mana
     * the pick announces X, so an X-bounded target ("counter target spell with mana value X") is
     * chosen after it and only picks that leave a legal target are offered; with `{X}` mana alongside
     * (Knollspine Invocation) the mana fixes X and only a card of exactly that mana value may be
     * discarded. The hand-side twin of a single-permanent [CostAtom.VariablePermanents] ("sacrifice an
     * artifact with mana value X").
     *
     * @property filter Which cards in hand may be discarded.
     * @property xMeasure How X is read off the discarded cards: [VariableCostMeasure.COUNT] (the
     *   default — X is how many) or [VariableCostMeasure.TOTAL_MANA_VALUE].
     * @property count `1` when the text prints "a card" and X is measured off it; null when the
     *   count *is* X. Requires a measure other than COUNT. No printed card discards several cards
     *   measured together, so larger counts are rejected rather than half-supported.
     */
    @SerialName("CostDiscardX")
    @Serializable
    data class DiscardX(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val xMeasure: com.wingedsheep.sdk.scripting.costs.VariableCostMeasure =
            com.wingedsheep.sdk.scripting.costs.VariableCostMeasure.COUNT,
        val count: Int? = null,
    ) : AbilityCost {
        init {
            require(xMeasure != com.wingedsheep.sdk.scripting.costs.VariableCostMeasure.TOTAL_POWER) {
                "DiscardX measures cards in hand; TOTAL_POWER reads permanents"
            }
            require((count == null) == (xMeasure == com.wingedsheep.sdk.scripting.costs.VariableCostMeasure.COUNT)) {
                "DiscardX: a printed count measures X some other way; X cards has no printed count"
            }
            require(count == null || count == 1) { "DiscardX measures X off a single discarded card" }
        }

        override val description: String =
            if (count == null) "Discard X ${filter.description}s"
            else "Discard ${com.wingedsheep.sdk.scripting.util.quantify(1, filter.description)} with mana value X"

        override fun applyTextReplacement(replacer: TextReplacer): AbilityCost {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /** Discard your entire hand */
    @SerialName("CostDiscardHand")
    @Serializable
    data object DiscardHand : AbilityCost {
        override val description: String = "Discard your hand"
    }

    /** Discard self (the card with this ability) - used for cycling */
    @SerialName("CostDiscardSelf")
    @Serializable
    data object DiscardSelf : AbilityCost {
        override val description: String = "Discard this card"
    }

    /**
     * Reveal this card from your hand — "{B}, Reveal Tetzimoc, Primal Death from your hand: …"
     * (Tetzimoc, Primal Death), with `activateFromZone = Zone.HAND`. The source-only sibling of
     * [DiscardSelf]: payable only while the card is in its owner's hand, and paid with no player
     * selection. Unlike [DiscardSelf] the card stays in hand, so the ability may be activated again
     * on the same turn.
     *
     * Closest neighbours: [DiscardSelf] moves the card, so it can't take a "stay in hand" axis
     * without stopping being a discard; `CostAtom.RevealFromHand` is a choose-N-cards-matching
     * selection over the whole hand, and "this card" isn't a property a hand filter can name.
     *
     * @property until How long the card's owner then plays with it revealed in their hand — a forecast
     *   card stays face up until its owner's upkeep is over (CR 702.57b). Null for the ordinary
     *   momentary reveal (CR 701.20a). Takes the durations of a
     *   [com.wingedsheep.sdk.scripting.effects.RevealCardInHandEffect].
     */
    @SerialName("CostRevealSelf")
    @Serializable
    data class RevealSelf(val until: Duration? = null) : AbilityCost {
        override val description: String = "Reveal this card from your hand"
    }

    /**
     * Reveal X cards from your hand, where X is the ability's X value — "{1}, Reveal X white cards
     * from your hand, Sacrifice this creature: You gain three times X life." (Martyr of Sands).
     *
     * The stay-in-hand sibling of [DiscardX]: X *is* the size of the selection, bound as the ability
     * is activated and unaffected by a revealed card leaving the hand afterwards. Revealing none is
     * legal and makes X = 0. Without `{X}` mana, targets are chosen after the reveal, so a target
     * count or bound may read X ("up to X target cards", Martyr of Bones); with `{X}` mana the mana
     * fixes the count.
     *
     * Paying it is a [CostAtom.RevealFromHand] of X cards. It is not that atom with an X count
     * because the atom is shared with spell and "unless you pay" costs, which have no X to bind.
     *
     * @property filter Which cards in hand may be revealed.
     */
    @SerialName("CostRevealX")
    @Serializable
    data class RevealX(val filter: GameObjectFilter = GameObjectFilter.Any) : AbilityCost {
        /** What is revealed, one of it: "card", "white card". */
        val cardNoun: String get() = filter.description.let { if (it.endsWith("card")) it else "$it card" }

        override val description: String = "Reveal X ${cardNoun}s from your hand"

        override fun applyTextReplacement(replacer: TextReplacer): AbilityCost {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Discard the specific card the controller drew most recently this turn (CR 121
     * "draws"). The engine tracks the per-player most-recently-drawn card on
     * `GameState.lastCardDrawnThisTurnByPlayer`, updated whenever a `CardsDrawnEvent`
     * fires during a turn and cleared at every turn boundary. Used by Jandor's Ring
     * ("{2}, {T}, Discard the last card you drew this turn: Draw a card.") and any
     * future card that scopes a discard cost to the same notion.
     *
     * The cost is unpayable when (a) the controller has not drawn a card this turn,
     * or (b) the tracked card has since left their hand. Per Scryfall ruling on
     * Jandor's Ring: "If you draw more than one card due to a spell or ability, you
     * must discard the last one of those drawn." — the tracker takes the *last* id
     * in a multi-card `CardsDrawnEvent`, then is overwritten by any later draw event.
     */
    @SerialName("CostDiscardLastDrawnThisTurn")
    @Serializable
    data object DiscardLastDrawnThisTurn : AbilityCost {
        override val description: String = "Discard the last card you drew this turn"
    }

    /** Sacrifice self (the permanent with this ability) */
    @SerialName("CostSacrificeSelf")
    @Serializable
    data object SacrificeSelf : AbilityCost {
        override val description: String = "Sacrifice this permanent"
    }

    /** Exile self (the permanent with this ability) */
    @SerialName("CostExileSelf")
    @Serializable
    data object ExileSelf : AbilityCost {
        override val description: String = "Exile this creature"
    }

    /**
     * Return self to its owner's hand — "Return this land to its owner's hand" as part of an
     * activation cost (Maze's End). The bounce-to-hand sibling of [SacrificeSelf] / [ExileSelf]:
     * the source itself is the only thing that moves, so there is no player selection, and the
     * cost is paid (and therefore uninterruptible, CR 601.2h) before the ability goes on the stack.
     *
     * Distinct from `CostAtom.ReturnToHand`, which is the *choose-a-permanent-you-control* bounce
     * cost and deliberately excludes the source.
     */
    @SerialName("CostReturnSelfToHand")
    @Serializable
    data object ReturnSelfToHand : AbilityCost {
        override val description: String = "Return this permanent to its owner's hand"
    }

    /**
     * Put self into its owner's library, on top or on the bottom — "Put this card from your
     * graveyard on the bottom of your library: You gain 2 life." (Daniels, Temporal Agent), with
     * `activateFromZone = Zone.GRAVEYARD`. The library sibling of [ExileSelf] and
     * [ReturnSelfToHand]: neither takes it because both are fixed-destination objects, while a
     * library move needs a position — that is this type's one axis, [placement] (only
     * [ZonePlacement.Top] or [ZonePlacement.Bottom] are meaningful). Like its siblings, the source
     * is the only thing that moves, so there is no player selection, and the cost is paid before
     * the ability goes on the stack (CR 601.2h via 602.2b).
     */
    @SerialName("CostPutSelfIntoLibrary")
    @Serializable
    data class PutSelfIntoLibrary(
        val placement: ZonePlacement = ZonePlacement.Bottom,
    ) : AbilityCost {
        init {
            require(placement == ZonePlacement.Top || placement == ZonePlacement.Bottom) {
                "PutSelfIntoLibrary placement must be Top or Bottom, was $placement"
            }
        }

        override val description: String
            get() = "Put this card on the ${if (placement == ZonePlacement.Top) "top" else "bottom"} of its owner's library"
    }

    /**
     * Exile the permanent that granted this activated ability to the source.
     * Used by cards like The Dominion Bracelet whose static ability grants an
     * activated ability to the equipped creature with "exile [the equipment]"
     * as part of the cost. The granter is resolved at activation time.
     */
    @SerialName("CostExileGrantingPermanent")
    @Serializable
    data object ExileGrantingPermanent : AbilityCost {
        override val description: String = "Exile the granting permanent"
    }

    /**
     * Sacrifice the permanent that granted this activated ability to the source.
     * The self-sacrifice sibling of [ExileGrantingPermanent]: an Equipment/Aura whose static
     * ability grants an activated ability to the attached creature with "Sacrifice [this
     * permanent]" as part of the cost (e.g. Deconstruction Hammer's granted "{3}, {T},
     * Sacrifice Deconstruction Hammer: ..."). Per CR 201.5a the name in the granted ability
     * refers only to the specific granting permanent, so this sacrifices exactly that one —
     * the granter resolved at activation time — not any same-named permanent.
     */
    @SerialName("CostSacrificeGrantingPermanent")
    @Serializable
    data object SacrificeGrantingPermanent : AbilityCost {
        override val description: String = "Sacrifice the granting permanent"
    }

    /**
     * Tap the permanent that granted this activated ability to the source — the third member of
     * the granter-cost family alongside [ExileGrantingPermanent] and [SacrificeGrantingPermanent],
     * and the granter-scoped sibling of the plain [Tap] (which taps the ability's *host*).
     *
     * Fishing Pole grants the equipped creature "{1}, {T}, **Tap Fishing Pole**: Put a bait counter
     * on Fishing Pole" — two different permanents tap: `{T}` taps the creature that has the
     * ability, this taps the Equipment. Per CR 201.5a (and the printed ruling) the name refers only
     * to the specific granting permanent, so an already-tapped granter makes the cost unpayable
     * even with another same-named Equipment untapped elsewhere.
     */
    @SerialName("CostTapGrantingPermanent")
    @Serializable
    data object TapGrantingPermanent : AbilityCost {
        override val description: String = "Tap the granting permanent"
    }

    /**
     * Remove every [counterType] counter from a permanent as part of the activation cost — "Remove
     * all +1/+1 counters from Molten Hydra" on the ability's own source, or, with
     * [fromGrantingPermanent], "Remove all aim counters from Hankyu" on the Equipment whose static
     * ability granted the equipped creature this ability (CR 201.5a: the name refers only to that
     * specific granter, as with [TapGrantingPermanent]).
     *
     * Always payable while the permanent is on the battlefield — removing all of zero counters
     * removes none, and the ability still resolves. How many came off is read at resolution with
     * `DynamicAmount.CountersRemovedAsCost` ("the number of aim counters removed this way"); the
     * counters are gone by then, so reading the permanent's counters would see zero.
     */
    @SerialName("CostRemoveAllCounters")
    @Serializable
    data class RemoveAllCounters(
        val counterType: CounterType,
        val fromGrantingPermanent: Boolean = false,
    ) : AbilityCost {
        override val description: String =
            "Remove all ${counterType.printed} counters from " +
                if (fromGrantingPermanent) "the granting permanent" else "this permanent"
    }

    /**
     * Sacrifice a creature of the type chosen when this permanent entered the battlefield.
     * Used by cards like Doom Cannon that choose a creature type on entry and reference it in costs.
     */
    @SerialName("CostSacrificeChosenCreatureType")
    @Serializable
    data object SacrificeChosenCreatureType : AbilityCost {
        override val description: String = "Sacrifice a creature of the chosen type"
    }

    /**
     * Tap a variable number of permanents you control, where the count equals the ability's X value.
     * Example: "Tap X untapped Knights you control" for Aryel, Knight of Windgrace.
     *
     * @property filter Which permanents can be tapped
     */
    @SerialName("CostTapXPermanents")
    @Serializable
    data class TapXPermanents(
        val filter: GameObjectFilter = GameObjectFilter.Creature
    ) : AbilityCost {
        override val description: String =
            "Tap X untapped ${com.wingedsheep.sdk.scripting.util.pluralNounPhrase(
                filter.copy(controllerPredicate = null).description
            )} you control"

        override fun applyTextReplacement(replacer: TextReplacer): AbilityCost {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /** Multiple costs combined */
    @SerialName("CostComposite")
    @Serializable
    data class Composite(val costs: List<AbilityCost>) : AbilityCost {
        override val description: String = costs.joinToString(", ") { it.description }

        override fun applyTextReplacement(replacer: TextReplacer): AbilityCost {
            val newCosts = costs.applyTextReplacement(replacer)
            return if (newCosts !== costs) copy(costs = newCosts) else this
        }
    }

    /**
     * Pay the mana cost of the permanent this Aura/Equipment is attached to — Merseine's
     * "Pay enchanted creature's mana cost: Remove a net counter from this Aura."
     *
     * Lowered to a plain [Atom] mana cost against the attached permanent's printed cost before
     * anything prices or pays it, the same way `PayCost.OwnManaCost` is lowered against its source,
     * so every downstream path sees a uniform shape. An unattached source, or one attached to a
     * permanent with no mana cost, prices as {0}.
     */
    @SerialName("AttachedPermanentManaCost")
    @Serializable
    data object AttachedPermanentManaCost : AbilityCost {
        override val description: String = "Pay enchanted permanent's mana cost"
    }

    /**
     * Pay this object's own mana cost — the cost of a scavenge ability granted by Young Deathclaws
     * or Varolz, the Scar-Striped: "Each creature card in your graveyard has scavenge. The
     * scavenge cost is equal to its mana cost." One granted ability, a different price per card.
     *
     * Lowered to a plain [Atom] mana cost against the source's printed cost by the same pass that
     * lowers [AttachedPermanentManaCost], so every downstream path sees a uniform shape. A source
     * with no mana cost lowers to an empty cost ({0}); a printed {0} stays {0}.
     */
    @SerialName("OwnManaCost")
    @Serializable
    data object OwnManaCost : AbilityCost {
        override val description: String = "Pay its mana cost"
    }

    /**
     * Pay {X}, where X is this object's mana value — the equip cost Bludgeon Brawl grants: "Each
     * noncreature, non-Equipment artifact is an Equipment with equip {X} … where X is that
     * artifact's mana value." One granted ability, a different generic price per permanent.
     *
     * A member of the referenced-mana-cost family beside [OwnManaCost] and
     * [AttachedPermanentManaCost], neither of which takes it: both pay a printed cost symbol for
     * symbol (coloured pips stay coloured), while this pays only generic mana equal to the mana
     * value. Lowered to a plain generic [Atom] by the same pass, so every downstream path —
     * pricing, equip-cost reductions, payment — sees a uniform shape. An object with no mana cost
     * has mana value 0 (CR 202.3a) and lowers to a payable {0} — unlike [OwnManaCost], whose cost
     * names a mana cost such an object doesn't have (CR 118.6).
     */
    @SerialName("OwnManaValue")
    @Serializable
    data object OwnManaValue : AbilityCost {
        override val description: String = "{X}, where X is its mana value"
    }

    /**
     * Pay the mana cost of the card this same activation exiles as a cost — Back from the Brink's
     * "Exile a creature card from your graveyard and pay its mana cost". It always sits in a
     * [Composite] beside the `CostAtom.ExileFrom` that picks the card (`Costs.ExileAndPayItsManaCost`).
     *
     * The third member of the referenced-mana-cost family. [OwnManaCost] and
     * [AttachedPermanentManaCost] name an object the board already fixes when the activation is
     * announced; this one names an object the payer *chooses* while determining the total cost
     * (CR 601.2f), so it can't be lowered until that choice is on the action. The engine lowers it
     * to a plain mana [Atom] against the chosen card's printed cost (X counts as 0, CR 107.3h; a
     * double-faced card prices its front face), offers only cards whose cost the payer can afford —
     * never one with no mana cost (CR 118.6) — and asks which card even when only one qualifies:
     * the choice sets the price.
     */
    @SerialName("ExiledCardManaCost")
    @Serializable
    data object ExiledCardManaCost : AbilityCost {
        override val description: String = "pay its mana cost"
    }

    /** Tap enchanted creature as a cost on the Aura itself. */
    @SerialName("CostTapAttachedCreature")
    @Serializable
    data object TapAttachedCreature : AbilityCost {
        override val description: String = "Tap enchanted creature"
    }

    /** Loyalty cost for planeswalker abilities */
    @SerialName("CostLoyalty")
    @Serializable
    data class Loyalty(val change: Int) : AbilityCost {
        override val description: String = if (change >= 0) "+$change" else "$change"
    }

    /** A variable negative loyalty cost (−X), chosen when the ability is activated. */
    @SerialName("CostLoyaltyX")
    @Serializable
    data object LoyaltyX : AbilityCost {
        override val description: String = "−X"
    }

    /**
     * Forage: exile three cards from your graveyard or sacrifice a Food.
     * Used as an activated ability cost for Bloomburrow cards.
     */
    @SerialName("CostForage")
    @Serializable
    data object Forage : AbilityCost {
        override val description: String = "Forage"
    }

    /**
     * Blight N: put N -1/-1 counters on a creature you control.
     * Used as an activated ability cost (e.g., Gristle Glutton's "{T}, Blight 1:").
     * Requires at least one creature you control to activate.
     */
    @SerialName("CostBlight")
    @Serializable
    data class Blight(val amount: Int) : AbilityCost {
        override val description: String = "Blight $amount"
    }

    /**
     * Craft materials (CR 702.167a). The combined "Exile this permanent, Exile [filter] from
     * among permanents you control and/or [filter] cards from your graveyard" portion of the
     * Craft activated ability.
     *
     * Atomic because the self-exile and the materials-exile are a single named cost shape in
     * the Comprehensive Rules — pulling them apart would let a card pay one half without the
     * other. The mana portion stays as a separate [Mana] sub-cost combined via [Composite].
     *
     * Payment selects [minCount]+ materials from a **single combined pool** spanning the
     * activator's controlled battlefield permanents and graveyard cards matching [filter]
     * (CR 702.167b). The exiled materials are recorded on the source's
     * [com.wingedsheep.engine.state.components.battlefield.CraftedFromExiledComponent] so the
     * back face's CDA (Mastercraft Raptor's "power = total power of the exiled cards") can read
     * them after the source returns to the battlefield transformed.
     *
     * Pair with [com.wingedsheep.sdk.scripting.effects.ReturnSelfFromExileTransformedEffect]
     * as the ability effect and `timing = TimingRule.SorcerySpeed`.
     *
     * **Composition note.** The legal-action enumerator surfaces a Craft sub-cost as the sole
     * payload on [com.wingedsheep.engine.legalactions.AdditionalCostData]: any sibling
     * AdditionalCost-bearing sub-cost inside the same `Composite` (tap, sacrifice, discard,
     * counter-removal, …) will be dropped from the legal-action DTO. In practice the
     * `card { craft(...) }` helper only pairs Craft with `Mana`, which travels through the
     * separate mana-payment channel, so this is exhaustive. If you ever compose Craft with a
     * second AdditionalCost-bearing sub-cost, generalize `ActivatedAbilityEnumerator.buildAdditionalCostData`
     * to merge both payloads first.
     *
     * @property filter Material filter (typically the same one used in the Craft display text,
     *   e.g. `Filters.Dinosaur` for Saheeli's Lattice).
     * @property minCount Minimum number of materials to exile (1 for "one or more").
     * @property maxCount Maximum number of materials, or `null` for unbounded ("... or more").
     *   Most Craft costs name an exact count — "Craft with artifact" exiles exactly one
     *   artifact, "Craft with two creatures" exactly two — so those set `maxCount == minCount`;
     *   only "one or more" / "N or more" wordings leave it `null` (CR 702.167a).
     */
    @SerialName("CostCraft")
    @Serializable
    data class Craft(
        val filter: GameObjectFilter,
        val minCount: Int = 1,
        val maxCount: Int? = null,
        /**
         * Heterogeneous per-slot material filters (CR 702.167, e.g. Throne of the Grim Captain's
         * "Craft with a Dinosaur, a Merfolk, a Pirate, and a Vampire"). Each slot is filled by
         * exactly **one distinct** material, so validating a chosen set is a bipartite
         * perfect-matching problem — a single card carrying two of the named subtypes (a Merfolk
         * Pirate) can fill only one slot, and a naive per-subtype count check would double-count
         * it (see [com.wingedsheep.engine.handlers.costs.CraftSlotMatching] engine-side).
         *
         * Empty for the common homogeneous case ("Craft with artifact", "one or more Dinosaurs"),
         * where [filter]/[minCount]/[maxCount] alone describe the cost. When non-empty, [filter]
         * is the union ([GameObjectFilter.anyOf]) of the slot filters — so the flat candidate
         * gathering and legal-action paths (which read [filter]) keep working — and
         * [minCount] == [maxCount] == `slots.size`. Build via `craft(slots = ...)`.
         */
        val slots: List<GameObjectFilter> = emptyList(),
        /** The selected materials must all have a common card type before exile. */
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val sharedCardType: Boolean = false,
    ) : AbilityCost {
        /** The keyword spells out counts and omits the article in "Craft with artifact". */
        internal val materialDescription: String get() = materials(short = true)

        private fun materials(short: Boolean): String {
            if (slots.isNotEmpty()) {
                val nouns = slots.map { quantify(1, it.description) }
                return when (nouns.size) {
                    1 -> nouns.single()
                    2 -> nouns.joinToString(" and ")
                    else -> nouns.dropLast(1).joinToString(", ") + ", and " + nouns.last()
                }
            }

            val noun = filter.description
            if (minCount == 1 && maxCount == 1) return if (short) noun else quantify(1, noun)
            val minimum = if (short || (maxCount == null && minCount == 1)) numberToWord(minCount) else minCount.toString()
            val quantity = when (maxCount) {
                null -> "$minimum or more"
                minCount -> minimum
                else -> "$minimum to ${if (short) numberToWord(maxCount) else maxCount}"
            }
            return "$quantity ${pluralNounPhrase(noun)}"
        }

        override val description: String = buildString {
            append("Exile this permanent, Exile ")
            append(materials(short = false))
            if (slots.isNotEmpty()) {
                append(" from among permanents you control and/or cards in your graveyard")
            } else {
                append(if (maxCount == 1) " you control or " else " you control and/or ")
                val noun = filter.description
                append(if (maxCount == 1) quantify(1, "$noun card") else "$noun cards")
                append(" from your graveyard")
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): AbilityCost {
            val newFilter = filter.applyTextReplacement(replacer)
            val newSlots = slots.applyTextReplacement(replacer)
            val slotsChanged = newSlots !== slots
            return if (newFilter !== filter || slotsChanged) copy(filter = newFilter, slots = newSlots) else this
        }
    }
}

/**
 * An activated ability's own conditional cost reduction — see
 * [ActivatedAbility.conditionalCostReduction]. [reduction] is subtracted pip-wise (CR 118.7) from
 * the ability's mana cost while [condition] holds for the ability's source and controller.
 */
@Serializable
data class ConditionalCostReduction(
    val reduction: ManaCost,
    val condition: Condition
) : TextReplaceable<ConditionalCostReduction> {
    override fun applyTextReplacement(replacer: TextReplacer): ConditionalCostReduction {
        val newCondition = condition.applyTextReplacement(replacer)
        return if (newCondition !== condition) copy(condition = newCondition) else this
    }
}

/** Encoding reaches every nesting site; each reference to the granter has it in its serial name or its flag's name. */
private fun namesGrantingPermanent(element: JsonElement): Boolean = when (element) {
    is JsonObject -> element.any { (key, value) ->
        when (value) {
            is JsonPrimitive ->
                (key == "type" && ("GrantingSource" in value.content || "GrantingPermanent" in value.content)) ||
                    ("GrantingPermanent" in key && value.booleanOrNull == true)
            else -> namesGrantingPermanent(value)
        }
    }
    is JsonArray -> element.any(::namesGrantingPermanent)
    is JsonPrimitive -> false
}
