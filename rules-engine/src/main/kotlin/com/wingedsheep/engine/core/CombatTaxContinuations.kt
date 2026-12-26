package com.wingedsheep.engine.core

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/**
 * Resume after the attacking player selects which mana sources to tap for an attack
 * tax (Propaganda, Ghostly Prison, Windborn Muse, Collective Restraint, etc.).
 *
 * The engine taps non-vigilant attackers, then shows a [SelectManaSourcesDecision]
 * with the auto-pay suggestion pre-selected, mirroring the cast / counter-unless-pays
 * UX. On confirm the resumer taps the selected sources (or runs `ManaSolver.solve` when
 * `autoPay = true`) and commits the attack declaration. An empty manual selection
 * (`autoPay = false` + `selectedSources = []`) is treated as "cancel attack" — a clean
 * rollback of declaration taps that leaves the player in `DECLARE_ATTACKERS`.
 *
 * @property attackingPlayer Player who declared the attack.
 * @property attackers Original [attacker → defender] map from the [DeclareAttackers] action.
 * @property manaCost Total tax to pay, encoded as a generic-mana cost.
 * @property availableSources Mana sources the player chooses from in the prompt.
 * @property autoPaySuggestion Pre-computed entity IDs the solver would tap on auto-pay.
 * @property bands Validated band groupings (CR 702.22) carried across the tax pause so the
 *   resumer can stamp band ids when it commits the attack.
 */
@Serializable
data class AttackTaxManaSelectionContinuation(
    val attackingPlayer: EntityId,
    val attackers: Map<EntityId, EntityId>,
    val manaCost: ManaCost,
    val availableSources: List<ManaSourceOption>,
    val autoPaySuggestion: List<EntityId>,
    val lifePayments: Map<EntityId, Int> = emptyMap(),
    val tapPayments: List<CombatTapPayment> = emptyList(),
    val enlistments: List<EnlistPayment> = emptyList(),
    /** Before declaration taps; restored only when the player cancels this attack. */
    val rollback: AttackDeclarationCheckpoint? = null,
    val bands: List<Set<EntityId>> = emptyList(),
) : AnswerContinuation

/**
 * Resume after the attacking player chooses which permanents to pay with — sacrifice (Leviathan)
 * or return to hand (Floodtide Serpent) — to declare an attacker carrying
 * [com.wingedsheep.sdk.scripting.CantAttackUnlessPermanentCost]. One frame per
 * paying attacker: [remaining] holds the attackers still owing a permanent cost, so a board with two
 * such creatures asks twice and each choice is made knowing the previous one.
 *
 * Declining is not offered. Affordability was checked before the declaration was accepted, and a
 * player who no longer wants to pay should not have declared the attack — the same contract the
 * generic-mana attack tax has, except that tax *can* be declined because its own pause happens
 * before enlist and permanent-cost payments are committed.
 *
 * @property attackingPlayer Player who declared the attack and pays the cost.
 * @property attackers The declared [attacker → defender] map, replayed on commit minus any
 *   attacker paid away as a cost.
 * @property payingAttacker The attacker whose cost this decision pays.
 * @property count How many permanents must be paid for [payingAttacker].
 * @property action Whether this payment sacrifices them or returns them to hand.
 * @property remaining Attackers after this one that still owe a permanent cost, with their counts.
 * @property bands Validated band groupings, carried through to the commit.
 */
@Serializable
data class AttackPermanentCostSelectionContinuation(
    val attackingPlayer: EntityId,
    val attackers: Map<EntityId, EntityId>,
    val payingAttacker: EntityId,
    val count: Int,
    val action: com.wingedsheep.sdk.scripting.AttackPermanentCostAction =
        com.wingedsheep.sdk.scripting.AttackPermanentCostAction.SACRIFICE,
    val remaining: List<PendingAttackPermanentCost> = emptyList(),
    val bands: List<Set<EntityId>> = emptyList(),
    val requirement: com.wingedsheep.sdk.scripting.CantAttackUnlessPermanentCost? = null,
) : AnswerContinuation

/**
 * Resume after the attacking player chooses which declared attackers to exert as they attack — the
 * optional attack cost of [com.wingedsheep.sdk.scripting.ExertAsItAttacks] (CR 701.43d, 508.1g).
 * Every mandatory attack cost has already been paid; the resumer stamps the declaration with the
 * chosen attackers exerted. Choosing none is a legal answer and attacks without exerting.
 *
 * @property attackingPlayer Player who declared the attack.
 * @property attackers The full declared [attacker → defender] map, replayed on commit.
 * @property exertable The attackers offered the choice.
 * @property bands Validated band groupings, carried through to the commit.
 */
@Serializable
data class AttackExertSelectionContinuation(
    val attackingPlayer: EntityId,
    val attackers: Map<EntityId, EntityId>,
    val exertable: List<EntityId>,
    val bands: List<Set<EntityId>> = emptyList(),
) : AnswerContinuation

/** One still-unpaid permanent cost in an [AttackPermanentCostSelectionContinuation]'s queue. */
@Serializable
data class PendingAttackPermanentCost(
    val attackerId: EntityId,
    val count: Int,
    /** Keep each obligation fixed even if an earlier payment removes the taxing permanent. */
    val requirement: com.wingedsheep.sdk.scripting.CantAttackUnlessPermanentCost? = null,
)

/**
 * Block-tax mirror of [AttackTaxManaSelectionContinuation]. Used for per-creature-type
 * block taxes (Whipgrass Entangler's `AttackBlockTaxPerCreatureType`).
 *
 * @property blockingPlayer Player who declared the blocks.
 * @property blockers Original [blocker → attackers it blocks] map from [DeclareBlockers].
 */
@Serializable
data class BlockTaxManaSelectionContinuation(
    val blockingPlayer: EntityId,
    val blockers: Map<EntityId, List<EntityId>>,
    val manaCost: ManaCost,
    val availableSources: List<ManaSourceOption>,
    val autoPaySuggestion: List<EntityId>,
    val payingPlayer: EntityId = blockingPlayer,
    val remainingTaxes: Map<EntityId, Int> = emptyMap(),
    val selections: List<BlockTaxSelection> = emptyList(),
    val tapPayments: List<CombatTapPayment> = emptyList(),
) : AnswerContinuation

/** Team payments are collected before any tax is paid, so cancelling never strands a prior payment. */
@Serializable
data class BlockTaxSelection(
    val playerId: EntityId,
    val manaCost: ManaCost,
    val availableSources: List<ManaSourceOption>,
    val response: ManaSourcesSelectedResponse,
)

/** One chosen instance of enlist; the same attacker may appear several times. */
@Serializable
data class EnlistPayment(val attackerId: EntityId, val enlistedId: EntityId)

/** Declaration choices, before any costs have been paid; choosing no card declines one instance. */
@Serializable
data class AttackEnlistSelectionContinuation(
    val attackingPlayer: EntityId,
    val attackers: Map<EntityId, EntityId>,
    val remaining: List<EntityId>,
    val chosen: List<EnlistPayment> = emptyList(),
    val rollback: AttackDeclarationCheckpoint? = null,
    val bands: List<Set<EntityId>> = emptyList(),
) : AnswerContinuation

/** One tap owed by a declared creature, locked in before activating mana abilities. */
@Serializable
data class CombatTapCost(val source: EntityId, val controller: EntityId, val filter: GameObjectFilter)

@Serializable
data class CombatTapPayment(val cost: CombatTapCost, val permanent: EntityId)

/** Select one payment at a time. Nothing is tapped for costs until the mana prompt is confirmed. */
@Serializable
data class CombatTapSelectionContinuation(
    val player: EntityId,
    val remaining: List<CombatTapCost>,
    val chosen: List<CombatTapPayment> = emptyList(),
    val blockers: Map<EntityId, List<EntityId>>? = null,
    val attackers: Map<EntityId, EntityId> = emptyMap(),
    val bands: List<Set<EntityId>> = emptyList(),
    val enlistments: List<EnlistPayment> = emptyList(),
    val rollback: AttackDeclarationCheckpoint? = null,
) : AnswerContinuation
