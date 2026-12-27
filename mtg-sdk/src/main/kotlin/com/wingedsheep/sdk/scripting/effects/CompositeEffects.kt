package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GiftKind
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.TriggerSpec
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Composite Effects
// =============================================================================

/**
 * Multiple effects that happen together.
 *
 * By default, [description] and [runtimeDescription] join each sub-effect's own text with
 * ". ", fusing the runs that only read as one sentence (a library search; a battlefield gather
 * and the step that consumes it; see [describeSteps]). For cards whose pipeline produces a verbose or implementation-leaking
 * join (e.g., intermediate `StoreNumber` steps), supply [descriptionOverride] to render
 * a single hand-written sentence instead. Use `{0}`, `{1}`, ... placeholders paired with
 * [descriptionAmounts] to interpolate evaluated dynamic values at runtime — the static
 * [description] leaves placeholders literal.
 */
@SerialName("Composite")
@Serializable
data class CompositeEffect(
    val effects: List<Effect>,
    val stopOnError: Boolean = false,
    val descriptionOverride: String? = null,
    val descriptionAmounts: List<DynamicAmount> = emptyList()
) : Effect {
    override val description: String =
        descriptionOverride ?: describeSteps(effects) { it.description }

    /** No override, no early stop: a sequence [Effect.then] may extend in place. */
    internal fun isPlainSequence(): Boolean =
        !stopOnError && descriptionOverride == null && descriptionAmounts.isEmpty()

    override fun runtimeDescription(resolver: (DynamicAmount) -> Int?): String {
        val template = descriptionOverride
            ?: return describeSteps(effects) { it.runtimeDescription(resolver) }
        var rendered = template
        descriptionAmounts.forEachIndexed { index, amount ->
            // Undeterminable slot: substitute the amount's own wording rather than a bogus "0".
            val value = resolver(amount)?.toString() ?: amount.description
            rendered = rendered.replace("{$index}", value)
        }
        return rendered
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newEffects = effects.applyTextReplacement(replacer)
        val newAmounts = descriptionAmounts.applyTextReplacement(replacer)
        return if (newEffects === effects && newAmounts === descriptionAmounts) this
        else copy(effects = newEffects, descriptionAmounts = newAmounts)
    }
}

/**
 * Represents a single mode in a modal spell.
 *
 * Each mode can have its own targeting requirements, allowing cards like
 * Cryptic Command where different modes need different targets.
 *
 * Modes can also carry per-mode costs for cards like Feed the Cycle
 * ("forage or pay {B}") where different modes have different costs.
 *
 * @property effect The effect when this mode is chosen
 * @property targetRequirements Targets required for this specific mode
 * @property description Human-readable description of the mode
 * @property additionalManaCost Extra mana added to the spell's cost when this mode is chosen (e.g., "{B}")
 * @property additionalCosts Per-mode additional costs (e.g., Forage). When non-null, overrides card-level additional costs.
 */
@Serializable
data class Mode(
    val effect: Effect,
    val targetRequirements: List<TargetRequirement> = emptyList(),
    /**
     * Always written. The default is re-derived from [effect] on decode, and a bound target's
     * noun ([EffectTarget.BoundVariable.requirementDescription]) is display-only state the JSON
     * doesn't carry — so an omitted description would come back as "Destroy target" where the
     * card said "Destroy target artifact" (a replay pin, a loaded card).
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.ALWAYS)
    val description: String = effect.description,
    val additionalManaCost: String? = null,
    val additionalCosts: List<AdditionalCost>? = null,
    /** Choosing this branch commits the caster to choosing a gift recipient before payment. */
    val giftKind: GiftKind? = null
) : TextReplaceable<Mode> {
    override fun applyTextReplacement(replacer: TextReplacer): Mode {
        val newEffect = effect.applyTextReplacement(replacer)
        val newTargets = targetRequirements.applyTextReplacement(replacer)
        val newAdditionalCosts = additionalCosts?.applyTextReplacement(replacer)
        return if (newEffect === effect && newTargets === targetRequirements &&
            newAdditionalCosts === additionalCosts) this
        else copy(effect = newEffect, targetRequirements = newTargets, additionalCosts = newAdditionalCosts)
    }

    companion object {
        /**
         * Create a mode with no targeting.
         */
        fun noTarget(effect: Effect, description: String = effect.description): Mode =
            Mode(effect, emptyList(), description)

        /**
         * Create a mode with a single target.
         */
        fun withTarget(effect: Effect, target: TargetRequirement, description: String = effect.description): Mode =
            Mode(effect, listOf(target), description)
    }
}

/**
 * Modal spell effect - choose one or more of several modes.
 * "Choose one — [Mode A] or [Mode B]"
 * "Choose two — [Mode A], [Mode B], [Mode C], or [Mode D]"
 * "Choose one or both — [Mode A], [Mode B]"
 * "Choose one or more —" (Escalate / Spree style, combined with [allowRepeat] on Spree)
 *
 * Each mode can have its own targeting requirements, which are combined
 * based on which modes are chosen when the spell is cast.
 *
 * Example (Cryptic Command):
 * ```kotlin
 * ModalEffect(
 *     modes = listOf(
 *         Mode.withTarget(CounterSpellEffect, TargetObject(filter = TargetFilter.SpellOnStack), "Counter target spell"),
 *         Mode.withTarget(MoveToZoneEffect(EffectTarget.ContextTarget(0), Zone.Hand), TargetObject(filter = TargetFilter.Permanent), "Return target permanent to its owner's hand"),
 *         Mode.noTarget(TapAllCreaturesEffect(CreatureGroupFilter.OpponentsControl), "Tap all creatures your opponents control"),
 *         Mode.noTarget(DrawCardsEffect(1), "Draw a card")
 *     ),
 *     chooseCount = 2
 * )
 * ```
 *
 * @property modes List of possible modes to choose from
 * @property chooseCount Maximum number of modes to choose (default 1)
 * @property minChooseCount Minimum number of modes to choose. Defaults to [chooseCount]
 *           (i.e. "choose exactly N"). Set lower for "choose one or both" / "choose one or more" (rules 700.2).
 * @property allowRepeat If true, the same mode index may be chosen more than once
 *           (rules 700.2d — Escalate/Spree-style).
 * @property additionalManaCostPerExtraMode Additional cost paid for each chosen mode beyond the
 *           first. Models escalate without assigning a cost to any particular printed mode.
 * @property additionalCostPerExtraMode The non-mana sibling of [additionalManaCostPerExtraMode] —
 *           escalate whose cost is a payable thing rather than mana ("Escalate—Discard a card",
 *           Collective Brutality; "Escalate—Tap an untapped creature you control", Collective
 *           Effort). Paid once for each mode chosen beyond the first, so with three modes chosen
 *           the caster discards two cards. The engine charges it as a single scaled cost
 *           (`atom.repeated(extraModes)`), which is what the flat payment channels can validate.
 *           A card may carry both this and [additionalManaCostPerExtraMode]; no printed card does.
 */
@SerialName("Modal")
@Serializable
data class ModalEffect(
    val modes: List<Mode>,
    val chooseCount: Int = 1,
    val minChooseCount: Int = chooseCount,
    val allowRepeat: Boolean = false,
    val additionalManaCostPerExtraMode: String? = null,
    val additionalCostPerExtraMode: com.wingedsheep.sdk.scripting.costs.CostAtom? = null,
    /**
     * If true, when this spell's `AdditionalCost.BlightOrPay` cost was paid via the
     * blight path, the effective number of modes the player must choose becomes
     * `modes.size` (i.e. all modes). When the blight path was not paid, the regular
     * [chooseCount]/[minChooseCount] apply. Models the "Choose one. If this spell's
     * additional cost was paid, choose both instead." pattern (e.g., Pyrrhic Strike).
     */
    val chooseAllIfBlightPaid: Boolean = false,
    /**
     * Optional runtime-evaluated upper bound on the number of modes that may be chosen.
     * When non-null, the engine evaluates this against the current game state and uses the
     * result as the effective maximum, clamped to `modes.size`. Two evaluation sites with
     * different floor semantics:
     *
     * - **Put-on-stack / resolution-time** (modal abilities): [dynamicMinChooseCount] supplies the
     *   floor when present; otherwise it is `0` ("choose up to"). [chooseCount] is ignored. A modal *triggered* ability evaluates it
     *   as the ability goes onto the stack (CR 603.3c, `TriggerProcessor`) and the result is then
     *   fixed; a modal *activated* ability evaluates it on resolution (`ModalEffectExecutor`). Used
     *   for "choose up to X" where X depends on game state rather than the cast (Riku of Many
     *   Paths — X is the number of modes the triggering modal spell chose). See
     *   [chooseUpToDynamic].
     * - **Cast-time** (modal *spells*, `ModalChooseCounts.forCast`): the floor comes from
     *   [dynamicMinChooseCount] if set and [minChooseCount] otherwise, so the effective range is
     *   `[floor, eval.coerceIn(floor, modes.size)]`. Models "Choose one. If [condition] as you cast
     *   this spell, you **may** choose two instead." (Flame of Anor): `chooseCount = 2,
     *   minChooseCount = 1` with a [DynamicAmount.Conditional] that yields 2 when the condition
     *   holds, else 1.
     */
    val dynamicChooseCount: com.wingedsheep.sdk.scripting.values.DynamicAmount? = null,
    /**
     * Optional runtime-evaluated *lower* bound, the mandatory sibling of [dynamicChooseCount].
     * Evaluated alongside the upper bound at cast time, trigger stacking, or effect resolution.
     *
     * The two exist because the printed wording splits: "you **may** choose two instead" leaves the
     * floor at one (Flame of Anor — set [dynamicChooseCount] alone), while "choose both **instead**"
     * does not (the Marvel Super Heroes teamwork modals — set both to the same [DynamicAmount], as
     * `teamworkModal { }` does). With only a ceiling, a player who paid the extra cost could still
     * take a single mode, which no printed card allows.
     *
     * For modal abilities, omitting this preserves the default floor of 0 ("choose up to").
     */
    val dynamicMinChooseCount: com.wingedsheep.sdk.scripting.values.DynamicAmount? = null,
    /**
     * "Choose one that hasn't been chosen" (e.g., Gandalf the Grey). When `true`, the
     * engine remembers which modes the *source permanent* has already chosen across the
     * game (in a per-source memory component) and excludes those modes from every later
     * presentation of this modal effect. Once all modes have been chosen, the ability has
     * no legal mode and resolves as a no-op. The memory is keyed to the source object and
     * persists while it remains the same object on the battlefield (CR 700.4 object
     * identity); it resets if the permanent leaves and returns as a new object.
     *
     * Only meaningful for repeatable modal *abilities* (triggered/activated) on a
     * persistent source — not modal spells, which are one-shot.
     */
    val excludePreviouslyChosenModes: Boolean = false,
    /**
     * "Choose one that hasn't been chosen this turn" (e.g., Breeches, Eager Pillager). The
     * turn-scoped sibling of [excludePreviouslyChosenModes]: when `true`, the engine remembers
     * which modes the *source permanent* has chosen **during the current turn** (in a per-source
     * memory component cleared each cleanup step) and excludes those modes from every later
     * presentation of this modal effect *this turn*. The memory resets at end of turn, so every
     * mode is available again next turn. Once all modes have been chosen this turn, the ability
     * has no legal mode and resolves as a no-op (CR 700.2b — a modal triggered ability with no
     * chosen mode is removed from the stack; and the card's own ruling).
     *
     * Like [excludePreviouslyChosenModes], the memory is keyed to the source object (CR 700.4
     * object identity), so two copies of the same source track their chosen modes independently.
     * Only meaningful for repeatable modal *abilities* (triggered/activated) that can fire more
     * than once per turn — not modal spells. Mutually exclusive with [excludePreviouslyChosenModes].
     */
    val excludeModesChosenThisTurn: Boolean = false,
    /**
     * Whether choosing among [modes] makes this a *modal spell* in MTG terms (rules
     * 700.2). `true` for printed "Choose one — • X • Y" wording; `false` when this
     * data class is used as an implementation shortcut for a non-modal mechanic —
     * notably Gift ("you may promise an opponent a gift as you cast this spell"),
     * which models a yes/no cost decision as two modes but is *not* a modal spell.
     * `SpellCastEvent.chosenModesCount` is reported as 0 when this is `false`, so
     * `SpellCastPredicate.IsModal` and `ContextPropertyKey.MODES_CHOSEN_ON_TRIGGERING_SPELL`
     * see only true modal spells.
     */
    val countsAsModalSpell: Boolean = true,
    /**
     * "You **may** choose two" (Shadrix Silverquill): the controller may pick no modes at all,
     * but once they pick one they are held to the printed `[minChooseCount, chooseCount]`. So
     * `chooseCount = 2` with this set allows exactly zero or two modes — never one, which
     * `minChooseCount = 0` alone would allow (Shadrix's ruling). Choosing none removes the
     * ability from the stack (CR 603.3c). Read where a modal *triggered* ability announces its
     * modes (`TriggerProcessor`); every printed card with this wording is a triggered ability.
     */
    val mayChooseNone: Boolean = false,
    /**
     * "Each mode must target a different player" (Shadrix Silverquill, Vindictive Lich, Balor, the
     * TMNT duos): no object or player may be a target of more than one chosen mode. The engine
     * only offers a mode when the modes picked so far plus it can still be given distinct targets
     * (and enough of them to reach the minimum), and narrows each later mode's legal targets to
     * the ones the earlier modes didn't take — so with one opponent, Vindictive Lich can choose
     * only one of its opponent modes. Read on the triggered-ability announcement path, like
     * [mayChooseNone].
     */
    val eachModeTargetsDifferent: Boolean = false,
    /**
     * "Choose one at random" (Summon: Magus Sisters, Outlaws' Merriment, Umaro, Raging Yeti): the
     * controller doesn't pick — the engine draws the mode uniformly from the game's seeded RNG as
     * the ability goes onto the stack, before targets are chosen, so players respond knowing it
     * (CR 603.3c; Magus Sisters' rulings). Only modes that could legally be chosen are in the draw:
     * a mode with no legal target is excluded, and if none can be chosen the ability is removed
     * from the stack. Exactly one mode is drawn, so [chooseCount] must be 1. Read where a modal
     * *triggered* ability announces its modes (`TriggerProcessor`), like [mayChooseNone]; every
     * printed card with this wording is a triggered ability. Use [chooseOneAtRandom].
     */
    val chooseAtRandom: Boolean = false,
    /** For "An opponent chooses one", the caster picks that opponent before announcing targets. */
    val modeChooser: Player = Player.You,
) : Effect {
    init {
        require(modeChooser == Player.You || (modeChooser == Player.ChosenOpponent && !chooseAtRandom))
        require(!chooseAtRandom || (chooseCount == 1 && minChooseCount == 1 && dynamicChooseCount == null)) {
            "chooseAtRandom draws exactly one mode: chooseCount and minChooseCount must be 1, with no dynamicChooseCount"
        }
    }

    override val description: String = buildString {
        append(when {
            modeChooser == Player.ChosenOpponent -> "An opponent chooses "
            mayChooseNone -> "You may choose "
            else -> "Choose "
        })
        when {
            chooseAtRandom -> append("one at random")
            excludeModesChosenThisTurn -> append("one that hasn't been chosen this turn")
            excludePreviouslyChosenModes -> append("one that hasn't been chosen")
            dynamicChooseCount != null -> {
                append("up to ")
                append(dynamicChooseCount.description)
            }
            minChooseCount < chooseCount && chooseCount == 2 && modes.size == 2 -> append("one or both")
            minChooseCount < chooseCount -> append("one or more")
            else -> when (chooseCount) {
                1 -> append("one")
                2 -> append("two")
                3 -> append("three")
                else -> append(chooseCount)
            }
        }
        if (eachModeTargetsDifferent) {
            val allPlayers = modes.all { mode ->
                mode.targetRequirements.all {
                    it is com.wingedsheep.sdk.scripting.targets.TargetPlayer ||
                        it is com.wingedsheep.sdk.scripting.targets.TargetOpponent
                }
            }
            append(if (allPlayers) ". Each mode must target a different player" else ". Each mode must have a different target")
        }
        append(" —\n")
        modes.forEachIndexed { index, mode ->
            append("• ")
            append(mode.description)
            if (index < modes.lastIndex) append("\n")
        }
        if (allowRepeat) {
            append("\nYou may choose the same mode more than once.")
        }
        if (chooseAllIfBlightPaid) {
            append("\nIf this spell's additional cost was paid, choose all instead.")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newModes = modes.applyTextReplacement(replacer)
        val newDynamicChooseCount = dynamicChooseCount?.applyTextReplacement(replacer)
        val newDynamicMinChooseCount = dynamicMinChooseCount?.applyTextReplacement(replacer)
        val newAdditionalCostPerExtraMode = additionalCostPerExtraMode?.applyTextReplacement(replacer)
        return if (newModes === modes && newDynamicChooseCount === dynamicChooseCount &&
            newDynamicMinChooseCount === dynamicMinChooseCount &&
            newAdditionalCostPerExtraMode === additionalCostPerExtraMode) this
        else copy(modes = newModes, dynamicChooseCount = newDynamicChooseCount,
            dynamicMinChooseCount = newDynamicMinChooseCount,
            additionalCostPerExtraMode = newAdditionalCostPerExtraMode)
    }

    companion object {
        /**
         * Create a simple modal effect with effects that have no targeting.
         * Backwards compatible with the old List<Effect> pattern.
         */
        fun simple(effects: List<Effect>, chooseCount: Int = 1): ModalEffect =
            ModalEffect(effects.map { Mode.noTarget(it) }, chooseCount)

        /**
         * Create a choose-one modal effect.
         *
         * @param countsAsModalSpell Pass `false` for non-modal mechanics (Gift) that
         *   reuse this data class to model a binary choice — see [ModalEffect.countsAsModalSpell].
         */
        fun chooseOne(vararg modes: Mode, countsAsModalSpell: Boolean = true): ModalEffect =
            ModalEffect(modes.toList(), 1, countsAsModalSpell = countsAsModalSpell)

        /**
         * Create a "choose one that hasn't been chosen" modal effect (Gandalf the Grey).
         * The source permanent remembers which modes it has chosen across the game and
         * never offers them again. When all modes have been chosen the ability does
         * nothing. Intended for repeatable modal triggered/activated abilities, so it is
         * not flagged as a modal *spell*.
         */
        fun chooseOneNotYetChosen(vararg modes: Mode): ModalEffect =
            ModalEffect(
                modes = modes.toList(),
                chooseCount = 1,
                excludePreviouslyChosenModes = true,
                countsAsModalSpell = false
            )

        /**
         * Create a "choose one that hasn't been chosen this turn" modal effect (Breeches,
         * Eager Pillager). The turn-scoped sibling of [chooseOneNotYetChosen]: the source
         * permanent remembers which modes it has chosen *this turn* and never offers them again
         * until the memory resets at end of turn, so across all of a turn's triggers each mode is
         * chosen at most once. When every mode has been chosen this turn the ability does nothing.
         * Intended for repeatable modal triggered/activated abilities, so it is not a modal spell.
         */
        fun chooseOneNotYetChosenThisTurn(vararg modes: Mode): ModalEffect =
            ModalEffect(
                modes = modes.toList(),
                chooseCount = 1,
                excludeModesChosenThisTurn = true,
                countsAsModalSpell = false
            )

        /**
         * Create a "choose one at random" modal effect (Summon: Magus Sisters). The engine draws
         * the mode from the modes that could legally be chosen as the triggered ability goes onto
         * the stack; the controller makes no choice. See [ModalEffect.chooseAtRandom].
         */
        fun chooseOneAtRandom(vararg modes: Mode): ModalEffect =
            ModalEffect(modes = modes.toList(), chooseCount = 1, chooseAtRandom = true)

        /**
         * Create a choose-two modal effect (Cryptic Command style).
         */
        fun chooseTwo(vararg modes: Mode): ModalEffect =
            ModalEffect(modes.toList(), 2)

        /**
         * Create a "choose up to X" modal effect where X is evaluated from a
         * [com.wingedsheep.sdk.scripting.values.DynamicAmount] — as the ability goes onto the stack
         * for a triggered ability (CR 603.3c), on resolution for an activated one. The player
         * may decline (pick 0) and may pick at most `min(X, modes.size)` total modes.
         * Mode repetition is not allowed by default (per CR-compliant "choose up to N")
         * — pass `allowRepeat = true` for Spree-style behavior.
         *
         * Used by triggered abilities like Riku of Many Paths.
         */
        fun chooseUpToDynamic(
            dynamicMax: com.wingedsheep.sdk.scripting.values.DynamicAmount,
            vararg modes: Mode,
            allowRepeat: Boolean = false
        ): ModalEffect = ModalEffect(
            modes = modes.toList(),
            chooseCount = modes.size,
            minChooseCount = 0,
            allowRepeat = allowRepeat,
            dynamicChooseCount = dynamicMax
        )
    }
}

/**
 * How to determine whether an [Effects.IfYouDo] action accomplished its work.
 */
@Serializable
sealed interface SuccessCriterion {
    /**
     * Infer success from the action's shape. The executor walks [Effects.IfYouDo.action]
     * for a terminal zone move — either a pipeline [MoveCollectionEffect] or a
     * single-target `MoveToZoneEffect` whose target is the source itself; if found, the
     * destination zone is snapshot pre-execution and counted as "succeeded" iff it grew
     * by at least one entry.
     *
     * Auto is only legal on actions whose shape it can actually infer ([canInfer]) —
     * card-load validation ([com.wingedsheep.sdk.tooling.CardValidator]) rejects
     * everything else. An action whose outcome isn't a zone-size delta (deal damage,
     * gain/lose life, …) must state its criterion explicitly ([Always] when performing
     * the action can't fail, [CollectionNonEmpty] to gate on a pipeline result) instead
     * of silently inheriting a fail-open "it happened".
     */
    @SerialName("SuccessCriterion.Auto")
    @Serializable
    data object Auto : SuccessCriterion {

        /**
         * Whether [Auto] can infer "did it happen" for [action]. This is the single
         * source of truth for the shape probe — the engine's gated-action executor
         * snapshots exactly the shapes accepted here, and card-load validation rejects
         * an [Auto] criterion on any action this returns false for.
         */
        fun canInfer(action: Effect): Boolean {
            terminalCollectionMove(action)?.let { return it.destination is CardDestination.ToZone }
            terminalSingleMove(action)?.let { return it.target is EffectTarget.Self }
            return false
        }

        /**
         * The last [MoveCollectionEffect] in execution order, or null when the shape
         * isn't recognized. Checked before [terminalSingleMove] so a pipeline ending in
         * a collection move keeps its semantics.
         */
        fun terminalCollectionMove(action: Effect): MoveCollectionEffect? = when (action) {
            is MoveCollectionEffect -> action
            is CompositeEffect -> action.effects.asReversed().firstNotNullOfOrNull { terminalCollectionMove(it) }
            else -> null
        }

        /**
         * The last single-target [MoveToZoneEffect] in execution order, or null when the
         * shape isn't recognized. Only a [EffectTarget.Self] target is inferable — other
         * targets can't be resolved to a destination zone owner without full target
         * resolution.
         */
        fun terminalSingleMove(action: Effect): MoveToZoneEffect? = when (action) {
            is MoveToZoneEffect -> action
            is CompositeEffect -> action.effects.asReversed().firstNotNullOfOrNull { terminalSingleMove(it) }
            else -> null
        }
    }

    /**
     * Action succeeded iff `pipeline.storedCollections[name].size >= min` after the
     * action runs. Use when [Auto] inference is wrong (e.g. multi-phase pipelines
     * where you want to gate on a specific intermediate result rather than the
     * terminal move's destination).
     */
    @SerialName("SuccessCriterion.CollectionNonEmpty")
    @Serializable
    data class CollectionNonEmpty(val name: String, val min: Int = 1) : SuccessCriterion

    /**
     * Action always counts as having happened. Equivalent to dropping the gate
     * entirely; mostly useful as the default fallback for unrecognized action shapes.
     */
    @SerialName("SuccessCriterion.Always")
    @Serializable
    data object Always : SuccessCriterion

    /**
     * Action succeeded iff the gated action actually *dealt damage* — at least one
     * point of damage was dealt by the effect's source during the action (a `DamageDealtEvent`
     * with `amount > 0` whose source is this ability's source). This distinguishes damage that
     * was really dealt from damage that was fully prevented or replaced (e.g. by a Circle of
     * Protection, a damage-prevention shield, or redirection), where no such event is emitted.
     *
     * Mishra's War Machine: "At the beginning of your upkeep, this creature deals 3 damage to you
     * unless you discard a card. If it deals damage to you this way, tap it." — `requireRecipient`
     * defaults to [DamageRecipient.Controller] so only damage that reached *you* counts.
     */
    @SerialName("SuccessCriterion.DamageDealt")
    @Serializable
    data class DamageDealt(
        val recipient: DamageRecipient = DamageRecipient.Controller
    ) : SuccessCriterion

    /**
     * Action succeeded iff the gated action actually *changed control* of a permanent — at least one
     * permanent moved from one controller to a different controller during the action (a
     * `ControlChangedEvent` whose old and new controllers differ). Use for "[a player] gains control
     * of [a permanent]. If they do, …" riders where the control change can silently fail to happen —
     * e.g. the donated permanent has already left the battlefield (or is no longer controlled by the
     * intended donor) by the time the ability resolves, so no control actually moves and the rider
     * must not fire.
     *
     * Stiltzkin, Moogle Merchant: "{2}, {T}: Target opponent gains control of another target
     * permanent you control. If they do, you draw a card." The control change is not a zone move, so
     * `Auto` can't infer it; this criterion gates the draw on the control actually moving.
     */
    @SerialName("SuccessCriterion.ControlChanged")
    @Serializable
    data object ControlChanged : SuccessCriterion

    /** Action actually placed at least one counter, after prevention and replacement effects. */
    @SerialName("SuccessCriterion.CountersAdded")
    @Serializable
    data object CountersAdded : SuccessCriterion

    /**
     * Action succeeded iff the gated action actually *removed a counter* — at least one
     * `CountersRemovedEvent` with a positive amount was emitted during the action. Use for the
     * "Remove a [kind] counter from [permanent]. If you do, …" shape, where the removal silently
     * does nothing when the permanent carries no such counter (or has left the battlefield):
     * counter removal is not a zone move, so `Auto` can't infer it, and `Always` would wrongly
     * fire the payoff on an empty permanent.
     *
     * Fishing Pole: "Whenever equipped creature becomes untapped, remove a bait counter from this
     * Equipment. If you do, create a 1/1 blue Fish creature token." — no bait counter means no Fish.
     */
    @SerialName("SuccessCriterion.CountersRemoved")
    @Serializable
    data object CountersRemoved : SuccessCriterion

    /**
     * Action succeeded iff the gated action actually *sacrificed a permanent* — at least one
     * `PermanentsSacrificedEvent` carrying a non-empty permanent list was emitted during the action.
     * Use for the "Sacrifice a [permanent]. If you do, …" shape: a sacrifice is a zone move, but which
     * permanent (and so whose graveyard) isn't known until the chooser decides at resolution, so
     * [Auto] can't infer it, and [Always] would wrongly fire the payoff for a player who controls
     * nothing to sacrifice.
     *
     * Garruk, the Veil-Cursed: "−1: Sacrifice a creature. If you do, search your library for a
     * creature card, reveal it, put it into your hand, then shuffle." Per the 2011-09-22 ruling the
     * ability doesn't target and "you must sacrifice a creature **if you control one**" — so an empty
     * board means no sacrifice and no search.
     */
    @SerialName("SuccessCriterion.PermanentsSacrificed")
    @Serializable
    data object PermanentsSacrificed : SuccessCriterion

    /**
     * Action succeeded iff the gated action actually *turned a permanent face up* — a
     * `TurnFaceUpEvent` was emitted during the action. Turning face up is not a zone move, so
     * [Auto] can't infer it, and [Always] would wrongly report success for the cases the rules
     * single out as failures.
     *
     * A `TurnFaceUpEffect` deliberately produces no such event when it can't do its work:
     * a manifested or cloaked permanent represented by an instant or sorcery card is revealed and
     * left face down (CR 701.40g / 701.58g), and a permanent that is already face up has nothing
     * to turn. Both are exactly the "you can't" the gate must catch.
     *
     * Etrata, Deadly Fugitive grants face-down creatures "{2}{U}{B}: Turn this creature face up.
     * **If you can't**, exile it, then you may cast the exiled card without paying its mana cost."
     * — the fallback lives in [GatedEffect.otherwise], so the primary instruction stays the gated
     * action rather than being re-encoded as a condition that would have to re-derive the engine's
     * own turn-up legality.
     */
    @SerialName("SuccessCriterion.TurnedFaceUp")
    @Serializable
    data object TurnedFaceUp : SuccessCriterion

    /**
     * Action succeeded iff the gated action actually *transformed a permanent* — a
     * `TransformedEvent` was emitted during the action (CR 701.27). Transforming is not a zone move,
     * so [Auto] can't infer it, and [Always] would report success for the cases the rules call
     * failures: a permanent that isn't a transforming double-faced permanent (a single-faced
     * token, or a single-faced permanent that became a copy of one) doesn't transform (CR 701.27c), and a daybound/nightbound permanent can't
     * transform except by its own keyword.
     *
     * Enduring Angel: "instead transform this creature and your life total becomes 3. Then if this
     * creature didn't transform this way, you lose the game."
     */
    @SerialName("SuccessCriterion.Transformed")
    @Serializable
    data object Transformed : SuccessCriterion

    /** Check the action's emitted events, including events accumulated across resolution prompts. */
    @SerialName("SuccessCriterion.Performed")
    @Serializable
    data class Performed(val action: Action) : SuccessCriterion

    @Serializable
    enum class Action {
        DREW_CARD, COUNTERED_ABILITY, FOUGHT, DESTROYED, EXILED, RETURNED_TO_HAND, MOVED_TO_LIBRARY
    }
}

/**
 * Which recipient a [SuccessCriterion.DamageDealt] gate cares about.
 */
@Serializable
enum class DamageRecipient {
    /** Any recipient — succeeds if the source dealt damage to anything. */
    Any,

    /** Only damage dealt to the ability's controller ("...damage to you this way"). */
    Controller
}

/**
 * "Behold a [filter]" as a resolution-time effect (CR: a player beholds a permanent by either
 * choosing a matching permanent they control or revealing a matching card from their hand).
 * Unlike the cast-time [AdditionalCost.Behold] (on its own or as an [AdditionalCost.OrPay] leg),
 * this is the
 * *effect-side* behold used inside abilities such as Sarkhan, Dragon Ascendant's ETB
 * ("you may behold a Dragon. If you do, create a Treasure token.").
 *
 * The behold is optional: the player may decline (or be unable to behold if they control no
 * matching permanent and hold no matching card), in which case [ifBeheld] does not run. When a
 * choice is made, a matching hand card is revealed (battlefield permanents are merely chosen,
 * not revealed) and [ifBeheld] runs. No information about the beheld object is otherwise stored —
 * per the "behold reveals are identity, not parameters" principle, this effect only models the
 * Dragon-storm behold-then-payoff shape.
 *
 * @property filter Which permanents/cards qualify to be beheld
 * @property ifBeheld Effect that runs only if the player successfully beholds
 * @property otherwise Effect that runs only if the player doesn't behold — declined, or had
 *   nothing to behold ("you may behold a Jace. If you don't, this land enters tapped." —
 *   Theorist's Sanctum, wrapped in `OnEnterRunEffect`)
 */
@SerialName("Behold")
@Serializable
data class BeholdEffect(
    val filter: GameObjectFilter = GameObjectFilter.Any,
    val ifBeheld: Effect? = null,
    val otherwise: Effect? = null
) : Effect {
    override val description: String = buildString {
        val filterDesc = filter.description
        val article = if (filterDesc.firstOrNull()?.lowercase() in listOf("a", "e", "i", "o", "u")) "an" else "a"
        append("You may behold $article $filterDesc")
        if (ifBeheld != null) append(". If you do, ${ifBeheld.description.replaceFirstChar { it.lowercase() }}")
        if (otherwise != null) append(". If you don't, ${otherwise.description.replaceFirstChar { it.lowercase() }}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newIfBeheld = ifBeheld?.applyTextReplacement(replacer)
        val newOtherwise = otherwise?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newIfBeheld !== ifBeheld || newOtherwise !== otherwise)
            copy(filter = newFilter, ifBeheld = newIfBeheld, otherwise = newOtherwise) else this
    }
}

/**
 * Reflexive trigger - "When you do, [effect]."
 *
 * Used for abilities that trigger from the resolution of another effect.
 * Example: Heart-Piercer Manticore - "You may sacrifice another creature.
 *          When you do, deal damage equal to that creature's power."
 *
 * @property action The optional action (sacrifice, discard, etc.)
 * @property optional Whether the action is optional
 * @property reflexiveEffect The effect that happens "when you do"
 * @property reflexiveTargetRequirements Target requirements for the reflexive effect,
 *           selected AFTER the action completes (not when the trigger goes on the stack).
 *           Use this for cards like Wick's Patrol where the target depends on what the action did.
 */
@SerialName("ReflexiveTrigger")
@Serializable
data class ReflexiveTriggerEffect(
    val action: Effect,
    val optional: Boolean = true,
    val reflexiveEffect: Effect,
    val reflexiveTargetRequirements: List<TargetRequirement> = emptyList(),
    /** Optional hint text shown on the yes/no decision (e.g., keyword reminder text) */
    val hint: String? = null,
    /**
     * Optional override for the auto-generated description. Useful when the action or
     * reflexive effect is a pipeline whose composed description reads poorly (e.g.
     * blight expanded to its Gather/Select/AddCounters internals).
     */
    val descriptionOverride: String? = null
) : Effect {
    override val description: String = descriptionOverride ?: buildString {
        if (optional) append("You may ")
        append(action.description.replaceFirstChar { it.lowercase() })
        append(". When you do, ")
        append(reflexiveEffect.description.replaceFirstChar { it.lowercase() })
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAction = action.applyTextReplacement(replacer)
        val newReflexiveEffect = reflexiveEffect.applyTextReplacement(replacer)
        val newReflexiveTargetRequirements = reflexiveTargetRequirements.applyTextReplacement(replacer)
        return if (newAction !== action || newReflexiveEffect !== reflexiveEffect ||
            newReflexiveTargetRequirements !== reflexiveTargetRequirements)
            copy(action = newAction, reflexiveEffect = newReflexiveEffect,
                reflexiveTargetRequirements = newReflexiveTargetRequirements) else this
    }
}

/**
 * Announce that the cost of the source permanent's [keyword] was paid — "when this creature's echo
 * cost is paid" (Shah of Naar Isle). Emits `KeywordCostPaidEvent`, the event
 * [com.wingedsheep.sdk.scripting.EventPattern.KeywordCostPaidEvent] watches; changes nothing else.
 *
 * Composed by the engine as the paid tail of a [PayOrSufferEffect] whose [PayOrSufferEffect.keyword]
 * is set (the [com.wingedsheep.sdk.dsl.echo] builder's upkeep payment), and by the
 * [com.wingedsheep.sdk.dsl.cumulativeUpkeep] builders as the paid branch of theirs. Card authors should not use
 * it directly.
 */
@SerialName("EmitKeywordCostPaidEvent")
@Serializable
data class EmitKeywordCostPaidEventEffect(val keyword: Keyword) : Effect {
    // Intentionally blank: this is an internal keyword-ability tail with no player-facing text.
    override val description: String = ""
}

/**
 * Generic "unless" effect for punisher mechanics.
 * "Do [suffer], unless you [cost]."
 *
 * This is a unified effect that handles:
 * - "Sacrifice this unless you discard a land card" (Thundering Wurm)
 * - "Sacrifice this unless you sacrifice three Forests" (Primeval Force)
 * - Similar punisher-style effects
 *
 * @property cost The cost that can be paid to avoid the consequence
 * @property suffer The consequence if the cost is not paid
 * @property onPaid What happens once the cost *is* paid, in the same resolution, under the ability's
 *   controller. Null (the default) when paying only avoids [suffer]. For "you may [cost]. If you
 *   do, …", with nothing suffered, use `Effects.MayPay`.
 * @property keyword The keyword whose cost this is — Echo's upkeep payment ([com.wingedsheep.sdk.dsl.echo]).
 *   Null (the default) for a plain "unless". A keyword cost is identifiable to the rest of the game:
 *   paying it announces `KeywordCostPaidEvent` ("when this creature's echo cost is paid", Shah of
 *   Naar Isle), and a [com.wingedsheep.sdk.scripting.FreeKeywordCosts] grant the payer controls
 *   offers {0} beside it (Thick-Skinned Goblin).
 * @property player Who must make the choice (defaults to controller)
 * @property consequenceDescription The prompt's words for what happens if the cost isn't paid
 */
@SerialName("PayOrSuffer")
@Serializable
data class PayOrSufferEffect(
    val cost: PayCost,
    val suffer: Effect,
    val player: EffectTarget = EffectTarget.Controller,
    /**
     * The consequence clause of the player-facing prompt ("Pay {2} or **…**?"), in the card's own
     * words. Null generates it from [suffer], which is right for the common case where the payer is
     * the ability's controller.
     *
     * It stops being right as soon as [player] routes the question elsewhere. An effect description
     * is an imperative fragment addressed to the ability's controller — [GainControlEffect] renders
     * "gain control of target" — so asking an *opponent* that question inverts who does what:
     * Scarwood Bandits asked its victim "Pay {2} or gain control of target for as long as this
     * creature remains on the battlefield?", offering them the theft they were the subject of.
     * The unresolved "target" and "this creature" are the same fragment's other half — placeholders
     * that read as the card's text, not as this game's board.
     *
     * Write this out whenever [player] is not the controller, and whenever the generated text would
     * name a placeholder the player can't resolve.
     */
    val consequenceDescription: String? = null,
    val onPaid: Effect? = null,
    val keyword: Keyword? = null
) : Effect {
    override val description: String = buildString {
        append("${suffer.description} unless you ${cost.description}")
        onPaid?.description?.takeIf { it.isNotBlank() }?.let { append(". If you do, $it") }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCost = cost.applyTextReplacement(replacer)
        val newSuffer = suffer.applyTextReplacement(replacer)
        val newIfPaid = onPaid?.applyTextReplacement(replacer)
        return if (newCost !== cost || newSuffer !== suffer || newIfPaid !== onPaid)
            copy(cost = newCost, suffer = newSuffer, onPaid = newIfPaid) else this
    }
}

/**
 * The earliest turn a step-based [CreateDelayedTriggerEffect] may fire. A single
 * mutually-exclusive axis (replaces the former onControllerNextTurn / skipCurrentTurn
 * booleans, whose presence/absence encoded these three states).
 *
 * Orthogonal to [CreateDelayedTriggerEffect.fireOnPlayer], which gates *whose* turn the
 * trigger may fire on, not *which* turn is the earliest eligible one.
 */
@Serializable
enum class DelayedTriggerTiming {
    /**
     * No turn floor: the trigger fires at the next upcoming occurrence of its step,
     * which may be the current turn. Default — Astral Slide-style exile-until-end-step.
     */
    @SerialName("CurrentTurnOrLater")
    CURRENT_TURN_OR_LATER,

    /**
     * "At the beginning of your next end step" timing: the current turn's end step
     * still qualifies if it hasn't begun yet; only once it has started (END or CLEANUP
     * on the controller's turn) does the trigger defer to the controller's following
     * turn. Typically paired with `fireOnPlayer = PlayerRef(Player.You)`. (Dragonhawk,
     * Fate's Tempest.)
     */
    @SerialName("NextEndStep")
    NEXT_END_STEP,

    /**
     * "On your next turn" timing: the current turn never qualifies, regardless of step;
     * the trigger fires no earlier than the next turn. Pair with
     * `fireOnPlayer = PlayerRef(Player.You)` to land on the controller's upcoming own turn
     * rather than an intervening opponent turn. (Kav Landseeker.)
     */
    @SerialName("NextTurn")
    NEXT_TURN,

    /**
     * "…the next [step] **this turn**": no turn floor, but the trigger is discarded at end of turn
     * if that step never comes around again. Feral Encounter ("at the beginning of the next combat
     * phase this turn") is the shape — cast it in a postcombat main phase and the ability simply
     * never triggers, rather than lying in wait for the opponent's combat.
     *
     * [CURRENT_TURN_OR_LATER] is the open-ended cousin: it also allows the current turn but keeps
     * waiting across turn boundaries, which is what "at the beginning of the next end step" wants.
     */
    @SerialName("ThisTurnOnly")
    THIS_TURN_ONLY
}

/**
 * Which beginnings a step-based [CreateDelayedTriggerEffect] waits for: its [step][CreateDelayedTriggerEffect.step]
 * exactly, or any step of the same kind. A separate axis from [DelayedTriggerTiming] (the earliest
 * *turn*) and [CreateDelayedTriggerEffect.fireOnPlayer] (*whose* turn), because it decides which
 * *step* of a turn qualifies.
 */
@Serializable
enum class DelayedTriggerStepScope {
    /** Only the beginning of the named step itself — "at the beginning of the next end step". */
    @SerialName("Step")
    STEP,

    /**
     * The beginning of whichever main phase comes next — "at the beginning of your next main
     * phase". The precombat and postcombat main phases are individually and collectively "the main
     * phase" (CR 505.1), and an additional main phase is a postcombat main phase (CR 505.1a), so
     * cast during your precombat main phase or your combat phase, the trigger fires in that turn's
     * postcombat main phase (Mana Drain's ruling). The `step` it pairs with must be a main phase.
     */
    @SerialName("AnyMainPhase")
    ANY_MAIN_PHASE;

    /**
     * Whether the beginning of [current] fires a trigger scheduled for [scheduled] under this scope.
     * [ANY_MAIN_PHASE] ignores [scheduled]; [CreateDelayedTriggerEffect]'s `init` guard is what
     * keeps it a main phase.
     */
    fun matches(scheduled: com.wingedsheep.sdk.core.Step, current: com.wingedsheep.sdk.core.Step): Boolean = when (this) {
        STEP -> scheduled == current
        ANY_MAIN_PHASE -> current.isMainPhase
    }
}

/**
 * Create a delayed triggered ability that fires at a specific step.
 *
 * When executed, bakes any context-dependent target references (ContextTarget)
 * into concrete SpecificEntity references so the delayed trigger fires correctly
 * even after the original execution context is gone.
 *
 * Used for Astral Slide-style exile-until-end-step effects:
 * ```kotlin
 * CompositeEffect(listOf(
 *     MoveToZoneEffect(ContextTarget(0), Zone.EXILE),
 *     CreateDelayedTriggerEffect(
 *         step = Step.END,
 *         effect = MoveToZoneEffect(ContextTarget(0), Zone.BATTLEFIELD)
 *     )
 * ))
 * ```
 *
 * @param step The step at which the delayed trigger fires
 * @param effect The effect to execute when the trigger fires
 */
@SerialName("CreateDelayedTrigger")
@Serializable
data class CreateDelayedTriggerEffect(
    val step: Step? = null,
    val effect: Effect,
    /**
     * Event-based trigger. When non-null, the delayed trigger fires whenever
     * an event matching this TriggerSpec occurs (scoped to [watchedTarget] if set),
     * and remains resident until [expiry] removes it. When null, the delayed
     * trigger is step-based (fires at the beginning of [step]).
     */
    val trigger: TriggerSpec? = null,
    /**
     * For event-based delayed triggers: the entity that scopes the trigger.
     * The trigger only fires for events sourced from this entity. Context
     * references (e.g. ContextTarget(0)) are baked into a concrete entity id
     * at creation time by CreateDelayedTriggerExecutor. On a spell-cast trigger the watched
     * entity is either a player — the **caster** it waits on ("that player … whenever they cast a
     * spell", Nuka-Nuke Launcher) — or a card — the **spell** it waits on ("when you cast *that card*
     * this turn", Havengul Lich), matching only the spell that card became by its very next zone
     * change (CR 400.7). Either way the spell remains the triggering entity.
     *
     * For step-based delayed triggers (no [trigger]) there is no event to scope, so the baked
     * entity instead becomes the fired trigger's *triggering entity* — reachable from the effect
     * as `EffectTarget.TriggeringEntity`, in an effect and in a filter alike. That is
     * how "at end of combat, destroy all creatures that blocked or were blocked by **it** this
     * turn" (Gaze of the Gorgon) remembers which creature "it" was. Ignored when [fireOnPlayer]
     * is set, which already names the triggering player.
     */
    val watchedTarget: EffectTarget? = null,
    /**
     * For event-based delayed triggers: scopes the trigger to events whose *recipient*
     * (the damaged / targeted entity) is this target. Whereas [watchedTarget] narrows by
     * the event's **source**, [watchedRecipient] narrows by the event's **recipient** — i.e.
     * "whenever a creature you control deals combat damage to *that player* this turn"
     * (Great Train Heist). Context references (e.g. ContextTarget(0) for the chosen opponent)
     * are baked into a concrete entity id at creation time by CreateDelayedTriggerExecutor.
     * Currently honored for [com.wingedsheep.sdk.scripting.EventPattern.DealsDamageEvent].
     */
    val watchedRecipient: EffectTarget? = null,
    /**
     * For event-based delayed triggers: when the ability is removed.
     */
    val expiry: DelayedTriggerExpiry = DelayedTriggerExpiry.EndOfTurn,
    /**
     * For event-based delayed triggers: when true the ability is a *one-shot* — it is
     * removed the first time it fires, then it's gone (e.g. "when you **next** attack this
     * turn, …", "when you next cast a spell this turn, …"). When false (default) the trigger
     * fires every matching event until [expiry] removes it (e.g. double-strike combat damage).
     * Ignored for step-based triggers, which are always consumed on fire.
     */
    val fireOnce: Boolean = false,
    /**
     * For step-based delayed triggers: keep the trigger resident after it fires so it repeats at
     * every matching step until [expiry]. The default preserves the ordinary one-shot "at the
     * beginning of the next ..." shape.
     */
    val repeatAtEachMatchingStep: Boolean = false,
    /**
     * The earliest turn this step-based delayed trigger may fire. See
     * [DelayedTriggerTiming]. Orthogonal to [fireOnPlayer], which gates *whose* turn the
     * trigger fires on (not *which* turn is the earliest eligible one).
     */
    val timing: DelayedTriggerTiming = DelayedTriggerTiming.CURRENT_TURN_OR_LATER,
    /**
     * Which step beginnings fire this step-based delayed trigger: [step] exactly (default), or any
     * main phase ("your next main phase"). See [DelayedTriggerStepScope].
     */
    val stepScope: DelayedTriggerStepScope = DelayedTriggerStepScope.STEP,
    /**
     * Target requirement chosen *each time* the delayed trigger fires. Used for delayed
     * triggers whose effect targets, e.g. "Whenever you cast a noncreature spell this turn,
     * **target** creature you control gains double strike" (Rediscover the Way). The chosen
     * target is exposed to [effect] as [com.wingedsheep.sdk.scripting.targets.EffectTarget.ContextTarget].
     * Null for non-targeting delayed triggers (the common case).
     */
    val targetRequirement: TargetRequirement? = null,
    /**
     * Further target requirements beyond [targetRequirement], for a delayed trigger that targets
     * more than once — Feral Encounter's "at the beginning of the next combat phase this turn,
     * target creature you control deals damage equal to its power to up to one target creature you
     * don't control". They are exposed to [effect] as
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.ContextTarget] 1, 2, … in order, with
     * [targetRequirement] at index 0, and the whole list is chosen fresh each time the trigger fires.
     */
    val additionalTargetRequirements: List<TargetRequirement> = emptyList(),
    /**
     * For step-based delayed triggers: restrict firing to a specific player's matching step,
     * rather than every player's. Resolved to a concrete player entity id at scheduling time
     * by [com.wingedsheep.engine.handlers.effects.composite.CreateDelayedTriggerExecutor] and
     * also exposed as `triggeringPlayerId` / `triggeringEntityId` to [effect] when it fires,
     * so `EffectTarget.PlayerRef(Player.TriggeringPlayer)` inside [effect] resolves back to
     * the same player. Defaults to `null` (no player gate — fires on the next matching step of
     * any turn).
     *
     * This is the single "whose turn" gate. Common shapes:
     *  - `PlayerRef(Player.You)` — only on the controller's turn ("at the beginning of *your*
     *    next end step"; Dragonhawk, Kav Landseeker, Meandering Towershell).
     *  - `PlayerRef(Player.TriggeringPlayer)` — on the triggering/damaged player's turn ("at
     *    the beginning of *their* next draw step"; Nafs Asp).
     */
    val fireOnPlayer: EffectTarget? = null,
    /**
     * Names of the creating pipeline's stored collections the delayed ability remembers — "return
     * **those cards**", "return **that card** … attached to **that creature**" (Flickerform). A
     * delayed triggered ability still refers to the particular objects its creating effect named
     * (CR 603.7c), but the creating pipeline is gone by the time it fires; each named collection's
     * entity ids are copied onto the delayed trigger when it is created and seeded back into the
     * pipeline its effect resolves in, under the same names. Empty by default: nothing is carried.
     */
    val carryCollections: List<String> = emptyList(),
    /**
     * A cost a player may pay to stop this delayed trigger before it triggers — "… at the
     * beginning of your next upkeep step *unless that player or that planeswalker's controller
     * pays {U} before that step*" (Quenchable Fire). Paying is a special action (CR 116.2c), taken
     * any time the payer has priority while the trigger is still waiting, and removes it. Null
     * (the default): nobody can stop it. See [DelayedTriggerStopCost].
     */
    val stopCost: DelayedTriggerStopCost? = null,
    /**
     * For step-based delayed triggers: the intervening "if" clause (CR 603.4) — "at the beginning of
     * the next end step, *if you haven't cast it*, …" (Planeswalker's Mischief). Checked when the step
     * arrives, where a false clause uses the trigger up without putting it on the stack, and again as
     * it resolves. Both checks see [carryCollections] reduced to the objects still in the zone they
     * were captured in, so `Conditions.CollectionContainsMatch(carried)` asks whether any remain.
     */
    val interveningIf: Condition? = null
) : Effect {
    init {
        require(stepScope != DelayedTriggerStepScope.ANY_MAIN_PHASE || step?.isMainPhase == true) {
            "DelayedTriggerStepScope.ANY_MAIN_PHASE needs a main-phase step, got $step"
        }
        require(interveningIf == null || (step != null && trigger == null)) {
            "interveningIf is only checked for a step-based delayed trigger"
        }
    }

    override val description: String = when {
        trigger != null -> "create a delayed trigger that fires on ${trigger.event::class.simpleName}"
        stepScope == DelayedTriggerStepScope.ANY_MAIN_PHASE -> "create a delayed trigger at the beginning of the next main phase"
        step != null -> "create a delayed trigger at the beginning of the next ${step.displayName}"
        else -> "create a delayed trigger"
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newEffect = effect.applyTextReplacement(replacer)
        val newTrigger = trigger?.applyTextReplacement(replacer)
        val newTargetRequirement = targetRequirement?.applyTextReplacement(replacer)
        val newAdditionalTargetRequirements = additionalTargetRequirements.applyTextReplacement(replacer)
        val newIf = interveningIf?.applyTextReplacement(replacer)
        return if (newEffect !== effect || newTrigger !== trigger || newTargetRequirement !== targetRequirement ||
            newAdditionalTargetRequirements !== additionalTargetRequirements || newIf !== interveningIf)
            copy(effect = newEffect, trigger = newTrigger, targetRequirement = newTargetRequirement,
                additionalTargetRequirements = newAdditionalTargetRequirements, interveningIf = newIf) else this
    }
}

/**
 * The CR 116.2c special action on a [CreateDelayedTriggerEffect]: [payer] may pay [cost], any time
 * they have priority before the delayed trigger triggers, to remove it — "unless that player or that
 * planeswalker's controller pays {U} before that step" (Quenchable Fire). Once it has triggered,
 * paying no longer stops it; paying once removes it, so the action is taken at most once.
 *
 * @property cost The mana the payer spends.
 * @property payer Who may pay, baked when the delayed trigger is created. A player names that
 *   player; a permanent names whoever controls it when the action is taken ("that planeswalker's
 *   controller"), and nobody once that object has left the battlefield.
 */
@Serializable
data class DelayedTriggerStopCost(
    val cost: ManaCost,
    val payer: EffectTarget,
)

/**
 * Expiry rule for an event-based delayed triggered ability.
 */
@Serializable
sealed interface DelayedTriggerExpiry {
    /** Expires the first time the creating permanent untaps or leaves, even if tapped again. */
    @SerialName("DelayedTriggerExpiry.WhileSourceTapped")
    @Serializable
    data object WhileSourceTapped : DelayedTriggerExpiry

    /** Remove the delayed trigger at the end of the current turn. */
    @SerialName("DelayedTriggerExpiry.EndOfTurn")
    @Serializable
    data object EndOfTurn : DelayedTriggerExpiry

    /**
     * Never expire on a turn boundary — the delayed trigger persists across turns until it
     * fires (pair with `fireOnce = true`) or the game ends. Models watch-a-permanent-until-it-
     * leaves reflexive triggers that aren't scoped to the current turn, e.g. Zenos yae Galvus's
     * "When the chosen creature leaves the battlefield, transform Zenos yae Galvus." The
     * end-of-turn cleanup only removes [EndOfTurn] triggers, so a [Never] trigger is retained
     * automatically; a `fireOnce` trigger is still consumed the first time it fires.
     */
    @SerialName("DelayedTriggerExpiry.Never")
    @Serializable
    data object Never : DelayedTriggerExpiry

    /**
     * Remove the delayed trigger after the untap step of its **controller's** next turn — the
     * delayed-trigger analogue of [com.wingedsheep.sdk.scripting.Duration.UntilYourNextTurn], and
     * expired on the same post-untap hook so both wordings wear off at the same moment.
     *
     * Models "Until your next turn, whenever …" riders that install a watcher rather than a
     * continuous effect: Tamiyo, Field Researcher's +1 ("Until your next turn, whenever either of
     * those creatures deals combat damage, you draw a card"). Unlike [EndOfTurn] the trigger
     * survives the intervening opponents' turns, and unlike [Never] it does not outlive the
     * controller's next untap step.
     */
    @SerialName("DelayedTriggerExpiry.UntilControllersNextTurn")
    @Serializable
    data object UntilControllersNextTurn : DelayedTriggerExpiry

    /**
     * Remove the delayed trigger during the cleanup step of [player]'s **next** turn — "until the
     * end of *defending player's* next turn, whenever …" (Nuka-Nuke Launcher). The delayed-trigger
     * analogue of [com.wingedsheep.sdk.scripting.Duration.EndOfYourNextTurn], with the player made
     * an axis: [player] is resolved to a concrete player when the trigger is created, and the
     * current turn never counts, even when it is that player's.
     *
     * Not [UntilControllersNextTurn]: that one ends at the *beginning* of the turn (after its untap
     * step) and is keyed to the trigger's controller; this one lasts through the whole turn, of
     * any player. If [player] leaves the game the trigger is removed with them.
     */
    @SerialName("DelayedTriggerExpiry.EndOfPlayersNextTurn")
    @Serializable
    data class EndOfPlayersNextTurn(
        val player: EffectTarget = EffectTarget.PlayerRef(Player.You)
    ) : DelayedTriggerExpiry

    /**
     * Remove the delayed trigger when the current combat phase ends — the scope of a "this combat"
     * rider, which [EndOfTurn] is too coarse for once a turn has more than one combat phase.
     *
     * Goblin Flotilla (FEM) installs one per combat: "At the beginning of each combat, unless you
     * pay {R}, whenever this creature blocks or becomes blocked by a creature *this combat*, that
     * creature gains first strike until end of turn." Paying in the second combat must not leave
     * the first combat's unpaid watcher running.
     *
     * Expired alongside the removal of creatures from combat, on entry to the postcombat main
     * phase — the same moment the engine considers the combat phase over.
     */
    @SerialName("DelayedTriggerExpiry.EndOfCombat")
    @Serializable
    data object EndOfCombat : DelayedTriggerExpiry
}

/**
 * "Any player may [cost]." with branching outcomes based on whether anyone paid.
 *
 * Each player in APNAP order gets the chance to pay the cost. As soon as
 * any player does, [consequence] is executed and no further players are asked.
 * If no player pays, [consequenceIfNonePaid] is executed instead.
 *
 * This single primitive covers both directions of the template:
 *  - "any player may [cost]; if a player does, [X]" → set [consequence] (Prowling Pangolin).
 *  - "[X] unless any player pays [cost]" → set [consequenceIfNonePaid] (Aether Rift). Use the
 *    [com.wingedsheep.sdk.dsl.Effects.UnlessAnyPlayerPays] facade for this reading.
 *
 * Either consequence may be null (no effect for that branch). The effect runs inside a
 * pipeline transparently: the surrounding pipeline's stored collections / chosen values are
 * carried into whichever consequence fires, so a consequence can reference a collection built
 * earlier in the same resolution (e.g. "return the discarded card this way").
 *
 * Supported costs: [PayCost.Sacrifice] / tap (card selection) and [PayCost.PayLife] (yes/no).
 * A null [cost] is a **free choice** — "any opponent may have you put that card into your
 * graveyard" (Sin Prodder): nothing is paid, each asked player simply answers [prompt] yes or
 * no, and the first yes runs [consequence] exactly as a payment would.
 *
 * [storePayerAs] stores the player who paid (or said yes) in a pipeline collection that
 * [consequence] reads with `EffectTarget.PipelineTarget(storePayerAs)` — "if a player does, this
 * deals damage to *that player*". Only [consequence] sees it; [consequenceIfNonePaid] has no such
 * player.
 *
 * [eligiblePlayers] scopes *which* players are offered the choice, relative to the source's
 * controller: [Player.Each] (default) asks every player, [Player.EachOpponent] asks only the
 * controller's opponents ("any opponent may sacrifice a creature" — Desecration Demon). Only
 * multi-player group references are meaningful here; single-player refs fall back to that one
 * player.
 *
 * @property cost The cost any player may choose to pay; null for a free choice (see above)
 * @property consequence The effect that happens if a player pays (null = nothing)
 * @property consequenceIfNonePaid The effect that happens if no player pays (null = nothing)
 * @property eligiblePlayers Which players are offered the choice, relative to the controller
 * @property prompt The yes/no question put to each asked player, in their words. Required for a
 *   free choice (null [cost]); a payment's prompt is built from the cost itself.
 * @property storePayerAs Pipeline collection [consequence] reads the paying player from
 *   (`EffectTarget.PipelineTarget(storePayerAs)`); null when the consequence never names them.
 */
@SerialName("AnyPlayerMayPay")
@Serializable
data class AnyPlayerMayPayEffect(
    val cost: PayCost?,
    val consequence: Effect? = null,
    val consequenceIfNonePaid: Effect? = null,
    val eligiblePlayers: Player = Player.Each,
    val prompt: String? = null,
    val storePayerAs: String? = null,
    /** Read this spell's own mana cost, with its announced X, in place of a fixed cost. */
    val manaCostOfSpell: EffectTarget? = null,
    /** A player excluded from the offer, e.g. the player whose cast triggered the ability. */
    val except: Player? = null,
    /**
     * What happens if nobody pays, in the words of the player asked for mana ("Pay {2} or …"). Null
     * uses [consequenceIfNonePaid]'s own text, which speaks from the controller's side.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val consequenceDescription: String? = null,
) : Effect {
    init {
        require(manaCostOfSpell == null || cost == null)
        require(cost != null || manaCostOfSpell != null || prompt != null) { "A free-choice AnyPlayerMayPay (null cost) needs a prompt" }
    }

    override val description: String = buildString {
        val who = (if (except != null) "other " else "") +
            if (eligiblePlayers == Player.EachOpponent) "opponent" else "player"
        val offer = if (manaCostOfSpell != null) "pay that spell's mana cost" else cost?.description ?: "accept"
        when {
            consequenceIfNonePaid != null && consequence == null ->
                append("${consequenceIfNonePaid.description} unless any $who ${if (cost == null) "accepts" else offer}")
            else -> {
                append("Any $who may $offer.")
                if (consequence != null) append(" If a player does, ${consequence.description}.")
                if (consequenceIfNonePaid != null) append(" If no player does, ${consequenceIfNonePaid.description}.")
            }
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCost = cost?.applyTextReplacement(replacer)
        val newConsequence = consequence?.applyTextReplacement(replacer)
        val newConsequenceIfNonePaid = consequenceIfNonePaid?.applyTextReplacement(replacer)
        return if (newCost !== cost || newConsequence !== consequence || newConsequenceIfNonePaid !== consequenceIfNonePaid)
            copy(cost = newCost, consequence = newConsequence, consequenceIfNonePaid = newConsequenceIfNonePaid) else this
    }
}

// ForEachTargetEffect / ForEachPlayerEffect / ForEachInCollectionEffect (and the group
// siblings) live in ForEachEffects.kt — lowering facades over the unified ForEachEffect.

/**
 * Flip a coin. Execute one effect if you win, another if you lose.
 * "Flip a coin. If you win the flip, [wonEffect]. If you lose the flip, [lostEffect]."
 *
 * Used for cards like Skittish Valesk, Goblin Bomb, etc.
 *
 * @property wonEffect The effect that happens if the player wins the flip (null = nothing)
 * @property lostEffect The effect that happens if the player loses the flip (null = nothing)
 * @property hasWinner False when the text cares only about heads or tails ("if the coin comes up
 *   heads"): nobody wins or loses such a flip (CR 705.2), [wonEffect] is the heads branch and
 *   [lostEffect] the tails branch.
 */
@SerialName("FlipCoin")
@Serializable
data class FlipCoinEffect(
    val wonEffect: Effect? = null,
    val lostEffect: Effect? = null,
    /** Who flips, and so wins or loses. In a loop over players "you" is [Player.ControllerOfSource]. */
    val flipper: EffectTarget = EffectTarget.Controller,
    val hasWinner: Boolean = true
) : Effect {
    override val description: String = buildString {
        append("Flip a coin.")
        if (wonEffect != null) {
            append(if (hasWinner) " If you win the flip, " else " If the coin comes up heads, ")
            append("${wonEffect.description.replaceFirstChar { it.lowercase() }}.")
        }
        if (lostEffect != null) {
            append(if (hasWinner) " If you lose the flip, " else " If the coin comes up tails, ")
            append("${lostEffect.description.replaceFirstChar { it.lowercase() }}.")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newWon = wonEffect?.applyTextReplacement(replacer)
        val newLost = lostEffect?.applyTextReplacement(replacer)
        return if (newWon !== wonEffect || newLost !== lostEffect)
            copy(wonEffect = newWon, lostEffect = newLost) else this
    }
}

/**
 * Flip two coins. Execute different effects based on the combined outcome.
 * "Flip two coins. If both are heads, [bothHeadsEffect]. If both are tails, [bothTailsEffect]."
 *
 * Used for cards like Two-Headed Giant where two coins determine the outcome. Only the sides
 * matter, so nobody wins or loses these flips (CR 705.2).
 *
 * @property bothHeadsEffect Effect if both coins are heads (null = nothing)
 * @property bothTailsEffect Effect if both coins are tails (null = nothing)
 * @property mixedEffect Effect if one head and one tail (null = nothing, most common)
 */
@SerialName("FlipTwoCoins")
@Serializable
data class FlipTwoCoinsEffect(
    val bothHeadsEffect: Effect? = null,
    val bothTailsEffect: Effect? = null,
    val mixedEffect: Effect? = null
) : Effect {
    override val description: String = buildString {
        append("Flip two coins.")
        if (bothHeadsEffect != null) {
            append(" If both coins come up heads, ${bothHeadsEffect.description.replaceFirstChar { it.lowercase() }}.")
        }
        if (bothTailsEffect != null) {
            append(" If both coins come up tails, ${bothTailsEffect.description.replaceFirstChar { it.lowercase() }}.")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newHeads = bothHeadsEffect?.applyTextReplacement(replacer)
        val newTails = bothTailsEffect?.applyTextReplacement(replacer)
        val newMixed = mixedEffect?.applyTextReplacement(replacer)
        return if (newHeads !== bothHeadsEffect || newTails !== bothTailsEffect || newMixed !== mixedEffect)
            copy(bothHeadsEffect = newHeads, bothTailsEffect = newTails, mixedEffect = newMixed) else this
    }
}

/**
 * Flip [count] coins, then store the number that came up heads under [storeHeadsAs] in pipeline
 * `storedNumbers` so a later sub-effect in the same composite can scale off it via
 * [com.wingedsheep.sdk.scripting.values.DynamicAmount.VariableReference].
 *
 * The general "flip N coins and count the heads" primitive (CR 705). Unlike [FlipCoinEffect]
 * (one coin, branch on win/lose) and [FlipTwoCoinsEffect] (two coins, branch on the combined
 * outcome), this neither branches nor has a winner (CR 705.2) — it just tallies heads — so it composes with
 * any count-consuming effect. Each flip emits its own coin-flip event.
 *
 * Used by Ral Zarek, Guest Lecturer's ultimate ("Flip five coins. Target opponent skips their
 * next X turns, where X is the number of coins that came up heads."):
 * `FlipCoinsEffect(5, "heads")` then `SkipNextTurnEffect(target, count = VariableReference("heads"))`.
 *
 * @property count How many coins to flip.
 * @property storeHeadsAs Pipeline `storedNumbers` key the heads tally is written to.
 */
@SerialName("FlipCoins")
@Serializable
data class FlipCoinsEffect(
    val count: Int,
    val storeHeadsAs: String = "heads",
    /** True when the player wins or loses each flip, rather than counting sides. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val hasWinner: Boolean = false,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val dynamicCount: DynamicAmount? = null,
) : Effect {
    override val description: String = "Flip ${dynamicCount?.description ?: count} coins"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val rewritten = dynamicCount?.applyTextReplacement(replacer)
        return if (rewritten === dynamicCount) this else copy(dynamicCount = rewritten)
    }
}

/**
 * Flip coins one at a time until the flipper *loses* a flip or chooses to stop, then store how many
 * flips they won under [storeWinsAs] in pipeline `storedNumbers`.
 *
 * The open-ended sibling of [FlipCoinsEffect]: there the count is known up front and every coin is
 * flipped, here the count is discovered as you go and a lost flip ends the run immediately. That
 * asymmetry is the whole reason this is its own primitive rather than a `RepeatWhileEffect` over
 * [FlipCoinEffect] — a repeat condition is asked unconditionally after each body, so it cannot express
 * "stop *because* the flip was lost", and the repeat loop deliberately restarts each iteration from the
 * pristine pre-loop context, so a running tally could not survive the prompt between flips.
 *
 * The order within one iteration is flip → check → ask, which is what "after each flip, you choose
 * whether to continue flipping" means: the choice is only ever offered after a *won* flip, because a
 * lost flip has already ended the run.
 *
 * Losing the very first flip stores 0. Because an unread [storeWinsAs] resolves to 0
 * (`DynamicAmount.VariableReference` reads a missing key as zero), a card that gates its payoffs on
 * "if you win one or more flips" needs no separate "if you lose a flip, this has no effect" branch —
 * that sentence is the absence of every payoff.
 *
 * Used by Fiery Gambit ("Flip a coin until you lose a flip or choose to stop flipping"), whose three
 * payoff tiers are then plain `Compare(VariableReference(storeWinsAs), GTE, Fixed(n))` gates over the
 * one tally, and — with [mayStop] `false` — by Mirror March ("flip a coin until you lose a flip"),
 * whose run has no stop option at all: a won flip is followed by the next flip with no prompt.
 *
 * @property storeWinsAs Pipeline `storedNumbers` key the won-flip tally is written to.
 * @property mayStop Whether the flipper is offered "stop flipping" after each won flip ("…or choose
 *   to stop flipping"). `false` is the mandatory form: only a lost flip ends the run (bounded by the
 *   engine's coin-flip backstop when a forced-win effect means no flip can be lost).
 */
@SerialName("FlipCoinsUntilLoss")
@Serializable
data class FlipCoinsUntilLossEffect(
    val storeWinsAs: String = "wins",
    val mayStop: Boolean = true,
    /** Limit evaluated before the first flip. Zero publishes no wins without flipping. */
    val maxFlips: DynamicAmount? = null
) : Effect {
    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val limit = maxFlips?.applyTextReplacement(replacer)
        return if (limit !== maxFlips) copy(maxFlips = limit) else this
    }

    override val description: String = buildString {
        append("Flip a coin ")
        if (maxFlips != null) append("${maxFlips.description} times or ")
        append("until you lose a flip")
        if (mayStop) append(" or choose to stop flipping")
    }
}

// =============================================================================
// Budget Modal (Pawprint / Season Cycle)
// =============================================================================

/**
 * Represents a single mode in a budget modal spell.
 *
 * Each mode has a cost (in "pawprints" or other currency) and an effect.
 * Players can select modes multiple times as long as the total cost doesn't
 * exceed the budget.
 *
 * @property cost The cost of this mode (e.g., 1, 2, or 3 pawprints)
 * @property effect The effect when this mode is chosen
 * @property description Human-readable description of the mode
 */
@Serializable
data class BudgetMode(
    val cost: Int,
    val effect: Effect,
    val description: String = effect.description
) : TextReplaceable<BudgetMode> {
    override fun applyTextReplacement(replacer: TextReplacer): BudgetMode {
        val newEffect = effect.applyTextReplacement(replacer)
        return if (newEffect !== effect) copy(effect = newEffect) else this
    }
}

/**
 * Budget-based modal spell effect — "Choose up to N {P} worth of modes."
 *
 * Used by the Bloomburrow Season cycle (Season of Loss, Season of the Bold, etc.)
 * where each mode has a different cost and the player distributes a budget among them.
 * The same mode can be chosen multiple times. Modes execute in printed order.
 *
 * Example (Season of Loss):
 * ```kotlin
 * BudgetModalEffect(
 *     budget = 5,
 *     modes = listOf(
 *         BudgetMode(1, eachPlayerSacrificesCreature, "Each player sacrifices a creature"),
 *         BudgetMode(2, drawForDeadCreatures, "Draw a card for each creature that died this turn"),
 *         BudgetMode(3, opponentLosesLifeForGraveyard, "Each opponent loses X life")
 *     )
 * )
 * ```
 *
 * @property budget The total budget available (e.g., 5 pawprints)
 * @property modes The modes with their costs and effects
 */
@SerialName("BudgetModal")
@Serializable
data class BudgetModalEffect(
    val budget: Int,
    val modes: List<BudgetMode>
) : Effect {
    override val description: String = buildString {
        append("Choose up to $budget worth of modes:\n")
        modes.forEachIndexed { index, mode ->
            append("• (${mode.cost}) ${mode.description}")
            if (index < modes.lastIndex) append("\n")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newModes = modes.applyTextReplacement(replacer)
        return if (newModes === modes) this else copy(modes = newModes)
    }
}

// =============================================================================
// Repeat Conditions
// =============================================================================

/**
 * Determines whether a [RepeatWhileEffect] should repeat after each body execution.
 *
 * Variants:
 * - [PlayerChooses]: Interactive — a player decides yes/no each iteration.
 * - [WhileCondition]: Synchronous — checks a game-state [Condition].
 */
@Serializable
sealed interface RepeatCondition : TextReplaceable<RepeatCondition> {

    /**
     * A player decides each iteration whether to repeat.
     *
     * @property decider Which player makes the choice (resolved from EffectTarget)
     * @property prompt Text shown in the yes/no decision
     * @property yesText Label for the "repeat" button
     * @property noText Label for the "stop" button
     * @property onlyIf When set, the offer is made only after a pass where this condition holds,
     *   read like [WhileCondition] against that pass's own outputs; otherwise the loop stops
     *   without asking. "15—20 | Create one of those tokens. You may roll again." (Delina, Wild
     *   Mage) is the roll's row gating the choice. Null (the default) asks after every pass.
     */
    @SerialName("PlayerChooses")
    @Serializable
    data class PlayerChooses(
        val decider: EffectTarget,
        val prompt: String,
        val yesText: String = "Repeat",
        val noText: String = "Stop",
        val onlyIf: Condition? = null
    ) : RepeatCondition {
        override fun applyTextReplacement(replacer: TextReplacer): RepeatCondition {
            val newOnlyIf = onlyIf?.applyTextReplacement(replacer)
            return if (newOnlyIf !== onlyIf) copy(onlyIf = newOnlyIf) else this
        }
    }

    /**
     * Repeat while a game-state condition is true (checked after each body execution).
     *
     * @property condition The condition to evaluate
     */
    @SerialName("WhileCondition")
    @Serializable
    data class WhileCondition(
        val condition: Condition
    ) : RepeatCondition {
        override fun applyTextReplacement(replacer: TextReplacer): RepeatCondition {
            val newCondition = condition.applyTextReplacement(replacer)
            return if (newCondition !== condition) copy(condition = newCondition) else this
        }
    }
}

/**
 * Repeat a body effect in a do-while loop controlled by a [RepeatCondition].
 *
 * The body executes at least once. After each iteration, the repeat condition
 * is evaluated:
 * - [RepeatCondition.PlayerChooses]: pauses for a yes/no decision
 * - [RepeatCondition.WhileCondition]: evaluates synchronously
 *
 * Example (Trade Secrets):
 * ```kotlin
 * RepeatWhileEffect(
 *     body = CompositeEffect(listOf(
 *         DrawCardsEffect(2, EffectTarget.ContextTarget(0)),
 *         DrawUpToEffect(4, EffectTarget.Controller)
 *     )),
 *     repeatCondition = RepeatCondition.PlayerChooses(
 *         decider = EffectTarget.ContextTarget(0),
 *         prompt = "Repeat the process? (You draw 2 cards, opponent draws up to 4)"
 *     )
 * )
 * ```
 *
 * Each iteration's body starts from the pristine pre-loop context, so nothing a pass stores
 * survives into the next pass — except through [collectCollections], the loop's twin of
 * [ForEachEffect.collectCollections]: "repeat this process until …; then return the cards
 * exiled this way" (Struggle for Sanity) needs every pass's picks after the loop ends. The same
 * aggregates are what a later pass may read: "repeat this process except that opponent can't choose
 * a card already chosen" (Shrouded Lore) excludes the cards earlier passes recorded.
 *
 * @property body The effect to execute each iteration
 * @property repeatCondition Determines whether to repeat after each body execution
 * @property collectCollections Per-iteration collection outputs to append across passes. The key
 *   is the collection written by [body]; the value is the aggregate published to the effects
 *   after the loop once it stops (an aggregate no pass wrote to is published empty). [body] can
 *   read the aggregate too, as the union of the passes before the current one (empty in the first).
 *   The repeat condition still reads only the pass just run, never the aggregate.
 */
@SerialName("RepeatWhile")
@Serializable
data class RepeatWhileEffect(
    val body: Effect,
    val repeatCondition: RepeatCondition,
    val collectCollections: Map<String, String> = emptyMap()
) : Effect {
    override val description: String = buildString {
        append(body.description)
        append(". Repeat this process")
        when (repeatCondition) {
            is RepeatCondition.PlayerChooses -> {
                append(" as many times as ${repeatCondition.decider.description} chooses")
                repeatCondition.onlyIf?.let { append(" while ${it.description}") }
            }
            is RepeatCondition.WhileCondition -> append(" while ${repeatCondition.condition.description}")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newBody = body.applyTextReplacement(replacer)
        val newRepeatCondition = repeatCondition.applyTextReplacement(replacer)
        return if (newBody !== body || newRepeatCondition !== repeatCondition)
            copy(body = newBody, repeatCondition = newRepeatCondition) else this
    }

    companion object {
        /** A distinct output so a loop can pass a number forward without overwriting its input. */
        fun nextValueKey(input: String): String = "nextIteration:$input"
    }
}

// =============================================================================
// Repeat Dynamic Times
// =============================================================================

/**
 * Repeat a body effect N times, where N is determined by a [DynamicAmount].
 *
 * The amount is evaluated once when the effect starts executing. Then the body
 * is executed that many times in sequence. If any iteration pauses for a decision,
 * remaining iterations resume via the standard [CompositeEffect] continuation.
 *
 * Example (Rottenmouth Viper - for each blight counter):
 * ```kotlin
 * RepeatDynamicTimesEffect(
 *     amount = DynamicAmounts.countersOnSelf(CounterType.BLIGHT),
 *     body = ForEachPlayerEffect(
 *         players = Player.EachOpponent,
 *         effects = listOf(chooseAction)
 *     )
 * )
 * ```
 *
 * @property amount How many times to repeat (evaluated once at execution start)
 * @property body The effect to execute each iteration
 */
@SerialName("RepeatDynamicTimes")
@Serializable
data class RepeatDynamicTimesEffect(
    val amount: DynamicAmount,
    val body: Effect
) : Effect {
    override val description: String = "Repeat ${body.description} a number of times"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        val newBody = body.applyTextReplacement(replacer)
        return if (newAmount === amount && newBody === body) this else copy(amount = newAmount, body = newBody)
    }
}

// =============================================================================
// Choose Action (Player Chooses Between Effects)
// =============================================================================

/**
 * Check whether a choice is feasible for the choosing player.
 *
 * Used by [ChooseActionEffect] to filter out options the player cannot fulfill.
 * For example, "sacrifice a nonland permanent" is infeasible if the player controls none.
 */
@Serializable
sealed interface FeasibilityCheck : TextReplaceable<FeasibilityCheck> {

    /**
     * The player controls at least [count] permanents matching [filter] — or, when [dynamicCount]
     * is set, at least that many, evaluated when the question is asked.
     *
     * [dynamicCount] is what lets a punisher offer "sacrifice that many permanents" as a payment
     * whose size is only known at resolution (Archfiend of Spite: "that source's controller loses
     * that much life unless they sacrifice that many permanents"). It mirrors
     * [ForceSacrificeEffect.dynamicCount], so a choice pairing the two agrees about how many are
     * needed; [count] stays the fallback, which keeps every fixed-count card unchanged.
     */
    @SerialName("ControlsPermanentMatching")
    @Serializable
    data class ControlsPermanentMatching(
        val filter: GameObjectFilter,
        val count: Int = 1,
        val dynamicCount: DynamicAmount? = null
    ) : FeasibilityCheck {
        override fun applyTextReplacement(replacer: TextReplacer): FeasibilityCheck {
            val newFilter = filter.applyTextReplacement(replacer)
            val newDynamicCount = dynamicCount?.applyTextReplacement(replacer)
            return if (newFilter !== filter || newDynamicCount !== dynamicCount)
                copy(filter = newFilter, dynamicCount = newDynamicCount) else this
        }
    }

    /**
     * The player has at least [count] cards in [zone] matching [filter].
     */
    @SerialName("HasCardsInZone")
    @Serializable
    data class HasCardsInZone(
        val zone: Zone,
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val count: Int = 1
    ) : FeasibilityCheck {
        override fun applyTextReplacement(replacer: TextReplacer): FeasibilityCheck {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * The player can pay [cost] right now — from floating mana or untapped mana sources. Hides a
     * "pay {G}" option of a [ChooseActionEffect] the player can't afford, so "you may pay {G}, {W},
     * or {U}. If you do, …" (Isu the Abominable) offers only the colours that can actually be paid,
     * and skips the prompt when none can.
     */
    @SerialName("CanPayMana")
    @Serializable
    data class CanPayMana(val cost: ManaCost) : FeasibilityCheck
}

/**
 * A labeled option in a [ChooseActionEffect].
 *
 * @property label Human-readable label shown in the UI (e.g., "Sacrifice a nonland permanent").
 *   Inside a counter-kind loop (`ForEachCounterKindOn` / `ForEachCounterKindAmong`), `{counter}`
 *   is replaced by the visited kind's printed name ("Put another {counter} counter on it").
 * @property effect The effect executed when this option is chosen
 * @property feasibilityCheck Optional check — if non-null and the check fails, this option is hidden
 */
@Serializable
data class EffectChoice(
    val label: String,
    val effect: Effect,
    val feasibilityCheck: FeasibilityCheck? = null
) : TextReplaceable<EffectChoice> {
    override fun applyTextReplacement(replacer: TextReplacer): EffectChoice {
        val newEffect = effect.applyTextReplacement(replacer)
        val newFeasibilityCheck = feasibilityCheck?.applyTextReplacement(replacer)
        return if (newEffect !== effect || newFeasibilityCheck !== feasibilityCheck)
            copy(effect = newEffect, feasibilityCheck = newFeasibilityCheck) else this
    }
}

/**
 * Present a player with labeled options and execute the chosen effect.
 *
 * This is a reusable "choose one action" pattern for punisher effects,
 * opponent choices, and any card where a player picks between distinct effects.
 *
 * Infeasible options (per [FeasibilityCheck]) are filtered out at execution time.
 * If only one option remains, it is auto-selected. If zero remain, nothing happens.
 *
 * Example (Thornplate Intimidator):
 * ```kotlin
 * ChooseActionEffect(
 *     choices = listOf(
 *         EffectChoice("Sacrifice a nonland permanent", ForceSacrificeEffect(...),
 *             FeasibilityCheck.ControlsPermanentMatching(GameObjectFilter.NonlandPermanent)),
 *         EffectChoice("Discard a card", discardPipeline,
 *             FeasibilityCheck.HasCardsInZone(Zone.HAND)),
 *         EffectChoice("Lose 3 life", LoseLifeEffect(3, target))
 *     ),
 *     player = EffectTarget.ContextTarget(0)  // opponent chooses
 * )
 * ```
 *
 * @property choices The labeled options to present
 * @property player Who makes the choice (defaults to controller)
 * @property villainous Whether [player] faces a villainous choice (CR 701.55): either option may be chosen,
 *   even one that can't be carried out, and The Valeyard makes opponents face it again.
 * @property repeated Set by the engine on each time such a choice is faced, so it isn't multiplied again.
 */
@SerialName("ChooseAction")
@Serializable
data class ChooseActionEffect(
    val choices: List<EffectChoice>,
    val player: EffectTarget = EffectTarget.Controller,
    val villainous: Boolean = false,
    val repeated: Boolean = false,
    /** The question the player reads; "Choose one for <the source>" when null. */
    val prompt: String? = null,
) : Effect {
    override val description: String = buildString {
        append("Choose one —\n")
        choices.forEachIndexed { index, choice ->
            append("• ")
            append(choice.label)
            if (index < choices.lastIndex) append("\n")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newChoices = choices.applyTextReplacement(replacer)
        return if (newChoices === choices) this else copy(choices = newChoices)
    }
}
