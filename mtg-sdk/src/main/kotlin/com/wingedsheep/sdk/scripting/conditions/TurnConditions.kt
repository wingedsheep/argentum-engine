package com.wingedsheep.sdk.scripting.conditions

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Turn/Phase Conditions
// =============================================================================

/**
 * Condition: "If it's your turn"
 */
@SerialName("IsYourTurn")
@Serializable
data object IsYourTurn : Condition {
    override val description: String = "if it's your turn"
}

/**
 * Condition: "If it's not your turn"
 */
@SerialName("IsNotYourTurn")
@Serializable
data object IsNotYourTurn : Condition {
    override val description: String = "if it's not your turn"
}

/**
 * Condition: "If you could cast a sorcery now" — CR 307.5: it is a main phase of your turn and the
 * stack is empty (priority is implied wherever the condition is asked: at cast legality, the player
 * acting holds it). Having a sorcery to cast doesn't matter, and nor do effects that would stop you
 * casting one.
 *
 * The gate behind "each opponent can cast spells only any time they could cast a sorcery" (Teferi,
 * Time Raveler; Teferi, Mage of Zhalfir): `PlayersCantCastSpells(EachOpponent, condition =
 * Not(CouldCastSorcery), conditionFromCaster = true)`, so "you" is the player casting. Board-derived,
 * so it reads the same at resolution and under projection. Distinct from [IsInPhase], which
 * can't see the stack.
 */
@SerialName("CouldCastSorcery")
@Serializable
data object CouldCastSorcery : Condition {
    override val description: String = "if you could cast a sorcery"
}

/**
 * Condition: "If it's an opponent's turn" — the active player is one of the controller's
 * opponents. Distinct from [IsNotYourTurn] in a team game: a teammate's turn is "not your turn" but
 * is never an opponent's turn (CR 808.4 Team vs. Team, where each teammate takes their own turn), so
 * "whenever you cast a spell during an opponent's turn" must not fire on an ally's turn.
 */
@SerialName("IsOpponentsTurn")
@Serializable
data object IsOpponentsTurn : Condition {
    override val description: String = "if it's an opponent's turn"
}

/**
 * Condition: "If it's [player]'s turn" — the [Player]-parametric form of [IsYourTurn], for a
 * turn check relative to a player other than the ability's controller. Pairs with
 * `Conditions.Not(...)` for the "if it's not their turn" wording where "their" is a non-controller
 * player: Scytheclaw Raptor's "whenever a player casts a spell, if it's not their turn" reads
 * "their" as the *casting* (triggering) player, so `Not(IsPlayersTurn(Player.TriggeringPlayer))`.
 */
@SerialName("IsPlayersTurn")
@Serializable
data class IsPlayersTurn(val player: Player) : Condition {
    override val description: String = "if it's ${player.description}'s turn"
}

/**
 * Condition: "If the current phase matches any of the listed phases"
 * When `yoursOnly = true` (default), also requires that it's the controller's turn —
 * i.e. "your main phase" means it's both your turn AND the main phase.
 * Used for cards like Dose of Dawnglow ("if it isn't your main phase").
 */
@SerialName("IsInPhase")
@Serializable
data class IsInPhase(
    val phases: List<Phase>,
    val yoursOnly: Boolean = true
) : Condition {
    override val description: String = buildString {
        append("if it's ")
        if (yoursOnly) append("your ")
        append(phases.joinToString(" or ") { it.displayName.removeSuffix(" Phase").lowercase() })
        if (phases.any { !it.isMainPhase } || phases.size > 1) append(" phase")
    }
}

/**
 * Condition: "If the current step matches any of the listed steps."
 * When `yoursOnly = true` (default), also requires that it's the controller's turn —
 * i.e. "your end step" means it's both your turn AND the end step.
 *
 * Board-derived (reads `state.step` and the active player), so it evaluates identically at
 * resolution and under projection — making it usable as a [ConditionalStaticAbility] gate.
 * Used for Zurgo, Thunder's Decree ("During your end step, ...").
 */
@SerialName("IsInStep")
@Serializable
data class IsInStep(
    val steps: List<Step>,
    val yoursOnly: Boolean = true
) : Condition {
    override val description: String = buildString {
        append("if it's ")
        if (yoursOnly) append("your ")
        append(steps.joinToString(" or ") { it.displayName.removeSuffix(" Step").lowercase() })
        append(" step")
    }
}

/**
 * Condition: "If it's the first end step of the turn."
 *
 * True while the active player is in an end step that is *not* an extra end step inserted by
 * [com.wingedsheep.sdk.scripting.effects.AddAdditionalEndStepsEffect]. This is the loop guard for
 * "there is an additional end step after this step" riders (Y'shtola Rhul): the rider only adds an
 * extra end step during the first one, so the additional end step it spawns doesn't spawn another.
 *
 * Board-derived (reads `state.step` and the active player's "in an additional end step" marker), so
 * it evaluates identically at resolution and under projection.
 */
@SerialName("IsFirstEndStepOfTurn")
@Serializable
data object IsFirstEndStepOfTurn : Condition {
    override val description: String = "if it's the first end step of the turn"
}

/**
 * Condition: "during extra turns" / "if this turn is an extra turn" (CR 500.7).
 *
 * True for the whole of a turn that began as an extra turn — one created by
 * [com.wingedsheep.sdk.scripting.effects.TakeExtraTurnEffect] — and false during every natural
 * turn. Gate a [com.wingedsheep.sdk.scripting.CantAttack] on it for "this creature can't attack
 * during extra turns" (Medomai the Ageless). The turn-scoped counterpart of the game-long
 * [com.wingedsheep.sdk.scripting.values.DynamicAmount.ExtraTurnsBegunThisGame] count; neither
 * [IsYourTurn] nor a tracker amount can tell an extra turn from a natural one.
 *
 * Board-derived (reads the game's "this turn is an extra turn" flag, set as the extra turn begins
 * and cleared at the next turn boundary), so it evaluates identically at resolution and under
 * projection.
 */
@SerialName("IsExtraTurn")
@Serializable
data object IsExtraTurn : Condition {
    override val description: String = "during extra turns"
}

/**
 * Condition: "If it's the first upkeep step of the turn."
 *
 * True while the game is in an upkeep step and no upkeep step has ended yet this turn — so an extra
 * upkeep step added after this step ([com.wingedsheep.sdk.scripting.effects.AddAdditionalUpkeepStepsEffect]
 * with `afterThisStep`) or after a later phase (Obeka) is not the first. The trigger qualifier for
 * "at the beginning of [a player's] first upkeep each turn" (Paradox Haze, as an `interveningIf`),
 * which keeps the extra upkeep step it adds from adding another. The upkeep analog of
 * [IsFirstEndStepOfTurn].
 *
 * Board-derived (reads `state.step` and the active player's "an upkeep step ended this turn"
 * marker), so it evaluates identically at resolution and under projection.
 */
@SerialName("IsFirstUpkeepStepOfTurn")
@Serializable
data object IsFirstUpkeepStepOfTurn : Condition {
    override val description: String = "if it's the first upkeep step of the turn"
}

// =============================================================================
// Combat Conditions
// =============================================================================

/**
 * Condition: "If it's the first combat phase of the turn."
 *
 * True while the active player is in a combat phase and no combat phase has ended yet this turn — an
 * extra combat phase inserted by [com.wingedsheep.sdk.scripting.effects.AddCombatPhaseEffect] before
 * the natural one is the turn's first, and the natural one after it is not. This is the intervening-if / loop
 * guard for "after this phase, there is an additional combat phase" riders (Balthier and Fran, Éomer,
 * Genji Glove, Raph & Leo): the rider only adds an extra combat phase during the first one, so the
 * additional combat phase it spawns doesn't spawn another. The combat analog of
 * [IsFirstEndStepOfTurn].
 *
 * Board-derived (reads `state.phase` and the active player's "a combat phase ended this turn" marker),
 * so it evaluates identically at resolution and under projection.
 */
@SerialName("IsFirstCombatPhaseOfTurn")
@Serializable
data object IsFirstCombatPhaseOfTurn : Condition {
    override val description: String = "if it's the first combat phase of the turn"
}

/**
 * Condition: "before attackers are declared" / "before blockers are declared" this turn — the game
 * hasn't yet reached [step] of the turn's *first* combat phase (Master Warcraft's and Rapid Fire's
 * rulings: with several combat phases, the spell can only be cast before that step of the first
 * one). True from the start of the turn up to [step] of the first combat; false from that step on,
 * through every later phase of the turn. An extra combat inserted before the natural one (CR 500.8)
 * is the first combat. [step] is a combat step after the beginning of combat step.
 */
@SerialName("BeforeFirstCombatStepThisTurn")
@Serializable
data class BeforeFirstCombatStepThisTurn(val step: Step) : Condition {
    init {
        require(step.phase == Phase.COMBAT && step != Step.BEGIN_COMBAT) {
            "BeforeFirstCombatStepThisTurn needs a combat step after beginning of combat, got $step"
        }
    }

    override val description: String = when (step) {
        Step.DECLARE_ATTACKERS -> "before attackers are declared"
        Step.DECLARE_BLOCKERS -> "before blockers are declared"
        else -> "before the ${step.displayName.lowercase()}"
    }
}

/**
 * Condition: "after combat" this turn — a combat phase has ended this turn and the game is not
 * currently in a combat phase. False during every step of a combat phase (its end of combat step
 * included, which is still combat) and in a turn whose combat phase hasn't happened or was skipped;
 * true in the postcombat main phase and end phase, and in a main phase between two combat phases.
 * The mirror of [BeforeFirstCombatStepThisTurn]: Glyph of Reincarnation's "Cast this spell only
 * after combat."
 *
 * Board-derived (reads `state.phase` and the active player's "a combat phase ended this turn" marker).
 */
@SerialName("AfterCombatThisTurn")
@Serializable
data object AfterCombatThisTurn : Condition {
    override val description: String = "after combat"
}

/**
 * Condition: "If you've been attacked this step"
 * Used for cards like Defiant Stand and Harsh Justice that can only be cast
 * during the declare attackers step if you've been attacked.
 */
@SerialName("YouWereAttackedThisStep")
@Serializable
data object YouWereAttackedThisStep : Condition {
    override val description: String = "if you've been attacked this step"
}

/**
 * Condition: one or more of the creatures a "whenever [player] attack(s) with …" trigger counted
 * were declared attacking [player] — "they draw a card if none of those creatures attacked you"
 * is `Not(TriggeringAttackersAttackedPlayer(Player.You))` (Firemane Commando).
 *
 * Only a player chosen directly as the defender counts (CR 508.1b): attacking a planeswalker that
 * player controls or a battle they protect doesn't attack them (the card's ruling). Whom each
 * attacker was declared attacking is frozen with the trigger as it fires, so removing an attacker
 * from combat or the battlefield in response changes nothing (ruling: "once the ability triggers,
 * it doesn't matter what happens to the attacking creatures"). Resolution-only: outside a
 * `Triggers.<player>.attacks(…)` firing there are no such creatures and it is false.
 *
 * Closest neighbours: [SourceAttackedPlayer] asks it of the source creature across the
 * whole turn (a second combat would blur which declaration this trigger saw), and
 * [YouWereAttackedThisStep] asks it of every attacker in the step, live.
 */
@SerialName("TriggeringAttackersAttackedPlayer")
@Serializable
data class TriggeringAttackersAttackedPlayer(
    val player: Player = Player.You
) : Condition {
    override val description: String = "if any of those creatures attacked ${player.description}"
}

/**
 * Condition: "If [player] attacked with [atLeast] or more creatures matching [filter] this turn".
 * Counts every creature [player] declared as an attacker this turn that matched the filter **as it
 * was declared** (its projected characteristics at declaration, CR 508.1): a Rogue that attacked
 * still counts after it dies, its token ceases to exist, or it stops being a Rogue, and a creature
 * that became one only after attacking doesn't (Robber of the Rich, Deepway Navigator rulings).
 *
 * The `Conditions.YouAttackedWithCreaturesThisTurn(...)` DSL helper passes [Player.You],
 * which the engine resolves to the source's controller in both resolution and static-ability
 * (projection) contexts.
 *
 * [Player.Each] / [Player.Any] make it the **player-agnostic** count — the union of every player's
 * attack record, i.e. "three or more creatures attacked this turn" whoever declared them
 * (`Conditions.CreaturesAttackedThisTurn`, Case of the Gateway Express). A creature is counted once
 * however many scopes name it, and the filter's own "you control" clauses stay relative to the
 * ability's controller rather than to whichever record is being scanned.
 *
 * Used for cards like Deepway Navigator: "as long as you attacked with three or more
 * Merfolk this turn".
 */
@SerialName("PlayerAttackedWithCreaturesThisTurn")
@Serializable
data class PlayerAttackedWithCreaturesThisTurn(
    val player: Player = Player.You,
    val filter: GameObjectFilter,
    val atLeast: Int
) : Condition {
    override val description: String =
        if (player is Player.Each || player is Player.Any) {
            // Player-agnostic reading: the printed text names no player at all.
            "if $atLeast or more ${DynamicAmount.pluralize(filter.description)} attacked this turn"
        } else {
            "if ${player.description} attacked with $atLeast or more " +
                "${DynamicAmount.pluralize(filter.description)} this turn"
        }
    override fun applyTextReplacement(replacer: TextReplacer): Condition {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Condition: "If [attacker] attacked [defender] this turn" — the attacker declared one or
 * more creatures attacking that player directly. Attacking a planeswalker or battle does
 * not attack its controller or protector. Reads the attacker's per-turn attacked-player record.
 *
 * Negate via `Conditions.Not(...)` for "didn't attack you that turn" (Faramir, Prince of Ithilien).
 *
 * @property orTheirPlaneswalker "… attacked [defender] or a planeswalker they control this turn"
 *   (Sandswirl Wanderglyph): an attack on a planeswalker counts for whoever controlled it then.
 */
@SerialName("PlayerAttackedPlayer")
@Serializable
data class PlayerAttackedPlayer(
    val attacker: Player,
    val defender: Player = Player.You,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val lastOwnTurn: Boolean = false,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val attackerFilter: GameObjectFilter? = null,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val orTheirPlaneswalker: Boolean = false,
) : Condition {
    init {
        require(!orTheirPlaneswalker || (!lastOwnTurn && attackerFilter == null)) {
            "Attacks on planeswalkers are recorded for this turn only, and without the creatures that made them"
        }
    }

    override val description: String =
        "if ${attacker.description} attacked ${defender.description} " +
            (if (orTheirPlaneswalker) "or a planeswalker they control " else "") +
            (attackerFilter?.let { "with ${it.description} " } ?: "") +
            if (lastOwnTurn) "during their last turn" else "this turn"

    override fun applyTextReplacement(replacer: TextReplacer): Condition {
        val newFilter = attackerFilter?.applyTextReplacement(replacer)
        return if (newFilter === attackerFilter) this else copy(attackerFilter = newFilter)
    }
}

/**
 * Condition: "If [player] has cast [atLeast] or more spells matching [filter] this turn".
 * Counts [player]'s `CastSpellRecord`s captured at cast time, so every spell
 * cast counts even if it was countered, fizzled, or is still on the stack.
 *
 * The `Conditions.YouCastSpellsThisTurn(...)` DSL helper passes [Player.You], which the
 * engine resolves to the source's controller in both resolution and static-ability
 * (projection) contexts.
 *
 * Used for cards like Brightspear Zealot ("as long as you've cast two or more
 * spells this turn") and Illvoi Infiltrator ("if you've cast two or more spells
 * this turn"). Pass `GameObjectFilter.Any` for the unfiltered "any spell" form.
 *
 * [fromZone] optionally restricts the count to spells cast from that zone. With
 * `fromZone = Zone.HAND` this expresses "you('ve) cast a spell from your hand this turn"
 * (negate it for the Prairie Dog cycle's "you haven't cast a spell from your hand this turn").
 * The zone qualifier is matched independently of [filter], so a face-down (morph) spell cast
 * from hand still counts even though its characteristics are unknown (CR 708.2).
 */
@SerialName("PlayerCastSpellsThisTurn")
@Serializable
data class PlayerCastSpellsThisTurn(
    val player: Player = Player.You,
    val filter: GameObjectFilter = GameObjectFilter.Any,
    val atLeast: Int,
    val fromZone: Zone? = null,
    /**
     * When set, counts only spells cast from a zone **other than** this one — "cast a spell this
     * turn from anywhere other than your hand" (Spider-Man 2099) is `fromZoneOtherThan = Zone.HAND`.
     * Mutually exclusive with [fromZone] (which requires that specific zone).
     */
    val fromZoneOtherThan: Zone? = null
) : Condition {
    init {
        require(fromZone == null || fromZoneOtherThan == null) {
            "PlayerCastSpellsThisTurn: fromZone and fromZoneOtherThan are mutually exclusive"
        }
    }
    override val description: String = buildString {
        append("if ${player.description} cast $atLeast or more ")
        if (filter != GameObjectFilter.Any) append("${DynamicAmount.pluralize(filter.description)} ")
        append("spells")
        if (fromZone != null) append(" from ${fromZone.name.lowercase()}")
        if (fromZoneOtherThan != null) append(" from anywhere other than ${fromZoneOtherThan.name.lowercase()}")
        append(" this turn")
    }
    override fun applyTextReplacement(replacer: TextReplacer): Condition {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Condition: "as long as [player] has drawn [atLeast] or more cards this turn".
 *
 * Backed by the per-player `CardsDrawnThisTurnComponent` (reset for all players at the start of
 * each turn), so it counts every draw this turn regardless of how it happened. Used by Gwaihir the
 * Windlord ("This spell costs {2} less to cast as long as you've drawn two or more cards this
 * turn"). Works in both resolution and cost-reduction (projection) contexts. The
 * `Conditions.YouDrewCardsThisTurn` DSL helper passes [Player.You].
 */
@SerialName("PlayerDrewCardsThisTurn")
@Serializable
data class PlayerDrewCardsThisTurn(
    val player: Player = Player.You,
    val atLeast: Int = 1
) : Condition {
    override val description: String =
        "if ${player.description} drew $atLeast or more cards this turn"
}

/**
 * Condition: "as long as [player] has activated [atLeast] or more exhaust abilities this turn"
 * (CR 702.177).
 *
 * Backed by the per-player `ExhaustAbilitiesActivatedThisTurnComponent`, incremented as each exhaust
 * ability is activated and cleared with the other per-turn trackers at cleanup. Elvish Refueler
 * wants the *negation* — "as long as you haven't activated an exhaust ability this turn" — so it
 * wraps this in `Conditions.Not`; the `Conditions.YouActivatedExhaustAbilitiesThisTurn` /
 * `Conditions.YouHaventActivatedAnExhaustAbilityThisTurn` DSL helpers pass [Player.You].
 */
@SerialName("PlayerActivatedExhaustAbilitiesThisTurn")
@Serializable
data class PlayerActivatedExhaustAbilitiesThisTurn(
    val player: Player = Player.You,
    val atLeast: Int = 1
) : Condition {
    override val description: String =
        "if ${player.description} activated $atLeast or more exhaust abilities this turn"
}

/**
 * Condition: "If [player] has committed a crime this turn" (CR Outlaws of Thunder Junction —
 * a player commits a crime as they cast a spell, activate an ability, or put a triggered ability
 * on the stack that targets one or more opponents, permanents/spells/abilities an opponent controls,
 * and/or cards in an opponent's graveyard).
 *
 * Pure turn-scoped tracker: once a crime is committed it stays true for the rest of the turn, even
 * if the crime-committing spell/ability is countered or leaves the stack. Crime detection lives in
 * the engine (`CrimeDetector` at the `CommitCrimeEvent` emit sites); this condition only reads the
 * recorded set. The `Conditions.YouCommittedCrimeThisTurn` DSL helper passes [Player.You], resolved
 * to the source's controller in both resolution and projection (cost-reduction) contexts.
 *
 * Used for cards like Seize the Secrets ("This spell costs {1} less to cast if you've committed a
 * crime this turn").
 */
@SerialName("PlayerCommittedCrimeThisTurn")
@Serializable
data class PlayerCommittedCrimeThisTurn(
    val player: Player = Player.You
) : Condition {
    override val description: String = "if ${player.description} committed a crime this turn"
}

/**
 * Condition: "if [player] has played a land this turn" (CR 305.1 special land-play action), reading
 * the per-player `LandsPlayedThisTurnComponent` provenance recorded by `PlayLandHandler`. Mirrors
 * [PlayerCastSpellsThisTurn]'s zone qualifiers:
 * - no qualifier — any land played this turn;
 * - [fromZone] — a land played from that specific zone;
 * - [fromZoneOtherThan] — a land played from a zone other than that one (`Zone.HAND` is the land half
 *   of Spider-Man 2099's end-step intervening-if, "played a land … from anywhere other than your hand").
 *
 * [fromZone] and [fromZoneOtherThan] are mutually exclusive.
 */
@SerialName("PlayerPlayedLandThisTurn")
@Serializable
data class PlayerPlayedLandThisTurn(
    val player: Player = Player.You,
    val fromZone: Zone? = null,
    val fromZoneOtherThan: Zone? = null
) : Condition {
    init {
        require(fromZone == null || fromZoneOtherThan == null) {
            "PlayerPlayedLandThisTurn: fromZone and fromZoneOtherThan are mutually exclusive"
        }
    }
    override val description: String = buildString {
        append("if ${player.description} played a land")
        if (fromZone != null) append(" from ${fromZone.name.lowercase()}")
        if (fromZoneOtherThan != null) append(" from anywhere other than ${fromZoneOtherThan.name.lowercase()}")
        append(" this turn")
    }
}

/**
 * Condition: "as long as [player] has put one or more [counterType] counters on a creature this
 * turn" — Sigardian Paladin's trample-and-lifelink gate.
 *
 * ### Why this is not `TurnTracker.COUNTERS_PUT_ON_CREATURE`
 *
 * That tracker is the kind-agnostic reading, "if you put a counter on a creature this turn"
 * (Lasting Tarfire), and a `TurnTracker` constant has nowhere to carry a kind. This condition reads
 * the *same* per-player record — so the two can never disagree about whether a placement happened —
 * and narrows it to one spelling. `null` [counterType] is exactly the wide reading, which keeps a
 * single evaluator branch answering both.
 *
 * ### Why it is not the per-permanent predicate either
 *
 * `StatePredicate.ReceivedCounterThisTurn` answers "you've put one or more +1/+1 counters on **~**
 * this turn" (Beast, Erudite Aerialist; Kid Loki) — one named permanent. Sigardian Paladin says "on
 * **a** creature": any creature, including one that has since left the battlefield, lost the
 * counters, or stopped being a creature (its first ruling says all three still count). Only a
 * player-scoped record of the turn's history can answer that; a board scan cannot.
 */
@SerialName("PutCounterKindOnCreatureThisTurn")
@Serializable
data class PutCounterKindOnCreatureThisTurn(
    val counterType: CounterType? = null,
    val player: Player = Player.You
) : Condition {
    override val description: String =
        "if ${player.description} put one or more ${counterType?.let { "${it.printed} " } ?: ""}counters on a " +
            "creature this turn"
}

/**
 * Condition: "if a [counterType] counter was put on a permanent under [player]'s control this turn"
 * — Fairgrounds Trumpeter's end-step gate.
 *
 * ### Why this is not `PutCounterKindOnCreatureThisTurn`
 *
 * That condition is keyed on the player who *put* the counter and only counts creatures ("you've
 * put one or more +1/+1 counters on a creature"). This one is keyed on the *recipient's controller*
 * and counts any permanent: an opponent's Wither creature putting -1/-1 counters on your land-creature,
 * or your own Proliferate on your artifact, both count here, and a counter you put on an opponent's
 * creature does not. The two axes are orthogonal, so neither can be spelled as a parameter of the
 * other without one of them answering a question its name doesn't ask.
 *
 * Turn history, not a board scan: the permanent had to be under [player]'s control as the counter
 * was placed, and it doesn't matter whether it still is or still has the counter (the card's
 * ruling). `null` [counterType] is the kind-agnostic reading.
 */
@SerialName("CounterPutOnPermanentYouControlledThisTurn")
@Serializable
data class CounterPutOnPermanentYouControlledThisTurn(
    val counterType: CounterType? = null,
    val player: Player = Player.You
) : Condition {
    override val description: String =
        "if ${counterType?.let { "a ${it.printed} counter" } ?: "a counter"} was put on a permanent " +
            "${player.description} controlled this turn"
}

/**
 * Condition: "if a [counterType] counter was removed from a permanent [player] controlled this turn"
 * — the first half of Churning Reservoir's activation gate.
 *
 * The removal-side mirror of [CounterPutOnPermanentYouControlledThisTurn]: keyed on who controlled
 * the permanent *as the counter left it*, whoever removed it and however (a cost, an effect, a -1/-1
 * and +1/+1 annihilation). Turn history, not a board scan: the permanent may since have left the
 * battlefield or changed control. Counters leaving a player, or a card that isn't a permanent (a
 * suspended card's time counters), don't count. `null` [counterType] is "a counter" of any kind.
 */
@SerialName("CounterRemovedFromPermanentYouControlledThisTurn")
@Serializable
data class CounterRemovedFromPermanentYouControlledThisTurn(
    val counterType: CounterType? = null,
    val player: Player = Player.You
) : Condition {
    override val description: String =
        "if ${counterType?.let { "a ${it.printed} counter" } ?: "a counter"} was removed from a " +
            "permanent ${player.description} controlled this turn"
}

/**
 * Condition: "if a permanent with a [counterType] counter on it was put into a graveyard this turn"
 * — the second half of Churning Reservoir's activation gate.
 *
 * Game-wide: any permanent, any controller, from the battlefield to a graveyard. The counter is read
 * off the permanent's last-known information as it left, so a permanent that died with the counter
 * counts even though the card in the graveyard has none. `null` [counterType] is "with a counter on
 * it" of any kind.
 */
@SerialName("PermanentWithCounterPutIntoGraveyardThisTurn")
@Serializable
data class PermanentWithCounterPutIntoGraveyardThisTurn(
    val counterType: CounterType? = null
) : Condition {
    override val description: String =
        "if a permanent with ${counterType?.let { "a ${it.printed} counter" } ?: "a counter"} on it " +
            "was put into a graveyard this turn"
}

/**
 * Condition: "if this is the first spell you've cast this turn that mana from a Treasure
 * was spent to cast." Used by Rain of Riches.
 *
 * The triggering spell itself must have been paid for with treasure mana, and it must be
 * the only such spell in the controller's `CastSpellRecord` history for the turn.
 */
@SerialName("IsFirstSpellPaidWithTreasureManaCastThisTurn")
@Serializable
data object IsFirstSpellPaidWithTreasureManaCastThisTurn : Condition {
    override val description: String =
        "if it's the first spell you've cast this turn that mana from a Treasure was spent to cast"
}

/**
 * Condition: "If a permanent of [cardType] entered the battlefield under [player]'s control this turn."
 *
 * Pure event tracker — the permanent does not need to still be on the battlefield, still be of
 * that type, or still be under that player's control when the condition is evaluated. Once the
 * type was recorded at entry, it remains true for the rest of the turn.
 *
 * Used for Mechan Shieldmate (EOE): "As long as an artifact entered the battlefield under your
 * control this turn, this creature can attack as though it didn't have defender."
 */
@SerialName("PermanentTypeEnteredBattlefieldThisTurn")
@Serializable
data class PermanentTypeEnteredBattlefieldThisTurn(
    val cardType: CardType,
    val player: Player = Player.You
) : Condition {
    override val description: String =
        "if ${anA(cardType.displayName)} entered the battlefield under ${player.possessive} control this turn"

    private fun anA(word: String): String =
        if (word.firstOrNull()?.lowercaseChar() in setOf('a', 'e', 'i', 'o', 'u')) "an $word" else "a $word"
}

/**
 * Condition: "If a permanent [of cardType] was put into [player]'s [toZone] from the battlefield this
 * turn" — "if an enchantment was put into your graveyard from the battlefield this turn", "if a
 * permanent was returned to your hand from the battlefield this turn".
 *
 * Turn history keyed on the card's owner — "your graveyard" and "your hand" are the owner's (a card only
 * ever goes to its owner's graveyard or hand, CR 400.3) — and read off the permanent's last-known type line as it left (last-known information),
 * so an enchantment creature counts as an enchantment and a token counts too: it reaches the zone
 * before it ceases to exist (CR 111.7). The card need not still be in that zone when the condition is
 * checked. [cardType] `null` means any permanent.
 *
 * [toZone] is one of the owned destination zones the engine records — [Zone.GRAVEYARD] or [Zone.HAND].
 * Closest neighbours: [PermanentLeftBattlefieldThisTurn] is keyed on the *controller* and ignores the
 * destination; `CreatureDiedThisTurnMatching` is creature-only and graveyard-only.
 *
 * Used for Kami of Transience (NEO) and Miles O'Brien, Transporter Ops (TRK).
 */
@SerialName("PermanentPutIntoZoneFromBattlefieldThisTurn")
@Serializable
data class PermanentPutIntoZoneFromBattlefieldThisTurn(
    val toZone: Zone = Zone.GRAVEYARD,
    val cardType: CardType? = null,
    val player: Player = Player.You,
    /**
     * True for "a land [player] **controlled** was put into **a** graveyard": counts by who last
     * controlled the permanent instead of whose graveyard it reached (The Lady of Otaria).
     */
    val byController: Boolean = false
) : Condition {
    init {
        require(!byController || toZone == Zone.GRAVEYARD) { "byController is tracked for GRAVEYARD only" }
        require(toZone == Zone.GRAVEYARD || toZone == Zone.HAND) {
            "PermanentPutIntoZoneFromBattlefieldThisTurn tracks GRAVEYARD and HAND only, not $toZone"
        }
    }

    override val description: String
        get() {
            val what = cardType?.let { anA(it.displayName) } ?: "a permanent"
            if (byController) return "if $what ${player.description} controlled was put into a graveyard from the battlefield this turn"
            val verb = if (toZone == Zone.HAND) "returned to" else "put into"
            return "if $what was $verb ${player.possessive} ${toZone.noun} from the battlefield this turn"
        }

    private fun anA(word: String): String =
        if (word.firstOrNull()?.lowercaseChar() in setOf('a', 'e', 'i', 'o', 'u')) "an $word" else "a $word"
}

// =============================================================================
// Void (Edge of Eternities ability word)
// =============================================================================

/**
 * Condition: "if a nonland permanent left the battlefield this turn or
 * a spell was warped this turn".
 *
 * Backs the Void ability word from Edge of Eternities. The condition is global — it
 * is satisfied by any player's nonland permanent leaving the battlefield (tokens
 * count, lands do not) or any spell that was cast for its warp cost this turn,
 * even if that spell was countered.
 */
@SerialName("Void")
@Serializable
data object VoidCondition : Condition {
    override val description: String =
        "if a nonland permanent left the battlefield this turn or a spell was warped this turn"
}

// =============================================================================
// Day and Night (CR 731)
// =============================================================================

/**
 * Condition: "if it's day" (CR 731). Satisfied only while the game's day/night designation is day —
 * *not* while it's neither day nor night (CR 731.1: the game starts with neither designation, and a
 * "neither" game is not day). Read straight off `GameState.dayNight` by the engine's
 * `ConditionEvaluator`. Backs "… if it's day" riders (e.g. Wolf Strike's mirror is the [IsNight]
 * form). Use [com.wingedsheep.sdk.dsl.Conditions.IsDay].
 */
@SerialName("IsDay")
@Serializable
data object IsDay : Condition {
    override val description: String = "if it's day"
}

/**
 * Condition: "if it's night" (CR 731) — the mirror of [IsDay]. Satisfied only while the game's
 * designation is night, never while it's neither. Backs Wolf Strike's "… if it's night". Use
 * [com.wingedsheep.sdk.dsl.Conditions.IsNight].
 */
@SerialName("IsNight")
@Serializable
data object IsNight : Condition {
    override val description: String = "if it's night"
}

// =============================================================================
// Stack Conditions
// =============================================================================

/**
 * Condition: "If an opponent has cast a spell (it's on the stack)"
 * Used for Portal counterspells like Mystic Denial that can only be cast
 * in response to an opponent's spell.
 */
@SerialName("OpponentSpellOnStack")
@Serializable
data object OpponentSpellOnStack : Condition {
    override val description: String = "if an opponent has cast a spell"
}

// =============================================================================
// Death Conditions
// =============================================================================

/**
 * Intervening-if condition (Rule 603.4): "if a creature died this turn".
 * True when the controlling player's CreaturesDiedThisTurnComponent has count > 0.
 * Evaluated both at trigger time and at resolution per Rule 603.4.
 */
@SerialName("CreatureDiedThisTurn")
@Serializable
data object CreatureDiedThisTurnCondition : Condition {
    override val description: String = "if a creature died this turn"
}

/**
 * Intervening-if condition (Rule 603.4): "if a creature died under your control this turn".
 * True when the source's controller's CreaturesDiedThisTurnComponent has count > 0.
 * Unlike [CreatureDiedThisTurnCondition] (which counts creatures dying under any player's
 * control), this is scoped to the source's controller. Used by Barrensteppe Siege (Mardu).
 */
@SerialName("ControlledCreatureDiedThisTurn")
@Serializable
data object ControlledCreatureDiedThisTurnCondition : Condition {
    override val description: String = "if a creature died under your control this turn"
}

/**
 * Condition: "if a [filter] creature died this turn" — the filtered sibling of
 * [CreatureDiedThisTurnCondition], satisfied when **one** creature that died this turn matches
 * [filter]. Each death is matched against the creature **as it last existed on the battlefield**
 * (CR 603.10 / last-known information) — its projected name, type line, subtypes, colors, P/T,
 * keywords, counters and token status — not its current graveyard state, so a Zombie that loses
 * its types after death still counts as a Zombie death. A face-down creature died with no name
 * (CR 708.2a): it matches no `named` test and passes every `notNamed` one. Predicates a
 * last-known snapshot can't answer (a chosen name, a stored collection) never match.
 *
 * Negated filters read "some dead creature lacked it": a turn in which only Zombies died does not
 * satisfy the non-Zombie form, while a Zombie and a Human both dying satisfies both the Zombie and
 * the non-Zombie form.
 *
 * Backed by the per-player [com.wingedsheep.engine.state.components.player.CreatureDeathsThisTurnComponent]
 * (one last-known snapshot per death), cleared at end of turn. Facades:
 * `Conditions.SubtypeCreatureDiedThisTurn` / `NonSubtypeCreatureDiedThisTurn` /
 * `CreatureNotNamedDiedThisTurn`.
 *
 *  - Undead Sprinter (DSK): `Creature.notSubtype(ZOMBIE)` — "if a non-Zombie creature died this turn".
 *  - Ebondeath, Dracolich (AFR): `Creature.notNamed("Ebondeath, Dracolich")`.
 *  - Cult Conscript (DMU): `player = Player.You` — "a non-Skeleton creature died under your control
 *    this turn". Each death is recorded under its last-known controller, so the scoped form reads
 *    only that player's records and a single death must satisfy both the filter and the
 *    controller scope (unlike `ControlledCreatureDiedThisTurn` AND a global filtered test, which two
 *    different deaths could satisfy between them).
 *
 * @property filter What the dead creature must have been.
 * @property player Whose deaths count — [Player.Each] (default, global) or a single player resolved
 *   relative to the source ([Player.You] = died under the source controller's control).
 */
@SerialName("CreatureDiedThisTurnMatching")
@Serializable
data class CreatureDiedThisTurnMatching(
    val filter: GameObjectFilter,
    val player: Player = Player.Each
) : Condition {
    override val description: String = buildString {
        append("if ${filter.indefiniteArticle} ${filter.description} died")
        if (player != Player.Each) append(" under ${player.possessive} control")
        append(" this turn")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Condition {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Condition: "if a [filter] permanent under [player]'s control was destroyed this turn by a spell or
 * ability [destroyedBy] controlled" — Cobra Trap's "if a noncreature permanent under your control
 * was destroyed this turn by a spell or ability an opponent controlled".
 *
 * Destroyed means moved from the battlefield to the graveyard by a destroy instruction (CR 701.8a)
 * of a spell or ability. Not a sacrifice, not a destruction a replacement sent elsewhere (exiled
 * instead), and not state-based destruction such as lethal damage, which no spell or ability
 * performs. Each destruction is recorded under the permanent's last-known controller with the
 * player who controlled the destroying spell or ability, and matched against the permanent as it
 * last existed on the battlefield — tokens count.
 *
 * Closest neighbours: [CreatureDiedThisTurnMatching] matches every creature death, whatever caused
 * it, and is creature-only; [PermanentPutIntoZoneFromBattlefieldThisTurn] matches by card type and
 * destination but not cause. Neither records who destroyed the permanent.
 *
 * @property filter What the destroyed permanent must have been.
 * @property player Whose permanents count — resolved relative to the source's controller
 *   ([Player.You] = under your control; [Player.Each] for any player's).
 * @property destroyedBy Who must have controlled the destroying spell or ability, resolved relative
 *   to the source's controller: [Player.EachOpponent] for "an opponent", [Player.Each] for anyone.
 */
@SerialName("PermanentDestroyedThisTurn")
@Serializable
data class PermanentDestroyedThisTurn(
    val filter: GameObjectFilter = GameObjectFilter.Permanent,
    val player: Player = Player.You,
    val destroyedBy: Player = Player.Each
) : Condition {
    override val description: String = buildString {
        append("if ${filter.indefiniteArticle} ${filter.description}")
        if (player != Player.Each) append(" under ${player.possessive} control")
        append(" was destroyed this turn")
        when (destroyedBy) {
            Player.Each, Player.Any -> append(" by a spell or ability")
            Player.EachOpponent, Player.AnOpponent -> append(" by a spell or ability an opponent controlled")
            else -> append(" by a spell or ability ${destroyedBy.description} controlled")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Condition {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Condition: "if a [filter] spell [player] cast this turn was countered by a spell or ability
 * [counteredBy] controlled" — Summoning Trap's "if a creature spell you cast this turn was countered
 * by a spell or ability an opponent controlled".
 *
 * Countered means a spell or ability's counter instruction removed the spell from the stack (CR
 * 701.6a) — to the graveyard, a hand, a library or exile alike. A counter a replacement turned into
 * something else (Guile exiling the spell instead) isn't a counter, and a spell that doesn't resolve
 * because its targets became illegal (CR 608.2b) was never countered. Each counter is recorded
 * under the spell's caster with the player who controlled the countering spell or ability, and
 * matched against the spell as it last existed on the stack.
 *
 * Closest neighbours: [PermanentDestroyedThisTurn] records destructions of permanents, not counters
 * of spells; the spell-cast trackers count casts but never what became of them. Neither carries a
 * counter or who performed it.
 *
 * @property filter What the countered spell must have been ([GameObjectFilter.Creature] for "a
 *   creature spell").
 * @property player Whose spells count — the caster, resolved relative to the source's controller.
 * @property counteredBy Who must have controlled the countering spell or ability, resolved relative
 *   to the source's controller: [Player.EachOpponent] for "an opponent", [Player.Each] for anyone.
 */
@SerialName("SpellCounteredThisTurn")
@Serializable
data class SpellCounteredThisTurn(
    val filter: GameObjectFilter = GameObjectFilter.Any,
    val player: Player = Player.You,
    val counteredBy: Player = Player.Each
) : Condition {
    override val description: String = buildString {
        if (filter == GameObjectFilter.Any) append("if a spell")
        else append("if ${filter.indefiniteArticle} ${filter.description} spell")
        if (player != Player.Each && player != Player.Any) append(" ${player.description} cast")
        append(" this turn was countered")
        when (counteredBy) {
            Player.Each, Player.Any -> append(" by a spell or ability")
            Player.EachOpponent, Player.AnOpponent -> append(" by a spell or ability an opponent controlled")
            else -> append(" by a spell or ability ${counteredBy.description} controlled")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Condition {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Intervening-if condition: "if a permanent [player] controlled left the battlefield this turn".
 *
 * True when [player]'s `PermanentLeftBattlefieldThisTurnComponent` has count > 0. Counts
 * permanents of every type (creatures, lands, artifacts, enchantments, planeswalkers) and
 * includes tokens — anything that went battlefield → anywhere else this turn. Credited to
 * the *last-known controller* at the moment of departure, so a Threaten-style steal then
 * sacrifice counts for the thief.
 *
 * Broader than [CreatureDiedThisTurnCondition] (creatures only, dying only — not e.g. a
 * blink) and per-player rather than global. Distinct from the Void global
 * `nonlandPermanentLeftBattlefieldThisTurn` tracker: this *includes* lands and is scoped
 * to a single player.
 *
 * The `Conditions.YouHadPermanentLeaveBattlefieldThisTurn` DSL constant passes [Player.You],
 * which the engine resolves to the source's controller in both resolution and static-ability
 * contexts. Used by Shortcut to Mushrooms (LTR): "At the beginning of your end step, if a
 * permanent you controlled left the battlefield this turn, put a +1/+1 counter on target
 * creature you control."
 */
@SerialName("PermanentLeftBattlefieldThisTurn")
@Serializable
data class PermanentLeftBattlefieldThisTurn(
    val player: Player = Player.You
) : Condition {
    override val description: String =
        "if a permanent ${player.description} controlled left the battlefield this turn"
}

// =============================================================================
// Plot (CR 718, Outlaws of Thunder Junction)
// =============================================================================

/**
 * Gate condition for the cast-from-exile permission granted by plot.
 *
 * True when the source card carries a `PlottedComponent` whose `turnPlotted` is
 * strictly less than the current `state.turnNumber` — i.e. the plotted card was
 * plotted on a prior turn. Used as the `MayPlayPermission.condition` so plotted
 * cards cannot be cast on the same turn they were plotted (CR 718.2).
 */
@SerialName("SourcePlottedOnPriorTurn")
@Serializable
data object SourcePlottedOnPriorTurn : Condition {
    override val description: String = "if this card was plotted on a prior turn"
}

/**
 * Gate condition for the cast-from-exile permission granted by foretell (CR 702.143).
 *
 * True when the source card carries a `ForetoldComponent` whose `turnForetold` is
 * strictly less than the current `state.turnNumber` — i.e. the foretold card was
 * foretold on a prior turn. Used as the `MayPlayPermission.condition` so foretold
 * cards cannot be cast on the same turn they were foretold (CR 702.143a: "after the
 * current turn has ended").
 */
@SerialName("SourceForetoldOnPriorTurn")
@Serializable
data object SourceForetoldOnPriorTurn : Condition {
    override val description: String = "if this card was foretold on a prior turn"
}

/**
 * Gate condition for the Mayhem keyword's cast-from-graveyard permission (CR 702.187b).
 *
 * True when the source card's entity id is recorded in its controller's
 * `CardsDiscardedThisTurnComponent` — i.e. "you discarded this card this turn". Entity ids are
 * stable across the hand→graveyard move, so the id recorded at discard equals the id of the object
 * now sitting in the graveyard. Used as the Mayhem gate in both the legal-action enumerator and the
 * cast-permission check.
 */
@SerialName("YouDiscardedThisCardThisTurn")
@Serializable
data object YouDiscardedThisCardThisTurn : Condition {
    override val description: String = "if you discarded this card this turn"
}

// =============================================================================
// City's Blessing (Ixalan, CR 702.131 / 700.5)
// =============================================================================

/**
 * Intervening-if / static condition: "if [player] has the city's blessing".
 *
 * The city's blessing is a permanent player designation (once gained, never lost
 * for the rest of the game per CR 702.131c). Granted by Ascend abilities when the
 * controller controls ten or more permanents on resolution.
 *
 * The `Conditions.YouHaveCitysBlessing` DSL constant passes [Player.You], which the
 * engine resolves to the source's controller in both resolution and static-ability
 * (projection) contexts. Used by spell triggers/effects and by [ConditionalStaticAbility]
 * (e.g. Tendershoot Dryad's "Saprolings you control get +2/+2 as long as you have
 * the city's blessing").
 */
@SerialName("PlayerHasCitysBlessing")
@Serializable
data class PlayerHasCitysBlessing(val player: Player = Player.You) : Condition {
    override val description: String = "if ${player.description} ${if (player.description.equals("you", ignoreCase = true)) "have" else "has"} the city's blessing"
}

// =============================================================================
// Single-holder designations — the monarch (CR 725) and the initiative (CR 726)
// =============================================================================

/**
 * Intervening-if / static condition: "if [player] has [designation]" — "if you're the monarch",
 * "if you have the initiative".
 *
 * [Player.You] reads "if you're the monarch" (Palace Jailer's "Monarch" payoffs) / "if you have the
 * initiative" (Feywild Caretaker); [Player.AnOpponent] and [Player.EachOpponent] read "if an opponent
 * is the monarch" (Queen Marchesa) and are *existential* — true when the holder is any opponent of
 * the controller, which is what matters in multiplayer, where the first opponent is not necessarily
 * the one holding it. Any other [Player] resolves to one player and asks whether that player holds it.
 *
 * False while nobody holds [designation] (CR 725.1 / 726.1 — there is none until an effect hands it
 * out, and CR 725.4 can leave the game without a monarch), so "if you're not the monarch" is
 * `Conditions.Not(Conditions.YouAreTheMonarch)` and is true then.
 *
 * One type over a [PlayerDesignation] axis rather than one per title: the two designations are read
 * the same way, and only the engine's inherent abilities tell them apart.
 */
@SerialName("PlayerHasDesignation")
@Serializable
data class PlayerHasDesignation(
    val player: Player = Player.You,
    val designation: PlayerDesignation,
    /** Freeze the holder at the beginning of this turn, before anyone can take the title. */
    val atTurnStart: Boolean = false,
) : Condition {
    override val description: String = if (atTurnStart) {
        val title = if (designation == PlayerDesignation.MONARCH) "the monarch" else "the initiative"
        "if ${player.description} held $title as the turn began"
    } else when (designation) {
        PlayerDesignation.MONARCH -> when (player) {
            Player.You -> "if you're the monarch"
            Player.AnOpponent, Player.EachOpponent -> "if an opponent is the monarch"
            else -> "if ${player.description} is the monarch"
        }
        PlayerDesignation.INITIATIVE -> when (player) {
            Player.You -> "if you have the initiative"
            Player.AnOpponent, Player.EachOpponent -> "if an opponent has the initiative"
            else -> "if ${player.description} has the initiative"
        }
    }
}

/**
 * Resolution-time condition: "[player] can gain life" — no "can't gain life" effect applies to them.
 * A cost that has a player gain life can't be paid with one who can't (CR 119.7). A replacement
 * ("gains no life instead", `PreventLifeGain.replacesOnly`) doesn't make this false.
 *
 * A plural [player] is existential: [Player.AnOpponent] / [Player.EachOpponent] ask whether at least
 * one opponent can. Always false in static-ability (projection) contexts.
 */
@SerialName("PlayerCanGainLife")
@Serializable
data class PlayerCanGainLife(val player: Player = Player.You) : Condition {
    override val description: String = "if ${player.description} can gain life"
}

// =============================================================================
// Enduring story (The Hobbit, CR 702.195)
// =============================================================================

/**
 * Intervening-if / static condition: "if [player] has an enduring story".
 *
 * Enduring story is a permanent player designation (CR 702.195b) gained from the **storied** keyword
 * once its controller controls three or more permanents that are artifacts, Sagas, and/or legendary,
 * and never lost thereafter. The designation is the sole payoff hook the storied cards read — every
 * one of them is shaped "As long as you have an enduring story, …".
 *
 * The `Conditions.YouHaveEnduringStory` DSL constant passes [Player.You], resolved to the source's
 * controller in both resolution and static-ability (projection) contexts, so it works equally as a
 * [ConditionalStaticAbility] gate (Ori, Keeper of Songs) and as a resolution-time check.
 */
@SerialName("PlayerHasEnduringStory")
@Serializable
data class PlayerHasEnduringStory(val player: Player = Player.You) : Condition {
    override val description: String = "if ${player.description} has an enduring story"
}

/**
 * Intervening-if / resolution condition: "if the Ring has tempted [player] [times] or more times
 * this game" (CR 701.54).
 *
 * Reads the cumulative `temptCount` the engine tracks on the player's The Ring emblem
 * (`TheRingComponent`), which only ever increases as the Ring tempts that player. A player who has
 * never been tempted has no emblem, so the count is treated as 0. The `Conditions.RingHasTemptedYouAtLeast`
 * DSL helper passes [Player.You], resolved to the source's controller. Used by Frodo, Sauron's Bane's
 * granted Rogue ability ("that player loses the game if the Ring has tempted you four or more times
 * this game").
 *
 * @property times The minimum cumulative tempt count required for the condition to hold.
 */
@SerialName("RingHasTemptedPlayerAtLeast")
@Serializable
data class RingHasTemptedPlayerAtLeast(
    val times: Int,
    val player: Player = Player.You
) : Condition {
    override val description: String =
        "if the Ring has tempted ${player.description} $times or more times this game"
}

/**
 * Resolution condition: "if a permanent entered the battlefield face down under [player]'s
 * control this turn".
 *
 * Backed by the per-player `PermanentEnteredFaceDownThisTurnComponent`, incremented in
 * `ZoneTransitionService` whenever a permanent enters the battlefield face down (morph,
 * manifest, disguise, cloak, or any face-down entry) under that player's control, and cleared
 * at the turn boundary. The `Conditions.PermanentEnteredFaceDownThisTurn` DSL helper passes
 * [Player.You], resolved to the source's controller. Used by Oblivious Bookworm.
 */
@SerialName("PermanentEnteredFaceDownThisTurn")
@Serializable
data class PermanentEnteredFaceDownThisTurn(val player: Player = Player.You) : Condition {
    override val description: String =
        "if a permanent entered the battlefield face down under your control this turn"
}

/**
 * Resolution condition: "if [player] turned a permanent face up this turn".
 *
 * Backed by the per-player `TurnedPermanentFaceUpThisTurnComponent`, incremented in the
 * turn-face-up handler whenever that player turns a permanent face up, and cleared at the turn
 * boundary. The `Conditions.YouTurnedPermanentFaceUpThisTurn` DSL helper passes [Player.You],
 * resolved to the source's controller. Used by Oblivious Bookworm.
 */
@SerialName("PlayerTurnedPermanentFaceUpThisTurn")
@Serializable
data class PlayerTurnedPermanentFaceUpThisTurn(val player: Player = Player.You) : Condition {
    override val description: String =
        "if ${player.description} turned a permanent face up this turn"
}


/**
 * Condition: "a player was dealt [amount] or more combat damage this turn" — true when ANY single
 * player (existential, including you) has accumulated at least [amount] combat damage this turn.
 *
 * Backed by the per-player `CombatDamageReceivedThisTurnComponent` running total (incremented at
 * the two combat-damage-to-a-player sites in `CombatDamageManager`, cleared at the turn boundary).
 * Board-derived, so it reads the same at resolution and under projection.
 *
 * Deliberately NOT the summing `DynamicAmount.TurnTracking(Player.Each, …)` path: that adds every
 * player's combat damage together (7 total across two players would falsely satisfy "6 or more"),
 * whereas this asks whether some *one* player crossed the threshold. Used by Sidequest: Play
 * Blitzball's end-of-combat transform ("if a player was dealt 6 or more combat damage this turn").
 */
@SerialName("AnyPlayerDealtCombatDamageThisTurnAtLeast")
@Serializable
data class AnyPlayerDealtCombatDamageThisTurnAtLeast(
    val amount: Int
) : Condition {
    override val description: String = "if a player was dealt $amount or more combat damage this turn"
}
