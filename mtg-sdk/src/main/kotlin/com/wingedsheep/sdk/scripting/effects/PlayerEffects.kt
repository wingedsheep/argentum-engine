package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantHexproofFromToGroup
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.text.replaceKeywordText
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Player Effects
// =============================================================================

/**
 * Target player skips their combat phases during their next turn.
 * Used for cards like False Peace.
 */
@SerialName("SkipCombatPhases")
@Serializable
data class SkipCombatPhasesEffect(
    val target: EffectTarget = EffectTarget.PlayerRef(Player.TargetPlayer)
) : Effect {
    override val description: String = "${target.description.replaceFirstChar { it.uppercase() }} skips all combat phases of their next turn"
}

/**
 * "[permanents] [target] player controls don't untap during their next untap step" — Exhaustion
 * (creatures and lands), Mana Vapors (lands), Blinding Beam (creatures), Icebreaker Kraken
 * (artifacts and creatures).
 *
 * [permanents] is matched at that untap step against what the player controls *then*, not against
 * what they controlled when this resolved (Icebreaker Kraken ruling, 2021-02-05): a creature they
 * gain control of in between doesn't untap either. The controller gate lives in [target]; the
 * filter names only the kind of permanent.
 *
 * With [lockedAtResolution] the set is fixed instead: only the [permanents] that player controls as
 * this resolves are held, and only if that player still controls them at the step — Sleep's "Tap all
 * creatures target player controls. Those creatures don't untap during that player's next untap
 * step." (2018-07-13 ruling: every creature they controlled as it resolved, not just the ones it
 * tapped). A creature that changes control untaps normally in its new controller's untap step.
 */
@SerialName("SkipUntap")
@Serializable
data class SkipUntapEffect(
    val target: EffectTarget = EffectTarget.PlayerRef(Player.TargetOpponent),
    val permanents: GameObjectFilter = GameObjectFilter.Creature or GameObjectFilter.Land,
    val lockedAtResolution: Boolean = false
) : Effect {
    override val description: String =
        if (lockedAtResolution) {
            "${describeSkippedPermanents(permanents).replaceFirstChar { it.uppercase() }} ${target.description} " +
                "controls now don't untap during that player's next untap step"
        } else {
            "${describeSkippedPermanents(permanents).replaceFirstChar { it.uppercase() }} ${target.description} " +
                "controls don't untap during their next untap step"
        }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newPermanents = permanents.applyTextReplacement(replacer)
        return if (newPermanents === permanents) this else copy(permanents = newPermanents)
    }
}

/**
 * The plural noun phrase for a "don't untap" filter, read as Oracle prints it: every listed type is
 * held back, so the alternatives join with "and" ("creatures and lands"), not the "or" a selection
 * filter would use.
 */
fun describeSkippedPermanents(permanents: GameObjectFilter): String =
    com.wingedsheep.sdk.scripting.util.pluralNounPhrase(permanents.description)
        .replace(", or ", ", and ").replace(" or ", " and ")

/**
 * Target player skips their next draw step.
 * Used for cards like Elfhame Sanctuary ("you skip your draw step this turn") and
 * Howling Mine / Abundance-style draw-replacement riders.
 *
 * Adds a one-shot marker to the target player that the draw step consumes the next time
 * it would occur (the same turn when applied during that turn's upkeep, or the player's
 * next turn otherwise).
 */
/**
 * "Pay any amount of life" up to [maxAmount], as a permanent enters — Nameless Race. The chosen
 * amount is both paid and **recorded on the entering permanent**, so a characteristic-defining
 * ability can read it back later through
 * [com.wingedsheep.sdk.scripting.values.EntityNumericProperty.ValueChosenAsEntered].
 *
 * Recording it on the permanent rather than in the effect pipeline is the whole point: the CDA is
 * consulted during layer projection, long after the resolution that made the choice is gone.
 *
 * The ceiling is a [DynamicAmount] because the printed bound is usually a count of something
 * ("can't be more than the total number of white nontoken permanents your opponents control plus
 * the total number of white cards in their graveyards"). A ceiling of 0 pays nothing and records 0
 * without prompting. The controller may always choose 0, and cannot choose more life than they
 * have.
 */
@SerialName("PayAnyAmountOfLifeAsEnters")
@Serializable
data class PayAnyAmountOfLifeAsEntersEffect(
    val maxAmount: DynamicAmount
) : Effect {
    override val description: String =
        "pay any amount of life, no more than ${maxAmount.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newMaxAmount = maxAmount.applyTextReplacement(replacer)
        return if (newMaxAmount !== maxAmount) copy(maxAmount = newMaxAmount) else this
    }
}

/**
 * Record [amount] on the entering permanent as the value it entered with — the non-choice sibling
 * of [PayAnyAmountOfLifeAsEntersEffect], read back the same way through
 * [com.wingedsheep.sdk.scripting.values.EntityNumericProperty.ValueChosenAsEntered].
 *
 * For an "as this enters, <do something>" whose *outcome* a characteristic-defining ability reads
 * for the rest of the permanent's life: Wood Elemental's "As Wood Elemental enters, sacrifice any
 * number of untapped Forests. Wood Elemental's power and toughness are each equal to the number of
 * Forests sacrificed this way" is
 * `OnEnterRun(SacrificeAnyNumber(<untapped Forest>) then RecordValueAsEntered(permanentsSacrificedThisWay()))`.
 * [amount] is evaluated once, when this step runs, and never re-read.
 */
@SerialName("RecordValueAsEntered")
@Serializable
data class RecordValueAsEnteredEffect(
    val amount: DynamicAmount
) : Effect {
    override val description: String = "record ${amount.description} as the value it entered with"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount === amount) this else copy(amount = newAmount)
    }
}

/**
 * How long a [SkipStepOrPhaseEffect] lasts.
 */
@Serializable
enum class SkipDuration {
    /**
     * A one-shot marker consumed by the next instance of the part — "you skip your next draw step"
     * (Elfhame Sanctuary, Fasting), "that player skips their next untap step" (Shisato, Whispering
     * Hunter; Yosei, the Morning Star), "target opponent skips their next combat phase" (Stonehorn
     * Dignitary — one combat phase, natural or additional, never every combat of a turn). Every part
     * but [TurnPart.UPKEEP_STEP] and [TurnPart.MAIN_PHASE] has one.
     */
    NEXT,

    /**
     * Every instance of the part for the rest of this turn — Fatespinner's "the player skips each
     * instance of the chosen step or phase this turn" — so a second main phase or an additional
     * combat phase created later in the turn is skipped too.
     */
    THIS_TURN,

    /** One pending skip that expires at cleanup, as on Moment of Silence. */
    NEXT_THIS_TURN,
}

/**
 * [target] skips [part] once, once before this turn ends, or each time it occurs this turn.
 *
 * A skipped step or phase is proceeded past as though it didn't exist (CR 500.11 / 614.10): no
 * player receives priority in it and no "at the beginning of ..." ability triggers for it. In a
 * skipped untap step nothing phases in or out and no permanent of any type untaps — wider than
 * [SkipUntapEffect], which only keeps creatures and/or lands tapped during an untap step that still
 * happens — and "until your next untap step" effects wait for the first untap step that isn't
 * skipped (CR 614.10a). Two next-untap-step skips on the same player skip the next two untap steps.
 * Per CR 614.10 a step already under way can no longer be skipped.
 *
 * The standing "skip your X" of a permanent is [com.wingedsheep.sdk.scripting.SkipStepOrPhase];
 * "skip the combat phases of your next turn" is [SkipCombatPhasesEffect].
 */
@SerialName("SkipStepOrPhaseEffect")
@Serializable
data class SkipStepOrPhaseEffect(
    val part: TurnPart,
    val duration: SkipDuration,
    val target: EffectTarget = EffectTarget.Controller
) : Effect {
    init {
        if (duration == SkipDuration.NEXT) {
            require(part in NEXT_SUPPORTED) { "A next-instance skip supports only $NEXT_SUPPORTED, not $part" }
        }
        if (duration == SkipDuration.NEXT_THIS_TURN) {
            require(part == TurnPart.COMBAT_PHASE) { "A one-shot skip this turn supports only combat phases" }
        }
    }

    override val description: String = run {
        val what = when (duration) {
            SkipDuration.NEXT -> "next ${part.displayName}"
            SkipDuration.THIS_TURN -> "each ${part.displayName} this turn"
            SkipDuration.NEXT_THIS_TURN -> "next ${part.displayName} this turn"
        }
        when (target) {
            EffectTarget.Controller -> "You skip ${if (duration != SkipDuration.THIS_TURN) "your " else ""}$what"
            else -> "${target.description.replaceFirstChar { it.uppercase() }} skips ${if (duration != SkipDuration.THIS_TURN) "their " else ""}$what"
        }
    }

    companion object {
        /** The parts that have a one-shot "skip your next …" marker in the engine. */
        val NEXT_SUPPORTED: Set<TurnPart> = setOf(TurnPart.UNTAP_STEP, TurnPart.DRAW_STEP, TurnPart.COMBAT_PHASE)
    }
}

/**
 * You may play additional lands this turn.
 * Used for Summer Bloom: "You may play up to three additional lands this turn." A [DynamicAmount]
 * count is read once as the effect resolves — Nahiri's Lithoforming's "You may play X additional
 * lands this turn" is `DynamicAmount.XValue`.
 *
 * @param count The number of additional lands you may play
 */
@SerialName("PlayAdditionalLands")
@Serializable
data class PlayAdditionalLandsEffect(
    val count: DynamicAmount
) : Effect {
    /** Convenience constructor for fixed amounts */
    constructor(count: Int) : this(DynamicAmount.Fixed(count))

    override val description: String = when (val c = count) {
        is DynamicAmount.Fixed ->
            "You may play up to ${c.amount} additional land${if (c.amount != 1) "s" else ""} this turn"
        else -> "You may play ${c.description} additional lands this turn"
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCount = count.applyTextReplacement(replacer)
        return if (newCount === count) this else copy(count = newCount)
    }
}

/**
 * Insert a single additional combat phase into the current turn — and *only* a combat phase, with
 * no trailing main phase (Aurelia, the Warleader / Combat Celebrant / Fear of Missing Out:
 * "After this phase, there is an additional combat phase").
 *
 * This is the atomic "extra combat phase" piece. The Aggravated-Assault shape ("an additional combat
 * phase followed by an additional main phase") is a composition of this with [AddMainPhaseEffect]
 * (see `Effects.AddCombatPhase` / `Effects.AddMainPhase`), so cards express exactly what they print
 * instead of always getting the bundled combat+main pair.
 *
 * Per CR 500.8 extra phases are added after the specified phase: the engine inserts the queued
 * phase directly after the phase in progress when the effect resolved (precombat main, combat or
 * postcombat main), then resumes the natural turn.
 *
 * [attackerRestriction] optionally constrains *which creatures may be declared as attackers during
 * that inserted combat phase* (CR 508.1c — the active player checks each creature for attacking
 * restrictions, and an illegal one voids the declaration). When non-null, only creatures matching
 * the filter can attack in the added phase
 * (Bumi, Unleashed: "Only land creatures can attack during that combat phase" ⇒
 * `GameObjectFilter.Creature and GameObjectFilter.Land`). The restriction is scoped to the added
 * phase alone — the natural combat phase and any other added phase are unaffected. `null` (the
 * default, and every prior caller) means the ordinary "any creature can attack" phase.
 *
 * [atBeginningOfThatCombat] is the "At the beginning of that combat, [effect]" rider (Moraug, Fury
 * of Akoum: "…there's an additional combat phase after this phase. At the beginning of that combat,
 * untap all creatures you control"). It is a delayed triggered ability (CR 603.7) created by this
 * effect and linked to *this* inserted combat phase alone: it triggers as that phase's beginning of
 * combat step begins — never at the natural combat phase or at another added one — so two
 * resolutions queue two combats that each untap at their own start. If the added phase never
 * happens (skipped, the turn ended) the rider never triggers. Its effect is baked like any delayed
 * trigger's (context targets resolved at creation; "you" is this effect's controller). The nearest
 * neighbour, `CreateDelayedTriggerEffect(step = BEGIN_COMBAT)`, fires at the *next* beginning of
 * combat of any kind and cannot name one particular phase. `null` (the default) adds no rider.
 */
@SerialName("AddCombatPhase")
@Serializable
data class AddCombatPhaseEffect(
    val attackerRestriction: GameObjectFilter? = null,
    val atBeginningOfThatCombat: Effect? = null,
    val after: ExtraPhaseAnchor = ExtraPhaseAnchor.ThisPhase
) : Effect {
    override val description: String = buildString {
        append("${after.description.replaceFirstChar { it.uppercase() }}, there is an additional combat phase")
        if (attackerRestriction != null) {
            append(". Only ${attackerRestriction.description} can attack during that combat phase")
        }
        if (atBeginningOfThatCombat != null) {
            append(". At the beginning of that combat, ${atBeginningOfThatCombat.description.replaceFirstChar { it.lowercase() }}")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val replaced = attackerRestriction?.applyTextReplacement(replacer)
        val replacedRider = atBeginningOfThatCombat?.applyTextReplacement(replacer)
        return if (replaced !== attackerRestriction || replacedRider !== atBeginningOfThatCombat) {
            copy(attackerRestriction = replaced, atBeginningOfThatCombat = replacedRider)
        } else this
    }
}

/**
 * Insert a single additional (postcombat) main phase into the current turn. The atomic counterpart
 * to [AddCombatPhaseEffect]; compose the two to reproduce "an additional combat phase followed by an
 * additional main phase" (Aggravated Assault, All-Out Assault). A standalone extra main phase
 * (CR 505.1a — every main phase after the first is a postcombat main phase) is also expressible.
 *
 * Per CR 500.8 the phase is added after the specified phase: the engine inserts it directly after
 * the phase in progress when the effect resolved.
 */
@SerialName("AddMainPhase")
@Serializable
data class AddMainPhaseEffect(
    val after: ExtraPhaseAnchor = ExtraPhaseAnchor.ThisPhase
) : Effect {
    override val description: String =
        "There is an additional main phase ${after.description}"
}

/**
 * The point in the turn an extra phase is added after (CR 500.8: "Some effects can add phases to a
 * turn. They do this by adding the phases directly after the specified phase."). The `after` axis of
 * [AddCombatPhaseEffect] and [AddMainPhaseEffect].
 */
@Serializable
sealed interface ExtraPhaseAnchor {
    val description: String

    /**
     * "After this phase" — directly after the phase in progress when the effect resolves (Relentless
     * Assault, Aurelia, Aggravated Assault). The default.
     */
    @SerialName("ThisPhase")
    @Serializable
    data object ThisPhase : ExtraPhaseAnchor {
        override val description: String get() = "after this phase"
    }

    /** Hold the insertion until the first combat that actually happens ends. */
    @SerialName("FirstCombat")
    @Serializable
    data object FirstCombat : ExtraPhaseAnchor {
        override val description: String get() = "after the first combat phase this turn"
    }

    /**
     * "After the [ordinal]th main phase this turn" — World at War: "After the second main phase this
     * turn, there's an additional combat phase followed by an additional main phase." The phases are
     * held until that main phase of the turn ends (precombat or postcombat, natural or inserted —
     * CR 505.1a counts every main phase after the first as postcombat), then inserted directly after
     * it. If that main phase has already ended when the effect resolves, no phase is added; a turn
     * that never reaches it adds none either.
     */
    @SerialName("MainPhaseOfTurn")
    @Serializable
    data class MainPhaseOfTurn(val ordinal: Int) : ExtraPhaseAnchor {
        init { require(ordinal >= 1) { "ordinal must be at least 1, was $ordinal" } }
        override val description: String get() = "after the ${ordinalWord(ordinal)} main phase this turn"
    }
}

private fun ordinalWord(n: Int): String = when (n) {
    1 -> "first"; 2 -> "second"; 3 -> "third"; 4 -> "fourth"
    else -> "$n" + when {
        n % 100 in 11..13 -> "th"
        n % 10 == 1 -> "st"
        n % 10 == 2 -> "nd"
        n % 10 == 3 -> "rd"
        else -> "th"
    }
}

/**
 * Insert a single additional beginning phase into the current turn — untap, upkeep and draw steps
 * (CR 501.1) — after this phase (Shadow of the Second Sun). Like [AddCombatPhaseEffect] and
 * [AddMainPhaseEffect] it is one queued phase, and the three compose in any order.
 *
 * The inserted phase is part of the same turn: the active player untaps, "at the beginning of your
 * upkeep" abilities trigger, and they draw for the draw step, but "until your next turn" effects
 * don't end. After it the turn proceeds to whatever follows the phase it was added after — the
 * ending phase unless another phase was queued — never a precombat main phase.
 */
@SerialName("AddBeginningPhase")
@Serializable
data object AddBeginningPhaseEffect : Effect {
    override val description: String =
        "There is an additional beginning phase after this phase"
}

/**
 * Give the controller additional upkeep steps after the current phase
 * (Obeka, Splitter of Seconds: "you get that many additional upkeep steps after this phase"), or,
 * with [afterThisStep], directly after the current upkeep step (Paradox Haze).
 *
 * Per CR 500.10, adding an upkeep step after a phase creates the beginning phase that normally
 * contains the upkeep step, with its untap and draw steps skipped. The phases are inserted after
 * the current phase (CR 500.8), and after any additional combat phases added to the same point
 * (CR 500.8: most recently created phase occurs first), so any extra combat happens before the
 * extra upkeeps. "At the beginning of [your] upkeep" abilities trigger in each (CR 503.1a).
 *
 * With [afterThisStep] the steps are instead added directly after the current upkeep step
 * (Paradox Haze: "that player gets an additional upkeep step after this step"). Per CR 500.9 that
 * inserts a bare upkeep step into the same beginning phase — no new phase — and the turn then goes
 * on to its draw step. Only meaningful while resolving during an upkeep step — the count is drained
 * when an upkeep step ends, and dropped at cleanup if none does. Guard a rider that re-triggers in it with
 * [com.wingedsheep.sdk.scripting.conditions.IsFirstUpkeepStepOfTurn].
 *
 * Always added to the active player's turn: the effects that use this resolve on the turn of the
 * player who gets the steps (CR 500.10a — "you get" steps are never added to another player's turn).
 *
 * @param amount The number of additional upkeep steps to add (e.g. the combat damage dealt).
 * @param afterThisStep Insert the steps after the current (upkeep) step rather than after this phase.
 */
@SerialName("AddAdditionalUpkeepSteps")
@Serializable
data class AddAdditionalUpkeepStepsEffect(
    val amount: DynamicAmount,
    val afterThisStep: Boolean = false
) : Effect {
    override val description: String =
        "You get ${amount.description} additional upkeep step(s) after this ${if (afterThisStep) "step" else "phase"}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount === amount) this else copy(amount = newAmount)
    }
}

/**
 * Insert additional end step(s) directly after the current end step (Y'shtola Rhul:
 * "there is an additional end step after this step").
 *
 * Per CR 500.9, an effect that adds a step inserts it directly after the specified step; if several
 * are created after the same step, the most recently created occurs first. The extra end step is a
 * full end step (CR 513) — the active player gets priority and every "at the beginning of the end
 * step" ability triggers again (CR 513.1a) — followed eventually by the single cleanup step.
 *
 * The steps are always added to the controller's own turn (CR 500.10a — "there is an additional end
 * step" riders only ever trigger on the controller's end step). Cards that must not loop guard the
 * effect behind [com.wingedsheep.sdk.scripting.conditions.IsFirstEndStepOfTurn] so only the first
 * end step spawns the extra one.
 *
 * @param amount The number of additional end steps to insert (usually a single one).
 */
@SerialName("AddAdditionalEndSteps")
@Serializable
data class AddAdditionalEndStepsEffect(
    val amount: DynamicAmount
) : Effect {
    override val description: String = "There ${if (amount.description == "1") "is" else "are"} ${amount.description} additional end step(s) after this step"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount === amount) this else copy(amount = newAmount)
    }
}

/**
 * Take an extra turn after this one, optionally with a rider that applies **during that turn**.
 *
 * The riders live on this effect rather than as separate composable effects because "that turn" is
 * the extra turn *this* effect creates, and the engine applies it when that turn begins: if the
 * extra turn is skipped as it would begin (a `SkipExtraTurns` source such as Ugin's Nexus or
 * Trouble in Pairs is out), the rider must not apply either. A sibling effect in a `Composite`
 * couldn't know whether the turn it names ever began. Keeping the rider on the pending turn is the
 * reason.
 *
 * @param loseAtEndStep If true, you lose the game at the beginning of that turn's end step
 *   (Last Chance, Final Fortune).
 * @param target The player who takes the extra turn. Defaults to the controller.
 * @param powerUpAbilitiesCantBeActivated If true, no player may activate a power-up ability
 *   (CR 702.193) during the extra turn — Kang the Conqueror's "Take an extra turn after this one.
 *   During that turn, power-up abilities can't be activated." The prohibition is global (it is not
 *   scoped to the turn's controller) and outlasts the source leaving the battlefield, so the engine
 *   records it against the turn rather than against a permanent or a player.
 * @param damageCantBePrevented If true, damage can't be prevented during the extra turn —
 *   Alchemist's Gambit's "Take an extra turn after this one. During that turn, damage can't be
 *   prevented." Like the lockout it is global and bound to the turn, so it is set as that turn
 *   begins and never reaches a later turn if this one is skipped.
 * @param skipUntapStep If true, the extra turn's untap step is skipped — Savor the Moment's "Take
 *   an extra turn after this one. Skip the untap step of that turn." Bound to the turn this effect
 *   creates (not "your next untap step"), so it is applied when that turn begins and acts as a
 *   standing skip of its untap step. When a pending "skip your next untap step" (Shisato) also
 *   applies, the player chooses which skip applies (CR 616.1); a kept pending skip waits for the
 *   next untap step that isn't skipped (CR 614.10a).
 */
@SerialName("TakeExtraTurn")
@Serializable
data class TakeExtraTurnEffect(
    val loseAtEndStep: Boolean = false,
    val target: EffectTarget = EffectTarget.Controller,
    val powerUpAbilitiesCantBeActivated: Boolean = false,
    val damageCantBePrevented: Boolean = false,
    val skipUntapStep: Boolean = false,
) : Effect {
    override val description: String = buildString {
        append("Take an extra turn after this one")
        if (skipUntapStep) {
            append(". Skip the untap step of that turn")
        }
        if (damageCantBePrevented) {
            append(". During that turn, damage can't be prevented")
        }
        if (loseAtEndStep) {
            append(". At the beginning of that turn's end step, you lose the game")
        }
        if (powerUpAbilitiesCantBeActivated) {
            append(". During that turn, power-up abilities can't be activated")
        }
    }
}

/**
 * End the turn (CR 724.1). Used for Time Stop, Sundial of the Infinite, Discontinuity, and
 * Final Fantasy's Ultima ("Destroy all artifacts and creatures. End the turn.").
 *
 * When this resolves, in order (CR 724.1):
 *  - every spell and ability on the stack is exiled, **including the source of this effect**;
 *  - triggered abilities that would have gone on the stack from the events so far (e.g. the dies
 *    triggers from a preceding board wipe) are discarded, never put on the stack (CR 724.1a);
 *  - creatures and players are removed from combat;
 *  - the game skips straight to the cleanup step — the active player discards down to their
 *    maximum hand size, marked damage wears off, and "this turn" / "until end of turn" effects end;
 *  - then the turn ends normally and the next turn begins.
 *
 * This is a turn-structure effect: the executor only records the request (see the engine's
 * `EndTheTurnRequestedComponent`); the actual end-the-turn sequence runs after the current
 * resolution completes so it can exile the rest of the stack and suppress the pending triggers.
 * It takes no target — it always ends the current turn regardless of who controls the effect.
 */
@SerialName("EndTurnOrPhase")
@Serializable
data class EndTurnOrPhaseEffect(
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val scope: EndingScope = EndingScope.TURN,
) : Effect {
    override val description: String = if (scope == EndingScope.TURN) "End the turn" else "End the combat phase"
}

@Serializable
enum class EndingScope { TURN, COMBAT_PHASE }

/**
 * Reverse the order of play. TakeExtraTurnEffect inserts a turn and SkipStepOrPhaseEffect
 * removes a turn part, neither changes the order for priority or future turns.
 */
@SerialName("ReverseTurnOrder")
@Serializable
data object ReverseTurnOrderEffect : Effect {
    override val description: String = "Reverse the game's turn order"
}

/**
 * Restart the game (CR 728). The game ends with no winner, loser or draw, and every player still in
 * it starts a new game by the usual procedure (CR 103) — shuffled libraries, starting life totals,
 * seven-card hands, mulligans, opening-hand actions — except that the player who controlled this
 * effect is the starting player (CR 728.1a). Ownership never changes (CR 728.2).
 *
 * [exempt] names a pipeline collection whose cards sit the procedure out: they are left in exile
 * instead of joining their owners' decks (CR 728.5). [afterRestart] is the rest of the resolving
 * spell or ability's text: the restarting effect finishes resolving just before the new game's first
 * untap step, and those instructions are followed then (CR 728.4). It runs with the effect's
 * controller as its controller and the [exempt] collection under the same name.
 *
 * Like [EndTurnOrPhaseEffect], the engine performs the restart once the current resolution completes, so
 * this must be the last instruction of its ability — anything after it belongs in [afterRestart].
 * Karn Liberated: "Restart the game, leaving in exile all non-Aura permanent cards exiled with Karn.
 * Then put those cards onto the battlefield under your control."
 */
@SerialName("RestartGame")
@Serializable
data class RestartGameEffect(
    val exempt: String? = null,
    val afterRestart: Effect? = null
) : Effect {
    override val description: String = buildString {
        append("Restart the game")
        if (exempt != null) append(", leaving the exempted cards in exile")
        if (afterRestart != null) append(". Then ${afterRestart.description.replaceFirstChar { it.lowercase() }}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAfterRestart = afterRestart?.applyTextReplacement(replacer)
        return if (newAfterRestart === afterRestart) this else copy(afterRestart = newAfterRestart)
    }
}

/**
 * Players play a Magic subgame (CR 729) — a completely separate game, using their libraries as
 * their decks. Every player still in the game takes part. Each one's main-game library becomes
 * their subgame library (CR 729.2); nothing else crosses over, so the subgame starts from fresh
 * zones, starting life totals, seven-card hands and mulligans, with a randomly chosen starting
 * player. The main game is discontinued meanwhile: no effect or trigger of either game reaches the
 * other (CR 729.1b).
 *
 * When the subgame ends, each player's cards in it — whichever zone, exile included — go into their
 * main-game library, which is then shuffled (CR 729.5). The players who did not win it (a draw
 * means nobody won) are recorded in the pipeline collection [nonWinners], and [afterSubgame], the
 * rest of the spell's text, then runs in the main game before the spell finishes resolving. It runs
 * with the effect's controller as its controller and the [nonWinners] collection readable.
 *
 * Like [RestartGameEffect], the engine starts the subgame once the effect has run, so this must be
 * the last instruction of its ability — anything after it belongs in [afterSubgame].
 * Shahrazad: "Players play a Magic subgame, using their libraries as their decks. Each player who
 * doesn't win the subgame loses half their life, rounded up."
 */
@SerialName("PlaySubgame")
@Serializable
data class PlaySubgameEffect(
    val nonWinners: String? = null,
    val afterSubgame: Effect? = null
) : Effect {
    override val description: String = buildString {
        append("Players play a Magic subgame, using their libraries as their decks")
        if (afterSubgame != null) append(". Then ${afterSubgame.description.replaceFirstChar { it.lowercase() }}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAfterSubgame = afterSubgame?.applyTextReplacement(replacer)
        return if (newAfterSubgame === afterSubgame) this else copy(afterSubgame = newAfterSubgame)
    }
}

/**
 * "It becomes day" / "It becomes night" (CR 731.1) — set the game's day/night designation to
 * [designation].
 *
 * Day and night are a *game*-level designation, not a player or permanent property, so this effect
 * takes no target: it always sets the whole game's designation. It's the resolution-time counterpart
 * to the untap-step turn-based action (CR 502.2) and the daybound/nightbound designation starts
 * (CR 702.145d/g) — the text form other effects use, e.g. Into the Night's "It becomes night."
 *
 * Setting a designation the game already has is a no-op (CR 731.1 — once it's day or night the game
 * always has exactly one), and the change cascades the daybound/nightbound transforms it entails
 * (CR 702.145b/e): the engine's `DayNightService` — the single writer for `GameState.dayNight` — both
 * flips the designation and emits the resulting `TransformedEvent`s in one batch. Use the
 * [com.wingedsheep.sdk.dsl.Effects.BecomeDay] / [com.wingedsheep.sdk.dsl.Effects.BecomeNight] facades.
 */
@SerialName("SetDayNight")
@Serializable
data class SetDayNightEffect(
    val designation: com.wingedsheep.sdk.core.DayNight
) : Effect {
    override val description: String = when (designation) {
        com.wingedsheep.sdk.core.DayNight.DAY -> "It becomes day"
        com.wingedsheep.sdk.core.DayNight.NIGHT -> "It becomes night"
    }
}

/**
 * Prevent the target player from playing lands for the rest of this turn — a turn-long lock, so
 * extra land drops (Fastbond, Azusa, a later Explore) don't get around it. Putting a land onto
 * the battlefield isn't playing one and stays legal.
 * Defaults to the controller (e.g. Rock Jockey); pass a [EffectTarget.PlayerRef]
 * for "target player can't play lands this turn" cards like Turf Wound.
 */
@SerialName("PreventLandPlaysThisTurn")
@Serializable
data class PreventLandPlaysThisTurnEffect(
    val target: EffectTarget = EffectTarget.Controller
) : Effect {
    override val description: String = when (target) {
        is EffectTarget.Controller -> "You can't play lands this turn"
        is EffectTarget.ContextTarget -> "Target player can't play lands this turn"
        else -> "${target.description.replaceFirstChar { it.uppercase() }} can't play lands this turn"
    }
}

/**
 * Create a global triggered ability that is not attached to any specific permanent, lasting for
 * the given [duration].
 *
 * This is the single duration-parametric form: pass [Duration.EndOfTurn] for spells like False
 * Cure ("Until end of turn, whenever..."), [Duration.Permanent] for emblem-style recurring triggers
 * from non-permanent sources (e.g. Dimensional Breach, planeswalker ultimates), or any other
 * [Duration] for temporary triggers like "Until your next turn, whenever...".
 *
 * Prefer the [com.wingedsheep.sdk.dsl.Effects.CreateGlobalTriggeredAbility] facade over
 * constructing this directly.
 *
 * @property ability The triggered ability to create
 * @property duration How long the ability lasts
 * @property descriptionOverride Optional override for the auto-generated description (for emblem display)
 * @property emblem True when the ability belongs to an emblem (CR 114) — "you get an emblem with
 *   '…'". The emblem itself is then the ability's source: a colorless object with no other
 *   characteristics (CR 114.3), so "this emblem deals 1 damage to you" is damage from a colorless
 *   source named for the emblem, and the ability keeps working after the planeswalker that made it
 *   is gone. False keeps the creating card as the source (Dimensional Breach, False Cure).
 */
@SerialName("CreateGlobalTriggeredAbility")
@Serializable
data class CreateGlobalTriggeredAbilityEffect(
    val ability: TriggeredAbility,
    val duration: Duration = Duration.Permanent,
    val descriptionOverride: String? = null,
    val emblem: Boolean = false
) : Effect {
    init {
        require(!emblem || duration == Duration.Permanent) { "An emblem lasts for the rest of the game" }
    }

    override val description: String = descriptionOverride ?: when (duration) {
        Duration.Permanent -> ability.description
        else -> "${duration.description.replaceFirstChar { it.uppercase() }}, " +
            ability.description.replaceFirstChar { it.lowercase() }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAbility = ability.applyTextReplacement(replacer)
        return if (newAbility !== ability) copy(ability = newAbility) else this
    }
}

/**
 * Target player skips their next [count] turns.
 * Used for cards like Lethal Vapors ("You skip your next turn." → `count = Fixed(1)`) and Ral
 * Zarek, Guest Lecturer ("Target opponent skips their next X turns." → `count` is a
 * [DynamicAmount.VariableReference] reading a previously-stored coin-flip tally).
 *
 * The count accumulates: applying this twice to the same player stacks the skipped turns
 * (CR 720.4 — each skip is tracked independently). Resolving with `count == 0` is a no-op.
 *
 * @param target The player who skips turns (default: the controller/activating player)
 * @param count How many of their upcoming turns to skip (default: one)
 */
@SerialName("SkipNextTurn")
@Serializable
data class SkipNextTurnEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val count: DynamicAmount = DynamicAmount.Fixed(1)
) : Effect {
    override val description: String = buildString {
        append(target.description.replaceFirstChar { it.uppercase() })
        append(" skips their next ")
        append(if (count == DynamicAmount.Fixed(1)) "turn" else "${count.description} turns")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCount = count.applyTextReplacement(replacer)
        return if (newCount === count) this else copy(count = newCount)
    }
}

/**
 * The ability's controller controls the target player during a scoped future window —
 * either that player's next **turn** ([HijackScope.NextTurn]) or their next **combat
 * phase** ([HijackScope.NextCombatPhase]).
 *
 * Used for Mindslaver-style effects: The Dominion Bracelet ("during their next turn")
 * and Secret of Bloodbending ("during their next combat phase", or their next turn if
 * the waterbend cost was paid). Both windows move only *input authority* to the
 * controller — resource ownership (mana, cards, life, controllership of permanents and
 * spells) stays with the affected player.
 *
 * The [SerialName] is historical ("HijackNextTurn" — the effect predates the combat-phase
 * scope). The wire tag is a stable serialization contract, so it is kept even though the
 * effect now covers more than a whole turn.
 */
@SerialName("HijackNextTurn")
@Serializable
data class HijackNextTurnEffect(
    val target: EffectTarget = EffectTarget.PlayerRef(Player.TargetOpponent),
    val scope: HijackScope = HijackScope.NextTurn
) : Effect {
    override val description: String = when (scope) {
        HijackScope.NextTurn ->
            "Controller controls ${target.description} during their next turn"
        HijackScope.NextCombatPhase ->
            "Controller controls ${target.description} during their next combat phase"
    }
}

/**
 * A combat declaration a [ControlCombatDeclarationsEffect] can hand to another player:
 * the active player's attack declaration (CR 508.1) or a defending player's block declaration
 * (CR 509.1).
 */
@Serializable
enum class CombatDeclaration {
    ATTACKERS,
    BLOCKERS
}

/**
 * "You choose which creatures attack this turn. You choose which creatures block this turn and how
 * those creatures block." (Master Warcraft, the default) — or, narrowed by [declarations],
 * [declaringPlayers] and [duration], "you choose how [creatures your opponents control] block"
 * (Brutal Hordechief: `declarations = {BLOCKERS}`, `declaringPlayers = Player.EachOpponent`) and
 * "you choose which creatures block this combat and how those creatures block" (Odric, Master
 * Tactician: `declarations = {BLOCKERS}`, `duration = Duration.EndOfCombat`).
 *
 * Until [duration] ends the ability's controller makes each of [declarations] owed by one of
 * [declaringPlayers] — in every combat phase of the turn ([Duration.EndOfTurn]), or only in the
 * current or next combat phase ([Duration.EndOfCombat]: the grant ends with the combat phase it was
 * created in, so a later additional combat phase this turn is declared as usual). Only the
 * *declarations* move — unlike [HijackNextTurnEffect] (Mindslaver), no other decision, no priority
 * and no hidden information changes hands. The chosen attackers and blockers must still be legal
 * under the normal rules for the players who control them (ruling), and they stay those players'
 * creatures — including creatures that weren't on the battlefield when the effect began (Brutal
 * Hordechief ruling).
 *
 * [declaringPlayers] is resolved to concrete players when the effect resolves. If several such
 * effects cover the same player's declaration in one turn, the one created last wins (Brutal
 * Hordechief ruling: the last ability to resolve decides for the players it covers).
 *
 * @property declarations Which declarations the controller takes over.
 * @property declaringPlayers Whose declarations: [Player.Each], [Player.EachOpponent],
 *   [Player.EachOtherPlayer] or [Player.You].
 * @property duration [Duration.EndOfTurn] ("this turn") or [Duration.EndOfCombat] ("this combat").
 */
@SerialName("ControlCombatDeclarations")
@Serializable
data class ControlCombatDeclarationsEffect(
    val declarations: Set<CombatDeclaration> = setOf(CombatDeclaration.ATTACKERS, CombatDeclaration.BLOCKERS),
    val declaringPlayers: Player = Player.Each,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    init {
        require(declarations.isNotEmpty()) { "ControlCombatDeclarationsEffect needs a declaration" }
        require(declaringPlayers in SUPPORTED_PLAYERS) {
            "ControlCombatDeclarationsEffect can't take over the declarations of $declaringPlayers"
        }
        require(duration == Duration.EndOfTurn || duration == Duration.EndOfCombat) {
            "ControlCombatDeclarationsEffect lasts this turn or this combat, not $duration"
        }
    }

    override val description: String
        get() {
            val window = if (duration == Duration.EndOfCombat) "this combat" else "this turn"
            return when {
                declaringPlayers == Player.Each && declarations.size == 2 ->
                    "You choose which creatures attack $window. You choose which creatures block $window and how those creatures block"
                declaringPlayers == Player.Each && declarations == setOf(CombatDeclaration.BLOCKERS) ->
                    "You choose which creatures block $window and how those creatures block"
                else -> {
                    val whose = when (declaringPlayers) {
                        Player.EachOpponent -> "creatures your opponents control"
                        Player.EachOtherPlayer -> "creatures other players control"
                        Player.You -> "creatures you control"
                        else -> "creatures"
                    }
                    declarations.sorted().joinToString(". ") {
                        when (it) {
                            CombatDeclaration.ATTACKERS -> "You choose which $whose attack $window"
                            CombatDeclaration.BLOCKERS -> "You choose how $whose block $window"
                        }
                    }
                }
            }
        }

    private companion object {
        val SUPPORTED_PLAYERS = setOf(Player.Each, Player.EachOpponent, Player.EachOtherPlayer, Player.You)
    }
}

/**
 * The future window during which a [HijackNextTurnEffect] hands input authority for the
 * affected player to the ability's controller.
 *
 * A scheduled hijack of either scope waits through any skipped turns/combat phases and
 * engages on the next one the affected player actually takes.
 */
@Serializable
enum class HijackScope {
    /** The affected player's whole next turn (The Dominion Bracelet). */
    NextTurn,

    /** The affected player's next combat phase only (Secret of Bloodbending, base mode). */
    NextCombatPhase
}

/**
 * Target player can't cast matching spells for the specified duration.
 * Used for cards like Xantid Swarm: "Whenever this creature attacks, defending player can't cast spells this turn."
 *
 * @param target The player(s) who can't cast matching spells
 * @param duration EndOfTurn (default), EndOfYourNextTurn (the effect controller's next turn —
 *   Single Combat), UntilYourNextTurn, DuringAffectedPlayersNextTurn (only during each banned
 *   player's own next turn — Sphinx's Decree), or Permanent
 * @param spellFilter Which announced spells are prohibited; Any preserves the blanket ban.
 * @param includesLandPlays For "can't play" restrictions, apply the same filter to land plays too.
 * @param moreAllowed How many more spells each target may still cast before the ban takes hold,
 *   counted from resolution — "You can cast only one more spell this turn" (Irencrag Feat) is
 *   `moreAllowed = 1`. 0 (the default) bans at once. The allowance counts every spell against the
 *   per-turn cast count, so it needs the blanket filter and an end-of-turn duration.
 */
@SerialName("CantCastSpells")
@Serializable
data class CantCastSpellsEffect(
    val target: EffectTarget,
    val duration: Duration = Duration.EndOfTurn,
    val spellFilter: GameObjectFilter = GameObjectFilter.Any,
    val moreAllowed: Int = 0,
    val includesLandPlays: Boolean = false
) : Effect {
    init {
        require(moreAllowed >= 0)
        require(!includesLandPlays || moreAllowed == 0) { "A spell count can't limit land plays" }
        require(moreAllowed == 0 || (spellFilter == GameObjectFilter.Any && duration == Duration.EndOfTurn)) {
            "moreAllowed counts every spell this turn: it needs spellFilter = Any and duration = EndOfTurn"
        }
    }

    override val description: String = buildString {
        if (moreAllowed > 0) {
            append("${target.description.replaceFirstChar { it.uppercase() }} can cast only ")
            append(if (moreAllowed == 1) "one more spell " else "$moreAllowed more spells ")
            append(duration.description)
            return@buildString
        }
        append("${target.description.replaceFirstChar { it.uppercase() }} can't ")
        append(if (includesLandPlays) "play " else "cast ")
        if (spellFilter != GameObjectFilter.Any) append("${spellFilter.description} ")
        append(if (includesLandPlays) "cards " else "spells ")
        append(duration.description)
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect =
        copy(spellFilter = spellFilter.applyTextReplacement(replacer))
}

/**
 * The [target] player(s) can't search libraries for the specified [duration] — "Players can't
 * search libraries this turn" (Shadow of Doubt).
 *
 * Enforced where a search happens: a [GatherCardsEffect] marked `search = true` whose searching
 * player (the effect's controller) carries the restriction finds no library cards, and the
 * search's [EmitLibrarySearchedEventEffect] tail emits nothing because no search took place.
 * The rest of the instruction still runs — a "search …, then shuffle" still shuffles (the card's
 * second ruling). Looking at or revealing the top of a library is not a search and is untouched.
 *
 * @param target The player(s) who can't search — `PlayerRef(Player.Each)` for "players".
 * @param duration How long the restriction lasts (default: this turn).
 */
@SerialName("CantSearchLibraries")
@Serializable
data class CantSearchLibrariesEffect(
    val target: EffectTarget,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String =
        "${target.description.replaceFirstChar { it.uppercase() }} can't search libraries ${duration.description}"
}

/**
 * The [target] player(s) can't block with more than [maxBlockers] creatures this combat —
 * "Whenever Mirri attacks, each opponent can't block with more than one creature this combat"
 * (Mirri, Weatherlight Duelist).
 *
 * A one-shot that stamps each player, so the cap outlives its source: Mirri leaving the
 * battlefield before blockers are declared doesn't lift it. It caps the blockers *that player*
 * declares (each blocker counts once, however many attackers it blocks) and lapses as the combat
 * phase ends. The two closest types: the [com.wingedsheep.sdk.scripting.BlockerCountLimit]
 * static caps every player's blockers together and ends when its permanent leaves, and
 * [CantSearchLibrariesEffect]-style player stamps carry no count.
 *
 * @param target The player(s) whose blocks are capped — `PlayerRef(Player.EachOpponent)` for
 *   "each opponent".
 * @param maxBlockers How many creatures each of them may still block with.
 */
@SerialName("BlockerCountLimitThisCombat")
@Serializable
data class BlockerCountLimitThisCombatEffect(
    val target: EffectTarget,
    val maxBlockers: Int
) : Effect {
    override val description: String =
        "${target.description.replaceFirstChar { it.uppercase() }} can't block with more than " +
            "${if (maxBlockers == 1) "one creature" else "$maxBlockers creatures"} this combat"
}

/**
 * Cards in a hand can't be played for the specified [duration] — the [target] is either a
 * **player** (none of the cards in their hand) or a single **card in a hand** (just that card).
 *
 * Restricts both casting spells and playing lands, but only from the **hand** zone.
 *
 *  - **Player target** — "they can't play cards from their hand" (Memory Vessel, which pairs the
 *    restriction with an impulse-style grant so a player swaps their hand for the top cards of
 *    their library for a turn). The player may still play cards from other zones (exile via a
 *    may-play permission, graveyard via Muldrotha, etc.).
 *  - **Card target** — "that player … can't play it" (Firestorm Phoenix). The restriction belongs
 *    to that object in that hand: once the card leaves the hand it is a new object (CR 400.7) and
 *    the restriction is gone, even if it comes straight back. Pair with
 *    [RevealCardInHandEffect] for "plays with that card revealed in their hand".
 *
 * Distinct from [CantCastSpellsEffect], which forbids casting from *every* zone but
 * leaves land plays untouched. This effect is hand-scoped and covers lands too.
 *
 * @param target The player whose hand is locked (default: controller), or one card in a hand.
 * @param duration How long the restriction lasts (default: until your next turn, matching
 *   the impulse window it usually accompanies). A card target also takes
 *   [Duration.UntilAffectedOwnersNextTurn] ("until that player's next turn"), [Duration.EndOfTurn],
 *   [Duration.UntilStepOtherThan] and [Duration.Permanent].
 */
@SerialName("CantPlayCardsFromHand")
@Serializable
data class CantPlayCardsFromHandEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val duration: Duration = Duration.UntilYourNextTurn
) : Effect {
    override val description: String =
        if (target.isPlayerReference()) {
            "${target.description.replaceFirstChar { it.uppercase() }} can't play cards from their hand ${duration.description}"
        } else {
            "${target.description.replaceFirstChar { it.uppercase() }} can't be played ${duration.description}"
        }
}

/**
 * Whether this target reads as a player for [CantPlayCardsFromHandEffect]'s text. Only the
 * description depends on it — the executor branches on what the target resolves to. Chosen targets
 * and bound variables may be either, and keep the player wording.
 */
private fun EffectTarget.isPlayerReference(): Boolean =
    this !is EffectTarget.SingleEntity || this is EffectTarget.ContextTarget ||
        this is EffectTarget.BoundVariable || this is EffectTarget.SpecificEntity

/**
 * Target player can't cast spells from anywhere other than their **hand** for the specified
 * [duration] — casts from graveyard (flashback, escape, disturb), exile (foretell, plot, a
 * may-play permission), library top, or the command zone all become illegal, while normal
 * hand casts are unaffected.
 *
 * The "your opponents can't cast spells from anywhere other than their hands" clause of
 * Avatar's Wrath. The inverse of [CantPlayCardsFromHandEffect] (which restricts *to* only the
 * hand): this restricts *away from* every zone except the hand. Enforced at the cast-legality
 * chokepoint (CastSpellHandler / the non-hand cast enumerators) — see the engine's
 * `CantCastFromNonHandZonesComponent`.
 *
 * @param target The player restricted to hand-only casting (typically each opponent).
 * @param duration How long the restriction lasts (default: until your next turn, matching
 *   Avatar's Wrath).
 */
@SerialName("CantCastSpellsFromNonHandZones")
@Serializable
data class CantCastSpellsFromNonHandZonesEffect(
    val target: EffectTarget,
    val duration: Duration = Duration.UntilYourNextTurn
) : Effect {
    override val description: String =
        "${target.description.replaceFirstChar { it.uppercase() }} can't cast spells from anywhere " +
            "other than their hand ${duration.description}"
}

/**
 * Target player can't activate planeswalkers' loyalty abilities for the specified duration.
 * Sibling restriction to [CantCastSpellsEffect]; compose the two for cards that forbid both
 * (e.g. Revel in Silence: "Your opponents can't cast spells or activate planeswalkers' loyalty
 * abilities this turn.").
 *
 * @param target The player who can't activate loyalty abilities
 * @param duration How long the restriction lasts (default: EndOfTurn)
 */
@SerialName("CantActivateLoyaltyAbilities")
@Serializable
data class CantActivateLoyaltyAbilitiesEffect(
    val target: EffectTarget,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = "${target.description.replaceFirstChar { it.uppercase() }} can't activate planeswalkers' loyalty abilities ${duration.description}"
}

/**
 * [target] may activate loyalty abilities of planeswalkers matching [planeswalkerFilter] more
 * freely for [duration] — the permissive mirror of [CantActivateLoyaltyAbilitiesEffect]. Each grant
 * relaxes one or both halves of CR 606.3, which lets a player activate a loyalty ability only any
 * time they could cast a sorcery, and only if none of that permanent's loyalty abilities has been
 * activated that turn:
 *
 * - [instantSpeed] lifts the timing half. Jace's Machinations: "Until end of turn, you may activate
 *   loyalty abilities of Jace planeswalkers you control on any player's turn any time you could
 *   cast an instant." — `planeswalkerFilter = Planeswalker.withSubtype("Jace").youControl()`,
 *   `instantSpeed = true`.
 * - [times] raises the count half. Urza Assembles the Titans III: "You may activate the loyalty
 *   abilities of planeswalkers you control twice this turn rather than only once." —
 *   `planeswalkerFilter = Planeswalker.youControl()`, `times = 2`. Like the static
 *   [com.wingedsheep.sdk.scripting.LoyaltyActivationPermission], allowances take the largest, never a
 *   sum.
 * - [additionalActivations] adds to the count half instead of raising it. The Chain Veil: "For each
 *   planeswalker you control, you may activate one of its loyalty abilities once this turn as
 *   though none of its loyalty abilities have been activated this turn." — `additionalActivations
 *   = 1`. Unlike [times], these sum: across grants, and on top of the largest maximum (each Chain
 *   Veil resolution is one more activation).
 *
 * A resolution-time one-shot that records the grant on the player, so it outlives the spell or
 * ability that made it. [planeswalkerFilter] is matched against the ability's source on projected
 * state each time an ability is offered and activated, so a planeswalker that enters later in the
 * turn is covered. Narrower than the per-permanent
 * [AllowLoyaltyActivationsThisTurnEffect] (one object, lapses when it leaves) and than the static
 * `LoyaltyActivationPermission` (lasts only while its source does).
 */
@SerialName("GrantLoyaltyActivationPermission")
@Serializable
data class GrantLoyaltyActivationPermissionEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val planeswalkerFilter: GameObjectFilter = GameObjectFilter.Planeswalker,
    val instantSpeed: Boolean = false,
    val times: Int = 1,
    val duration: Duration = Duration.EndOfTurn,
    val additionalActivations: Int = 0
) : Effect {
    init {
        require(times >= 1) { "GrantLoyaltyActivationPermissionEffect.times must be at least 1, was $times" }
        require(additionalActivations >= 0) {
            "GrantLoyaltyActivationPermissionEffect.additionalActivations must not be negative, was $additionalActivations"
        }
        require(instantSpeed || times >= 2 || additionalActivations >= 1) {
            "GrantLoyaltyActivationPermissionEffect must lift timing or allow more activations"
        }
    }

    override val description: String = buildString {
        if (duration != Duration.Permanent) {
            append(duration.description.replaceFirstChar { it.uppercase() })
            append(", ")
            append(target.description)
        } else {
            append(target.description.replaceFirstChar { it.uppercase() })
        }
        append(" may activate loyalty abilities of ")
        append(planeswalkerFilter.description)
        append("s")
        if (times >= 2) append(if (times == 2) " twice" else " $times times")
        if (instantSpeed) append(" on any player's turn any time you could cast an instant")
        if (times >= 2) append(" rather than only once")
        if (additionalActivations >= 1) {
            append(if (additionalActivations == 1) " one additional time" else " $additionalActivations additional times")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = planeswalkerFilter.applyTextReplacement(replacer)
        return if (newFilter !== planeswalkerFilter) copy(planeswalkerFilter = newFilter) else this
    }
}

/**
 * [target] may tap permanents they don't control that match [permanentFilter] for mana, for
 * [duration]; mana made that way carries [restriction].
 *
 * CR 602.2: only an object's controller can activate its activated abilities unless the object
 * says otherwise — this is the "otherwise", granted from outside. CR 106.12 defines "tap [a
 * permanent] for mana" as activating a mana ability of it that includes {T} in its cost, so only
 * those mana abilities are lifted; the ability's controller is the player who activated it
 * (CR 113.8), so the mana goes to them, and [restriction] rides on it (null = unrestricted). Permanents the grantee already
 * controls are untouched — they need no permission, and the restriction never reaches their mana.
 *
 * Piracy: "Until end of turn, you may tap lands you don't control for mana. Spend this mana only
 * to cast spells." — `permanentFilter = GameObjectFilter.Land`,
 * `restriction = ManaRestriction.SpellsOnly`.
 *
 * A resolution-time one-shot that records a turn-scoped grant on the player, so it outlives the
 * sorcery that made it. [permanentFilter] is matched on projected state whenever the permission
 * is consulted, so a land that changes hands later in the turn is covered.
 */
@SerialName("TapForManaPermanentsYouDontControl")
@Serializable
data class TapForManaPermanentsYouDontControlEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val permanentFilter: GameObjectFilter = GameObjectFilter.Land,
    val restriction: ManaRestriction? = null,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        if (duration != Duration.Permanent) {
            append(duration.description.replaceFirstChar { it.uppercase() })
            append(", ")
            append(target.description)
        } else {
            append(target.description.replaceFirstChar { it.uppercase() })
        }
        append(" may tap ")
        append(permanentFilter.description)
        append("s you don't control for mana")
        if (restriction != null) {
            append(". ")
            append(restriction.description)
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = permanentFilter.applyTextReplacement(replacer)
        val newRestriction = restriction?.applyTextReplacement(replacer)
        return if (newFilter !== permanentFilter || newRestriction !== restriction)
            copy(permanentFilter = newFilter, restriction = newRestriction) else this
    }
}

/**
 * Target player loses the game.
 * Used for cards like Phage the Untouchable: "that player loses the game."
 *
 * @param target The player who loses the game
 * @param message Optional message describing why they lost (shown in game-over screen)
 */
@SerialName("LoseGame")
@Serializable
data class LoseGameEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val message: String? = null
) : Effect {
    override val description: String = "${target.description.replaceFirstChar { it.uppercase() }} loses the game"
}

/**
 * Target player wins the game.
 * Used for cards like Simic Ascendancy and Coalition Victory.
 *
 * Implemented as "all opponents of [target] lose the game" — state-based actions
 * then resolve gameOver with the remaining player as winner.
 *
 * @param target The player who wins (default: controller)
 * @param message Optional message describing the win condition (shown in game-over screen)
 */
@SerialName("WinGame")
@Serializable
data class WinGameEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val message: String? = null
) : Effect {
    override val description: String = "${target.description.replaceFirstChar { it.uppercase() }} wins the game"
}

/**
 * "The game is a draw." (CR 104.4c) — the game ends at once with no winner and no loser
 * (Divine Intervention).
 *
 * Neither [WinGameEffect] nor [LoseGameEffect] can take it: both name a player and work through
 * losses, so "can't lose the game" and "can't win the game" grants interfere with them. A draw
 * marks nobody as having lost, so neither grant stops it. The engine has no limited range of
 * influence, so the draw ends the whole game (CR 104.4e applies only with that option).
 */
@SerialName("GameIsDraw")
@Serializable
data object GameIsDrawEffect : Effect {
    override val description: String = "the game is a draw"
}

/**
 * Grant a protection-style evasion keyword (shroud or hexproof) to a target entity for
 * the specified duration. Works for players, creatures, and planeswalkers.
 *
 * This is the player-aware counterpart to [GrantKeywordEffect]: a player can't carry a
 * keyword via the normal projection layer, so player targets get the matching player
 * protection component instead, while permanent targets get a Layer-6 floating keyword
 * (identical to what `GrantKeyword` would produce).
 *
 * Used for cards like Gilded Light ("You gain shroud until end of turn") and Dawn's Truce
 * ("You and permanents you control gain hexproof until end of turn"). Reach it through the
 * [com.wingedsheep.sdk.dsl.Effects.GrantShroud] / [com.wingedsheep.sdk.dsl.Effects.GrantHexproof]
 * facades rather than constructing it directly.
 *
 * [from] narrows hexproof to "hexproof from [quality]" (CR 702.11d) — Veil of Summer's "You and
 * permanents you control gain hexproof from blue and from black". A permanent gets the same
 * projected `HEXPROOF_FROM_*` keywords a printed hexproof-from carries; a player gets the scopes on
 * a player component the targeting rules read against each spell's or ability's source, opponents
 * only. Null is full hexproof (or shroud), the old behaviour.
 *
 * @param keyword The protection keyword to grant — [Keyword.SHROUD] or [Keyword.HEXPROOF].
 * @param target The entity to grant the keyword to (player, creature, or planeswalker).
 * @param duration How long the grant lasts.
 * @param from The quality the hexproof is from; null for full hexproof. Only with [Keyword.HEXPROOF].
 */
@SerialName("GrantEvasionKeyword")
@Serializable
data class GrantEvasionKeywordEffect(
    val keyword: Keyword,
    val target: EffectTarget = EffectTarget.Controller,
    val duration: Duration = Duration.EndOfTurn,
    val from: ProtectionScope? = null
) : Effect {
    init {
        if (from != null) {
            require(keyword == Keyword.HEXPROOF) { "GrantEvasionKeyword.from only narrows hexproof, not $keyword" }
            require(GrantHexproofFromToGroup.isSupported(from)) { "GrantEvasionKeyword has no hexproof keyword for $from" }
        }
    }

    override val description: String = buildString {
        val verb = if (target == EffectTarget.Controller) "gain" else "gains"
        append("${target.description.replaceFirstChar { it.uppercase() }} $verb ${keyword.displayName.lowercase()}")
        if (from != null) append(" from ${from.protectionDescription()}")
        append(" ${duration.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFrom = from?.applyTextReplacement(replacer)
        return if (newFrom !== from) copy(from = newFrom) else this
    }
}

/**
 * Grant permission to cast creature spells from your graveyard by paying the forage
 * additional cost. Creatures cast this way enter with a finality counter.
 *
 * Used for Osteomancer Adept's activated ability.
 *
 * @param duration How long the permission lasts
 */
@SerialName("GrantCastCreaturesFromGraveyardWithForage")
@Serializable
data class GrantCastCreaturesFromGraveyardWithForageEffect(
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = "Until end of turn, you may cast creature spells from your graveyard by foraging in addition to paying their other costs. If you cast a spell this way, that creature enters with a finality counter on it"
}

/**
 * Grant a flat damage bonus to a player's sources for the specified duration.
 * When a source matching the filter that the player controls would deal damage,
 * it deals that much damage plus the bonus amount instead.
 *
 * Used for cards like The Flame of Keld (Chapter III): "If a red source you control
 * would deal damage to a permanent or player this turn, it deals that much damage plus 2 instead."
 *
 * @param bonusAmount The flat damage bonus to add
 * @param sourceFilter Filter for which sources get the bonus (e.g., GameObjectFilter.Any.withColor(Color.RED))
 * @param target The player who gets the damage bonus (default: controller)
 * @param duration How long the bonus lasts (default: EndOfTurn)
 */
@SerialName("GrantDamageBonus")
@Serializable
data class GrantDamageBonusEffect(
    val bonusAmount: Int,
    val sourceFilter: GameObjectFilter = GameObjectFilter.Any,
    val target: EffectTarget = EffectTarget.Controller,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("If ${sourceFilter.description} ${target.description} controls would deal damage to a permanent or player")
        append(", it deals that much damage plus $bonusAmount instead")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSourceFilter = sourceFilter.applyTextReplacement(replacer)
        return if (newSourceFilter === sourceFilter) this else copy(sourceFilter = newSourceFilter)
    }
}

// =============================================================================
// Gift Effects
// =============================================================================

/**
 * Signals that a gift was given (Bloomburrow gift mechanic).
 * Emits a GiftGivenEvent so that cards like Jolly Gerbils can trigger.
 * This effect has no game state change — it only produces the event.
 */
@SerialName("GiftGiven")
@Serializable
data object GiftGivenEffect : Effect {
    override val description: String = "Give a gift"
}

// =============================================================================
// Forage Effects
// =============================================================================

/**
 * Signals that a forage was taken (CR 701.59a) so that "Whenever you forage" triggers fire.
 *
 * A marker with no state change of its own, exactly like [GiftGivenEffect] — and it exists for the
 * same reason: the keyword action's *effect* form lowers to generic gather/select/move and sacrifice
 * effects, so there is no forage-shaped executor for the event to come out of.
 * `Patterns.Mechanic.forage` appends this to each of its two modes; the three *cost* contexts emit
 * the event from their shared payment implementation instead, and never reach this.
 */
@SerialName("Foraged")
@Serializable
data object ForagedEffect : Effect {
    override val description: String = "Forage"
}

/**
 * Grant a keyword to spells of a certain type that the controller casts.
 * Used for emblems like Ral's "Instant and sorcery spells you cast have storm."
 *
 * @property keyword The keyword to grant (e.g., STORM)
 * @property spellFilter Which spell types get the keyword (e.g., INSTANT_OR_SORCERY)
 */
@SerialName("GrantSpellKeyword")
@Serializable
data class GrantSpellKeywordEffect(
    val keyword: Keyword,
    val spellFilter: GameObjectFilter
) : Effect {
    override val description: String =
        "${spellFilter.description} spells you cast have ${keyword.displayName.lowercase()}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newSpellFilter = spellFilter.applyTextReplacement(replacer)
        return if (newSpellFilter === spellFilter) this else copy(spellFilter = newSpellFilter)
    }
}

/**
 * What a [GrantFlashToSpellsEffect] covers. Playing a card means casting it as a spell or playing it
 * as a land, whichever is appropriate (CR 701.18b), so only [CARDS_PLAYED] reaches a land play.
 */
@Serializable
enum class FlashGrantScope(val verb: String, val participle: String, val noun: String) {
    /** "Spells you cast … as though they had flash" (Borne Upon a Wind, Quicken). */
    SPELLS_CAST("cast", "cast", "spell"),

    /** "Cards you play … as though they had flash" (Scout's Warning). */
    CARDS_PLAYED("play", "played", "card"),
}

/**
 * [target] may cast spells matching [spellFilter] as though they had flash, for [duration].
 *
 * Player-scoped, duration-bounded counterpart to the permanent-static
 * [com.wingedsheep.sdk.scripting.GrantFlashToSpellType]: the static lives on a battlefield
 * permanent and applies as long as the source is on the battlefield, while this Effect is a
 * resolution-time one-shot that records a turn-scoped grant on the target player and survives
 * the source (sorcery/instant) leaving the stack.
 *
 * Used for Borne Upon a Wind: "You may cast spells this turn as though they had flash."
 * Composes for narrower-filter variants like "you may cast sorcery spells as though they had
 * flash until end of turn" by passing `GameObjectFilter.Sorcery`.
 *
 * Per CR 702.8a flash means "you may play this card any time you could cast an instant." The
 * permission is read at cast-legality time (CR 601.3) by `CastPermissionUtils.hasGrantedFlash`,
 * so it composes with every casting path that already honors flash.
 *
 * **One-shot ("the next … spell").** With `duration = Duration.NextUse(…)` the grant covers only
 * [target]'s *next* matching spell this turn: "The next sorcery spell you cast this turn can be cast
 * as though it had flash" (Quicken, Savage Summoning). The first matching spell [target] casts this
 * turn spends the grant — even one cast at a time it could have been cast anyway (Quicken and Savage
 * Summoning rulings) — and several such grants are all spent by that one spell. An unspent grant
 * lapses at end of turn.
 *
 * **Cards played ([FlashGrantScope.CARDS_PLAYED]).** "The next creature card you play this turn can be
 * *played* as though it had flash" (Scout's Warning) also covers playing a matching land card (CR
 * 701.18b: playing a card is playing it as a land or casting it as a spell). The land still needs the
 * player's own turn and a land play left (CR 305.2b, 305.3); only the main-phase and empty-stack
 * timing is lifted. A one-shot grant is spent by whichever comes first, the land or the spell.
 *
 * A spell cast face down is judged by its face-down characteristics — a nameless, colorless 2/2
 * creature (CR 708.4) — for every scope.
 *
 * @property target Whose spells gain flash (default: controller).
 * @property spellFilter Which spells — or cards, under [FlashGrantScope.CARDS_PLAYED] — gain flash
 *   (defaults to all of them).
 * @property duration How long the grant lasts (default: end of turn). The "as long as ~ is on
 *   the battlefield" variant is covered by [com.wingedsheep.sdk.scripting.GrantFlashToSpellType]
 *   instead, so this effect's typical durations are `EndOfTurn`, `UntilYourNextTurn`, and
 *   `NextUse` for the one-shot "next spell" grant.
 * @property scope Whether only spells cast are covered (default), or every matching card played.
 */
@SerialName("GrantFlashToSpells")
@Serializable
data class GrantFlashToSpellsEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val spellFilter: GameObjectFilter = GameObjectFilter.Any,
    val duration: Duration = Duration.EndOfTurn,
    val scope: FlashGrantScope = FlashGrantScope.SPELLS_CAST
) : Effect {
    override val description: String = if (duration is Duration.NextUse) buildString {
        append("The next ")
        if (spellFilter != GameObjectFilter.Any) append("${spellFilter.description} ")
        append("${scope.noun} ")
        append(if (target == EffectTarget.Controller) "you ${scope.verb}" else "${target.description} ${scope.verb}s")
        append(" this turn can be ${scope.participle} as though it had flash")
    } else buildString {
        append(target.description.replaceFirstChar { it.uppercase() })
        append(" may ${scope.verb} ")
        append(if (spellFilter == GameObjectFilter.Any) "${scope.noun}s" else "${spellFilter.description} ${scope.noun}s")
        if (duration != Duration.Permanent) append(" ${duration.description}")
        append(" as though they had flash")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = spellFilter.applyTextReplacement(replacer)
        return if (newFilter !== spellFilter) copy(spellFilter = newFilter) else this
    }
}

/**
 * Spells matching [spellFilter] that [target] casts can't be countered until [duration].
 *
 * Player-scoped counterpart to the permanent-static [com.wingedsheep.sdk.scripting.GrantCantBeCountered]:
 * grants the same protection but with a duration and a controller scope, so it can be
 * triggered by activated abilities like Domri, Anarch of Bolas's +1
 * ("Creature spells you cast this turn can't be countered.").
 *
 * @property target Whose spells gain the protection (default: controller).
 * @property spellFilter Which spell types are protected (defaults to creature spells).
 * @property duration How long the protection lasts (default: end of turn).
 * @property counteredBy When set, the protection only stops counters from *spells* matching this
 *   filter — "can't be countered by blue or black spells" (Autumn's Veil). The countering spell is
 *   judged as it resolves; abilities (from any source) can still counter. Null (the default)
 *   stops every counter.
 */
@SerialName("GrantSpellsCantBeCountered")
@Serializable
data class GrantSpellsCantBeCounteredEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val spellFilter: GameObjectFilter = GameObjectFilter.Creature,
    val duration: Duration = Duration.EndOfTurn,
    val counteredBy: GameObjectFilter? = null
) : Effect {
    override val description: String =
        "${if (spellFilter == GameObjectFilter.Any) "" else "${spellFilter.description} "}spells ${target.description} cast${if (duration == Duration.Permanent) "" else " ${duration.description}"} can't be countered" +
            (counteredBy?.let { " by ${it.description} spells" } ?: "")

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = spellFilter.applyTextReplacement(replacer)
        val newCounteredBy = counteredBy?.applyTextReplacement(replacer)
        return if (newFilter !== spellFilter || newCounteredBy !== counteredBy)
            copy(spellFilter = newFilter, counteredBy = newCounteredBy) else this
    }
}

/**
 * Create a permanent emblem that grants a static modification to all permanents matching a filter.
 * Used for planeswalker -X abilities that produce a static-ability emblem
 * (e.g., Oko's "Creatures you control of the chosen type get +3/+3 and have vigilance and hexproof").
 *
 * The filter may use [GroupFilter.chosenSubtypeKey] to bind the affected creatures to a creature type
 * chosen earlier in a pipeline (via [ChooseCreatureTypeEffect]). When the executor resolves, it
 * captures the chosen type so the emblem can re-evaluate the filter against future battlefield state.
 *
 * Composes with `ChooseCreatureTypeEffect then CreatePermanentEmblem(...)`.
 *
 * An emblem whose text affects its **controller** rather than a group of permanents ("You may cast
 * spells from your hand without paying their mana costs" — Tamiyo, Field Researcher's −7) carries
 * that wording in [ownedStaticAbilities] instead, and leaves [groupFilter] at its default. The
 * emblem entity then reads as a source of those statics exactly as a battlefield permanent printing
 * them would, so no separate "player permission" concept is needed.
 *
 * An emblem with an activated ability of its own ("Tap an untapped artifact you control: This
 * emblem deals 1 damage to any target." — Karn, Living Legacy's −7) carries it in
 * [ownedActivatedAbilities]. Its controller activates it from the command zone (CR 114.4), the
 * emblem is the ability's source (so "this emblem deals damage" names the emblem), and nothing
 * that strips a permanent's abilities reaches it. Contrast [grantedActivatedAbilities], which the
 * emblem hands to each permanent in [groupFilter] (Arlinn Kord's "Creatures you control have
 * '{T}: …'") — the permanent is that ability's source.
 *
 * An emblem whose text is a replacement effect ("If you control a creature, damage that would reduce
 * your life total to less than 1 reduces it to 1 instead." — Serra the Benevolent's −6) carries it in
 * [ownedReplacementEffects]. The emblem is its source and its controller is "you", read by the same
 * scans that read a permanent printing the replacement — today the life-total family
 * (`LifeLossFloor`, `ModifyLifeLoss`, `ReplaceLifeReductionToZero`) and the other read sites that go
 * through the engine's active-replacement enumeration (token creation, `LoyaltyDamageFloor`), the
 * damage chain, and the event pipeline (draws, life gain). Families whose scans walk only the
 * battlefield (zone changes, enters-tapped, life payment) don't see an emblem; no printed emblem has one.
 *
 * @property groupFilter Which permanents the emblem affects. Unused — and so left at its default —
 *   by an emblem that carries no group modification at all, only [ownedStaticAbilities].
 * @property powerBonus Power modification applied to each affected creature.
 * @property toughnessBonus Toughness modification applied to each affected creature.
 * @property grantedKeywords Keywords granted to each affected creature.
 * @property grantedActivatedAbilities Activated abilities granted to each permanent in [groupFilter].
 * @property ownedStaticAbilities Static abilities the *emblem itself* has, as though printed on it.
 * @property ownedActivatedAbilities Activated abilities the *emblem itself* has; the emblem is their
 *   source and its controller activates them.
 * @property ownedReplacementEffects Replacement effects the *emblem itself* has, as though printed on it.
 * @property emblemDescription Human-readable description of the emblem (without the "You get an emblem with" prefix).
 */
@SerialName("CreatePermanentEmblem")
@Serializable
data class CreatePermanentEmblemEffect(
    val groupFilter: GroupFilter = GroupFilter(GameObjectFilter.Any),
    val powerBonus: Int = 0,
    val toughnessBonus: Int = 0,
    val grantedKeywords: List<String> = emptyList(),
    val grantedActivatedAbilities: List<com.wingedsheep.sdk.scripting.ActivatedAbility> = emptyList(),
    val ownedStaticAbilities: List<com.wingedsheep.sdk.scripting.StaticAbility> = emptyList(),
    val ownedActivatedAbilities: List<com.wingedsheep.sdk.scripting.ActivatedAbility> = emptyList(),
    val ownedReplacementEffects: List<com.wingedsheep.sdk.scripting.ReplacementEffect> = emptyList(),
    val emblemDescription: String
) : Effect {
    override val description: String = "You get an emblem with \"$emblemDescription\""

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newGroupFilter = groupFilter.applyTextReplacement(replacer)
        val newGrantedKeywords = grantedKeywords.map { replaceKeywordText(it, replacer) }
        val newGrantedActivatedAbilities = grantedActivatedAbilities.applyTextReplacement(replacer)
        val newOwnedStaticAbilities = ownedStaticAbilities.applyTextReplacement(replacer)
        val newOwnedActivatedAbilities = ownedActivatedAbilities.applyTextReplacement(replacer)
        val newOwnedReplacementEffects = ownedReplacementEffects.applyTextReplacement(replacer)
        return if (newGroupFilter === groupFilter && newGrantedKeywords == grantedKeywords &&
            newGrantedActivatedAbilities === grantedActivatedAbilities &&
            newOwnedStaticAbilities === ownedStaticAbilities &&
            newOwnedActivatedAbilities === ownedActivatedAbilities &&
            newOwnedReplacementEffects === ownedReplacementEffects) this
        else copy(groupFilter = newGroupFilter, grantedKeywords = newGrantedKeywords,
            grantedActivatedAbilities = newGrantedActivatedAbilities, ownedStaticAbilities = newOwnedStaticAbilities,
            ownedActivatedAbilities = newOwnedActivatedAbilities,
            ownedReplacementEffects = newOwnedReplacementEffects)
    }
}

/**
 * Grants the city's blessing to a player (CR 702.131 / 700.5).
 *
 * Once a player has the city's blessing, they have it for the rest of the game and
 * it can never be removed. Applying this effect to a player who already has the
 * blessing is a no-op.
 *
 * Used as the post-resolution effect of Ascend triggers (typically gated by
 * [com.wingedsheep.sdk.scripting.conditions.Compare] "you control 10+ permanents").
 *
 * @param target The player to grant the city's blessing to. Defaults to the
 *   ability's controller, matching Ascend's "you get the city's blessing" wording.
 */
@SerialName("GainCitysBlessing")
@Serializable
data class GainCitysBlessingEffect(
    val target: EffectTarget = EffectTarget.Controller
) : Effect {
    override val description: String = "${target.description.replaceFirstChar { it.uppercase() }} ${if (target.description.equals("you", ignoreCase = true)) "get" else "gets"} the city's blessing"
}

/**
 * "[target] becomes the monarch" (Conspiracy: Take the Crown, CR 725) / "[target] takes the
 * initiative" (CR 726) — hand a single-holder [PlayerDesignation] to a player.
 *
 * Both are titles exactly one player can hold: as a player takes one, its current holder ceases to
 * have it (CR 725.3, CR 726.3), so this effect *moves* the title rather than granting a copy. The
 * inherent abilities of holding it — the monarch's end-step draw and combat-damage steal (CR 725.2),
 * the initiative's upkeep venture, combat-damage steal and on-taking venture (CR 726.2) — belong to
 * the engine, not to the card that handed it out, so they keep working after that card is gone.
 *
 * The two differ on a holder taking it again: becoming the monarch while already the monarch is a
 * no-op, but taking the initiative while already having it still counts as taking it, so "whenever a
 * player takes the initiative" triggers again (CR 726.5) — no second designation is created.
 *
 * One effect over a [designation] axis rather than one per title: hand-off, legality and the
 * leave-the-game succession are the same for both, and only the engine's inherent abilities differ.
 *
 * @param target The player who takes it. Defaults to the ability's controller, matching the printed
 *   "you become the monarch" / "you take the initiative".
 */
@SerialName("TakeDesignation")
@Serializable
data class TakeDesignationEffect(
    val designation: PlayerDesignation,
    val target: EffectTarget = EffectTarget.Controller,
    val barredUntilEndOfTurn: EffectTarget? = null,
) : Effect {
    override val description: String = when (designation) {
        PlayerDesignation.MONARCH ->
            if (target == EffectTarget.Controller) "You become the monarch"
            else "${target.description.replaceFirstChar { it.uppercase() }} becomes the monarch"
        PlayerDesignation.INITIATIVE ->
            if (target == EffectTarget.Controller) "You take the initiative"
            else "${target.description.replaceFirstChar { it.uppercase() }} takes the initiative"
    }
}

/**
 * "Venture into the dungeon" (CR 701.49) — and its "venture into [quality]" variant (CR 701.49d),
 * of which "venture into Undercity" is the only one printed.
 *
 * If [target] isn't in a dungeon, they choose a dungeon card from outside the game, put it into the
 * command zone and put their venture marker on its topmost room (CR 701.49a). Otherwise they move the
 * marker to the next room, choosing which arrow to follow where there are several (CR 701.49b). On the
 * bottommost room they complete the dungeon and start a new one (CR 701.49c). Each room's ability
 * triggers as the marker moves into it (CR 309.4c).
 *
 * @param target The venturing player. Defaults to the ability's controller.
 * @param into The name of the dungeon a "venture into [quality]" restricts the *choice* to (CR
 *   701.49d) — `"Undercity"` for the initiative. Only consulted when the player chooses a new dungeon;
 *   a player already in a dungeon advances there as usual. `null` is the ordinary venture, which can
 *   choose any dungeon except one that may only be entered by name (Undercity's "You can't enter this
 *   dungeon unless you 'venture into Undercity.'").
 */
@SerialName("VentureIntoTheDungeon")
@Serializable
data class VentureIntoTheDungeonEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val into: String? = null
) : Effect {
    override val description: String = run {
        val destination = into ?: "the dungeon"
        if (target == EffectTarget.Controller) "Venture into $destination"
        else "${target.description.replaceFirstChar { it.uppercase() }} ventures into $destination"
    }
}

/**
 * Changes the target player's **speed** by a signed [amount] (Aetherdrift, CR 702.179).
 *
 * One effect covers both directions because the set needs both: the inherent speed trigger raises
 * speed ("your speed increases by 1", CR 702.179d) while Spikeshell Harrier lowers it ("reduce that
 * opponent's speed by 1. This effect can't reduce their speed below 1"). Splitting them would mean two
 * near-identical types and executors over one concept, so a negative [amount] plus [minimum] expresses
 * the reducing half. Reach for the [com.wingedsheep.sdk.dsl.Effects.IncreaseSpeed] /
 * [com.wingedsheep.sdk.dsl.Effects.ReduceSpeed] facades rather than constructing this directly — they
 * keep the call site reading like the card.
 *
 * Speed is a player designation like the city's blessing: it survives the source leaving play, so it
 * lives on the player, not the permanent. Three rules are folded into the executor rather than the
 * call site:
 *
 * - CR 702.179c — a player who has *no* speed and is told to increase it simply ends up at that
 *   amount. Since [com.wingedsheep.sdk.core.Speed.NONE] is 0 this falls out of plain addition.
 * - CR 702.179e — "max speed" is a speed of exactly 4, so the result is clamped to
 *   [com.wingedsheep.sdk.core.Speed.MAX]. Changing a player already at max speed by a positive amount
 *   is a no-op.
 * - A change never moves speed the *wrong* way. A reduction can't push a player who has no speed up to
 *   [minimum] (that would hand them the designation they don't have), and can't be turned into a gain
 *   by a floor above their current speed.
 *
 * @param target The player whose speed changes. Defaults to the ability's controller ("your speed").
 * @param amount The signed change, before clamping. Positive raises, negative reduces.
 * @param minimum Floor for a reduction — Spikeshell Harrier's "can't reduce their speed below 1"
 *   passes [com.wingedsheep.sdk.core.Speed.STARTING]. Ignored when [amount] is positive.
 */
@SerialName("ChangeSpeed")
@Serializable
data class ChangeSpeedEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val amount: DynamicAmount = DynamicAmount.Fixed(1),
    val minimum: Int = 0
) : Effect {
    override val description: String = buildString {
        append(if (target == EffectTarget.Controller) "Your" else "${target.description}'s")
        val fixed = (amount as? DynamicAmount.Fixed)?.amount
        when {
            fixed != null && fixed < 0 -> append(" speed decreases by ${-fixed}")
            else -> append(" speed increases by ${amount.description}")
        }
        if (minimum > 0 && (fixed == null || fixed < 0)) {
            append(", but not below $minimum")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount !== amount) copy(amount = newAmount) else this
    }
}

/**
 * Removes the target player's maximum hand size for the rest of the game
 * ("you have no maximum hand size for the rest of the game"), or for a shorter [duration]
 * ("you have no maximum hand size until your next turn" — Deep Space Scan, Live Long and Prosper).
 *
 * Unlike [com.wingedsheep.sdk.scripting.NoMaximumHandSize] — a permanent's *static* ability
 * that only applies while that permanent is on the battlefield (Reliquary Tower, Thought Vessel)
 * — this is a one-shot resolution effect that confers a player-scoped, permanent property. It
 * survives the source leaving any zone (e.g. Wisdom of Ages exiles itself on resolution), so it
 * must live on the player, not on a permanent. Applying it to a player who already has no maximum
 * hand size is a no-op.
 *
 * @param target The player who loses their maximum hand size. Defaults to the ability's
 *   controller, matching "you have no maximum hand size for the rest of the game".
 * @param duration How long the player has no maximum hand size: [Duration.Permanent] (the rest of
 *   the game, the default) or [Duration.UntilYourNextTurn] — keyed to the effect's controller, so it
 *   lapses after the untap step of *their* next turn even when [target] is another player.
 */
@SerialName("RemoveMaximumHandSize")
@Serializable
data class RemoveMaximumHandSizeEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val duration: Duration = Duration.Permanent
) : Effect {
    init {
        require(duration == Duration.Permanent || duration == Duration.UntilYourNextTurn) {
            "RemoveMaximumHandSize supports Duration.Permanent and Duration.UntilYourNextTurn, not $duration"
        }
    }

    override val description: String =
        "${target.description.replaceFirstChar { it.uppercase() }} has no maximum hand size " +
            if (duration == Duration.Permanent) "for the rest of the game" else duration.description
}

/**
 * Reduces the target player's maximum hand size by [amount] for the rest of the game
 * ("your maximum hand size is reduced by three for the rest of the game" — Inspired Idea).
 *
 * Like [RemoveMaximumHandSizeEffect], this is a one-shot resolution effect that confers a
 * player-scoped, permanent property rather than a battlefield-only static
 * ([com.wingedsheep.sdk.scripting.SetMaximumHandSize]): the reduction survives the source (a
 * sorcery/instant) leaving the stack. [amount] is evaluated once at resolution and locked in —
 * "for the rest of the game" snapshots the number, and repeated applications *accumulate* (two
 * Inspired Ideas reduce your maximum by six). If the player has no maximum hand size (Reliquary
 * Tower / Wisdom of Ages) the reduction has nothing to reduce and is inert until a maximum exists.
 *
 * [amount] is a [DynamicAmount] for parity with [SetMaximumHandSize]; fixed-reduction cards pass
 * [DynamicAmount.Fixed].
 *
 * @param target The player whose maximum hand size is reduced. Defaults to the ability's
 *   controller, matching "your maximum hand size is reduced …".
 * @param amount How much to reduce the maximum hand size by (clamped to ≥ 0 by the engine).
 */
@SerialName("ReduceMaximumHandSize")
@Serializable
data class ReduceMaximumHandSizeEffect(
    val amount: DynamicAmount,
    val target: EffectTarget = EffectTarget.Controller
) : Effect {
    override val description: String =
        "${target.description.replaceFirstChar { it.uppercase() }} maximum hand size is reduced by ${amount.description} for the rest of the game"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount !== amount) copy(amount = newAmount) else this
    }
}

/**
 * Lock [target] player's life gain — they can't gain life for [duration].
 *
 * Unlike the [com.wingedsheep.sdk.scripting.PreventLifeGain] replacement effect (a static that
 * ends when its source permanent leaves the battlefield), this is a one-shot effect that tags the
 * player directly, so the lock is independent of the source. With the default [Duration.Permanent]
 * it lasts for the rest of the game (Screaming Nemesis: "If a player is dealt damage this way,
 * they can't gain life for the rest of the game"); [Duration.EndOfTurn] / [Duration.UntilYourNextTurn]
 * are also honored for turn-scoped variants.
 *
 * Non-player targets are a no-op — only players have a life total to lock — so this composes
 * safely with a "deal damage to any target" rider that may hit a creature or planeswalker.
 *
 * @param target The player whose life gain is locked.
 * @param duration How long the lock lasts (default: rest of game).
 */
@SerialName("LockLifeGain")
@Serializable
data class LockLifeGainEffect(
    val target: EffectTarget = EffectTarget.PlayerRef(Player.TargetPlayer),
    val duration: Duration = Duration.Permanent
) : Effect {
    override val description: String = buildString {
        append(target.description.replaceFirstChar { it.uppercase() })
        append(" can't gain life")
        when (duration) {
            Duration.Permanent -> append(" for the rest of the game")
            Duration.EndOfTurn -> append(" this turn")
            Duration.UntilYourNextTurn -> append(" until your next turn")
            else -> {}
        }
    }
}

/**
 * Lock [target] player's life loss — they can't lose life for [duration] (CR 119.8): damage and
 * "lose N life" leave their total unchanged, an exchange or redistribution can't lower it, and a
 * cost that pays life can't be paid.
 *
 * The sibling of [LockLifeGainEffect]; "your life total can't change" (CR 119.7–8) is both locks
 * (Flare of Fortitude). Tags the player directly, so it is independent of its source. Non-player
 * targets are a no-op.
 *
 * @param target The player whose life loss is locked.
 * @param duration How long the lock lasts (default: rest of game).
 */
@SerialName("LockLifeLoss")
@Serializable
data class LockLifeLossEffect(
    val target: EffectTarget = EffectTarget.PlayerRef(Player.TargetPlayer),
    val duration: Duration = Duration.Permanent
) : Effect {
    override val description: String = buildString {
        append(target.description.replaceFirstChar { it.uppercase() })
        append(" can't lose life")
        when (duration) {
            Duration.Permanent -> append(" for the rest of the game")
            Duration.EndOfTurn -> append(" this turn")
            Duration.UntilYourNextTurn -> append(" until your next turn")
            else -> {}
        }
    }
}

/**
 * Lock [target] player's counters — "that player can't get counters" for [duration] (CR 122.1:
 * players can have counters too). While the lock holds, no counter of any kind can be put on that
 * player: placements by effects, damage (infect and toxic poison), proliferate and replacement
 * effects all put none, and a cost that would give that player counters ("Ward—Get five poison
 * counters") can't be paid.
 *
 * The player-scoped sibling of granting a permanent [com.wingedsheep.sdk.core.AbilityFlag.CANT_RECEIVE_COUNTERS]
 * (`Effects.GrantKeyword(AbilityFlag.CANT_RECEIVE_COUNTERS, …)`): players aren't projected, so a
 * floating grant can't reach them — the lock tags the player directly, as [LockLifeGainEffect] /
 * [LockLifeLossEffect] do for life. Neither of those takes the axis (they lock a life total, this
 * locks counters), and the Melira-style cap (`CapCounterPlacementThisTurn`) is a replacement's
 * turn-scoped, kind-scoped result rather than an effect a card can name.
 *
 * Durations: [Duration.WhileSourceOnBattlefield] (Suncleanser — "for as long as this creature
 * remains on the battlefield"; the lock ends for good once that source object leaves, and a new
 * object with the same card does not revive it, CR 611.2b), [Duration.EndOfTurn] and
 * [Duration.Permanent]. Non-player targets are a no-op.
 *
 * @param target The player who can't get counters.
 * @param duration How long the lock lasts.
 */
@SerialName("LockPlayerCounters")
@Serializable
data class LockPlayerCountersEffect(
    val target: EffectTarget = EffectTarget.PlayerRef(Player.TargetPlayer),
    val duration: Duration = Duration.Permanent
) : Effect {
    init {
        require(
            duration is Duration.WhileSourceOnBattlefield ||
                duration == Duration.EndOfTurn || duration == Duration.Permanent
        ) { "LockPlayerCountersEffect supports WhileSourceOnBattlefield, EndOfTurn and Permanent, not $duration" }
    }

    override val description: String = buildString {
        append(target.description.replaceFirstChar { it.uppercase() })
        append(" can't get counters")
        when (duration) {
            Duration.Permanent -> append(" for the rest of the game")
            Duration.EndOfTurn -> append(" this turn")
            else -> append(" ").append(duration.description)
        }
    }
}

/**
 * "The Ring tempts you" (CR 701.54). The target player gets an emblem named The Ring (if they
 * don't have one) and chooses a creature they control to become their Ring-bearer. The emblem's
 * four cumulative abilities are gated by how many times that player has been tempted.
 *
 * @param target The tempted player. Defaults to the ability's controller ("the Ring tempts you").
 */
@SerialName("TheRingTemptsYou")
@Serializable
data class TheRingTemptsYouEffect(
    val target: EffectTarget = EffectTarget.Controller
) : Effect {
    override val description: String = "the Ring tempts ${target.description}"
}

/**
 * "Choose a number, then [effect]." The controller is prompted for an integer in
 * [[minValue], [maxValue]] (or, with [random], the engine picks one); the chosen number is stamped onto the effect context (as the
 * X value) and [then] is executed once. Atomic effects and filters read the chosen number
 * via `manaValueEqualsX()` so the same
 * combinator works for any "choose a number, act on objects with that mana value" card (Void).
 *
 * Compose [then] with [CompositeEffect] when several effects key off the chosen number.
 *
 * [random] is *who* picks: `false` prompts the controller, `true` is Oracle's "choose N, M, or K
 * at random" — the engine draws uniformly from the same bounds off the game's seeded RNG, with
 * no prompt. A random choice is not a die roll (CR 706), so it fires no die-roll triggers and no
 * die-roll replacement modifies it. Tibalt's Trickery: "Choose 1, 2, or 3 at random. Its
 * controller mills that many cards…" — `ChooseNumberThen(then, 1, 3, random = true)`.
 */
@SerialName("ChooseNumberThen")
@Serializable
data class ChooseNumberThenEffect(
    val then: Effect,
    val minValue: Int = 0,
    val maxValue: DynamicAmount = DynamicAmount.Fixed(16),
    val prompt: String = "Choose a number",
    val random: Boolean = false
) : Effect {
    override val description: String =
        if (random) "Choose a number at random. ${then.description}" else "Choose a number. ${then.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newThen = then.applyTextReplacement(replacer)
        val newMax = maxValue.applyTextReplacement(replacer)
        return if (newThen !== then || newMax != maxValue) copy(then = newThen, maxValue = newMax) else this
    }
}

/**
 * "Choose a number between [minValue] and [maxValue]" and store it **durably on the source
 * permanent** in its cast-choices bag under [slot], replacing any prior value for that slot.
 *
 * Unlike [ChooseNumberThenEffect] (which stamps the number transiently into the resolution
 * context as the X value and runs an inner effect once), this records the number on the
 * permanent so a continuous characteristic-defining ability can read it for the rest of the
 * permanent's life via [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice]. The
 * **last** chosen value is what the CDA reads, matching "the last chosen number" wording.
 *
 * This is the *on-resolution* form, run from a triggered/activated ability (e.g. an upkeep
 * re-choice). For the *as-enters* "As ~ enters, choose a number" choice, prefer the replacement
 * effect [com.wingedsheep.sdk.scripting.EntersWithChoice]`(ChoiceType.NUMBER, minValue, maxValue)`
 * — it writes the same [com.wingedsheep.sdk.scripting.ChoiceSlot.CHOSEN_NUMBER] slot *before* the
 * permanent is on the battlefield (CR 614.1c), so the CDA never reads a default while the permanent
 * briefly sits at its printed P/T. Wrapping this effect in an
 * [com.wingedsheep.sdk.scripting.OnEnterRun] also works but runs *after* placement, so avoid
 * it when the entry choice feeds a P/T-defining CDA.
 *
 * Shapeshifter: "As this enters and at the beginning of your upkeep, choose a number between 0
 * and 7. Its power is the last chosen number and its toughness is 7 minus that number." The P/T
 * is a `SetBasePowerToughnessDynamicStatic(CastChoice(CHOSEN_NUMBER), Subtract(7, CastChoice(...)))`.
 *
 * For an optional "you **may** choose a number" clause, mark the *triggered ability* that runs
 * this effect `optional = true` (declining the trigger keeps the prior value) rather than baking
 * a decline path into this effect — the choice itself is always a real number when reached.
 *
 * @property minValue Lowest number the controller may choose (inclusive).
 * @property maxValue Highest number the controller may choose (inclusive).
 * @property slot Which durable cast-choices slot to write (default
 *   [com.wingedsheep.sdk.scripting.ChoiceSlot.CHOSEN_NUMBER]).
 * @property prompt Player-facing prompt text.
 */
@SerialName("ChooseNumberForSource")
@Serializable
data class ChooseNumberForSourceEffect(
    val minValue: Int = 0,
    val maxValue: Int = 7,
    val slot: com.wingedsheep.sdk.scripting.ChoiceSlot = com.wingedsheep.sdk.scripting.ChoiceSlot.CHOSEN_NUMBER,
    val prompt: String = "Choose a number"
) : Effect {
    override val description: String = "choose a number between $minValue and $maxValue"
}

/**
 * "Note <a number>" for the source permanent — evaluate [amount] once and write it **durably on
 * the source permanent** in its cast-choices bag under [slot], replacing any prior value; read it
 * back later (as "the last noted <number> for this permanent") through
 * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice].
 *
 * Sigarda's Splendor: "As this enchantment enters, note your life total. At the beginning of your
 * upkeep, draw a card if your life total is greater than or equal to the last noted life total
 * for this enchantment. Then note your life total." — `OnEnterRun(NoteNumberForSource(life))`
 * plus an upkeep trigger that compares against `CastChoice(NOTED_NUMBER)` and then notes again.
 *
 * The two closest types don't take this axis: [ChooseNumberForSourceEffect] writes the same bag
 * but from a *player's choice* in a bounded range, and [StoreNumberEffect] evaluates a
 * [DynamicAmount] but stores it only in the resolving pipeline, which is gone once the ability
 * finishes. The note lives on the permanent, so it dies with it (a new object has no note).
 * With no current source (it left before the note) the effect is a no-op.
 *
 * @property amount The number to note, evaluated once at resolution.
 * @property slot Which durable cast-choices slot to write (default
 *   [com.wingedsheep.sdk.scripting.ChoiceSlot.NOTED_NUMBER]).
 */
@SerialName("NoteNumberForSource")
@Serializable
data class NoteNumberForSourceEffect(
    val amount: DynamicAmount,
    val slot: com.wingedsheep.sdk.scripting.ChoiceSlot = com.wingedsheep.sdk.scripting.ChoiceSlot.NOTED_NUMBER
) : Effect {
    override val description: String = "note ${amount.description}"
    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount !== amount) copy(amount = newAmount) else this
    }
}

/**
 * The controller chooses an opponent; the choice is written durably onto the source entity's
 * cast-choices bag under [com.wingedsheep.sdk.scripting.ChoiceSlot.OPPONENT], where downstream
 * effects read it back through [com.wingedsheep.sdk.scripting.references.Player.ChosenOpponent].
 *
 * With a single opponent the choice is forced and resolves without a prompt, so two-player
 * games see no extra decision. Use this for choices made on resolution, such as clash.
 * Gift records its recipient during casting instead.
 */
@SerialName("ChooseOpponentForSource")
@Serializable
data class ChooseOpponentForSourceEffect(
    val prompt: String = "Choose an opponent",
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val random: Boolean = false,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val secret: Boolean = false,
) : Effect {
    override val description: String = (if (secret) "secretly " else "") +
        if (random) "choose an opponent at random" else "choose an opponent"
}

/**
 * The controller chooses a card type (CR 205.2a); the choice is written durably onto the source
 * entity's cast-choices bag under [com.wingedsheep.sdk.scripting.ChoiceSlot.CARD_TYPE], where a
 * static ability reads it back at cost-calculation / projection time through
 * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.CardTypeEqualsChosenComponent].
 *
 * The on-resolution, durable-slot analogue of an as-enters card-type choice — the same relationship
 * [ChooseNumberForSourceEffect] has to the `NUMBER` [com.wingedsheep.sdk.scripting.ReplacementEffect
 * .ChoiceType]. Modeled as a `When ~ enters` triggered ability rather than a replacement because the
 * chosen type only feeds a continuous tax, so it need not be locked in strictly *during* entry.
 *
 * When [lookAtOpponentHand] is true the controller first sees an opponent's hand (a durable reveal,
 * CR 402.3) before choosing — the "look at an opponent's hand, then choose a card type" clause of
 * Arachne, Psionic Weaver. The look is purely informational.
 *
 * @property allowedCardTypes Restrict the offered set to these card types (values from CR 205.2a:
 *   "Artifact", "Battle", "Creature", "Enchantment", "Instant", "Land", "Planeswalker", "Sorcery").
 *   `null` offers all of them. Arachne passes the seven non-creature types ("other than creature").
 * @property lookAtOpponentHand Reveal an opponent's hand to the controller before the choice: the
 *   opponent an earlier [ChooseOpponentForSourceEffect] picked.
 * @property slot Durable cast-choices slot to write (default
 *   [com.wingedsheep.sdk.scripting.ChoiceSlot.CARD_TYPE]).
 * @property prompt Player-facing prompt text.
 */
@SerialName("ChooseCardTypeForSource")
@Serializable
data class ChooseCardTypeForSourceEffect(
    val allowedCardTypes: List<String>? = null,
    val lookAtOpponentHand: Boolean = false,
    val slot: com.wingedsheep.sdk.scripting.ChoiceSlot = com.wingedsheep.sdk.scripting.ChoiceSlot.CARD_TYPE,
    val prompt: String = "Choose a card type",
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sharedByCraftMaterials: Boolean = false,
) : Effect {
    override val description: String = buildString {
        if (lookAtOpponentHand) append("look at an opponent's hand, then ")
        append("choose a card type")
        if (allowedCardTypes != null && !allowedCardTypes.contains("Creature")) {
            append(" other than creature")
        }
    }
}
