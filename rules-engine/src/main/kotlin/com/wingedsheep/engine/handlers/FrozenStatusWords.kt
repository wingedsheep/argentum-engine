package com.wingedsheep.engine.handlers

import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.predicates.DamageRecipientKind
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

/**
 * The state words a permanent's last-known information records as it leaves the battlefield
 * (CR 608.2h), so "whenever a renowned creature dies" can be asked once the creature is gone.
 *
 * Only words about the permanent alone belong here. One that compares it with others ("attacking
 * alone", "the greatest power") would read wrong when several permanents leave at once, because
 * they are moved one after another.
 */
val FROZEN_STATUS_WORDS: Set<StatePredicate> = setOf(
    StatePredicate.IsPrepared,
    StatePredicate.IsBlocked,
    StatePredicate.IsUnblocked,
    StatePredicate.ActivatedThisTurn,
    StatePredicate.BecameTappedOnlyOnceThisTurn,
    StatePredicate.StartedTurnUntapped,
    StatePredicate.AttackedThisTurn,
    StatePredicate.AttackedABattleThisTurn,
    StatePredicate.AttackedLastTurn,
    StatePredicate.FoughtThisTurn,
    StatePredicate.AttackedThisCombat,
    StatePredicate.BlockedThisCombat,
    StatePredicate.BlockedThisTurn,
    StatePredicate.IsTransformed,
    StatePredicate.HasMorphAbility,
    StatePredicate.HasDisguiseAbility,
    StatePredicate.HasDoctorsCompanion,
    StatePredicate.IsRingBearer,
    StatePredicate.HasLockedDoor,
    StatePredicate.IsSuspected,
    StatePredicate.IsSolved,
    StatePredicate.IsRenowned,
    StatePredicate.IsEmbalmed,
    StatePredicate.IsSaddled,
    StatePredicate.WasCastForWarp,
    StatePredicate.CouldNotHaveAttackedThisTurn,
) + com.wingedsheep.sdk.core.Sector.entries.map(StatePredicate::InSector) +
    listOf(DamageType.Any, DamageType.Combat, DamageType.NonCombat).map(StatePredicate::WasDealtDamageThisTurn) +
    listOf(false, true).flatMap { thisTurnOnly ->
        listOf(false, true).flatMap { combatOnly ->
            DamageRecipientKind.entries.map { StatePredicate.HasDealtDamage(thisTurnOnly, combatOnly, it) }
        }
    }

/** State words that only a card or spell away from the battlefield can satisfy, so no permanent that left ever did. */
internal val NEVER_TRUE_OF_A_PERMANENT: Set<StatePredicate> = setOf(
    StatePredicate.DrawnThisTurn,
    StatePredicate.DiscardedThisTurn,
    StatePredicate.MilledThisTurn,
    StatePredicate.SurveilledThisTurn,
    StatePredicate.PutIntoGraveyardThisTurn,
    StatePredicate.PutIntoGraveyardFromBattlefieldThisTurn,
    StatePredicate.PutIntoGraveyardThisCombat,
    StatePredicate.IsForetold,
    StatePredicate.IsSuspended,
    StatePredicate.IsWarpExiled,
    StatePredicate.ExiledByYou,
    StatePredicate.ExiledWithSource,
    StatePredicate.HasSingleTarget,
    StatePredicate.HasTargets,
)
