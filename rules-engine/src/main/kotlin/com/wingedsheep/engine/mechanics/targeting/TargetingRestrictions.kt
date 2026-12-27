package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.SourceTypeTargeting
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.mechanics.ManaValues
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.targets.TargetRequirement

/**
 * Protection checks the object that was the ability's source (CR 113.7a, 702.16b). A death
 * trigger can follow the card into the graveyard to move it, but still targets as the departed
 * permanent. A later trigger from exile has its own origin, distinct from the creature that died.
 */
internal fun PredicateContext.departedTargetingSource(
    state: GameState, sourceId: EntityId?, kind: TargetingSourceType
): EntitySnapshot? {
    if (kind != TargetingSourceType.TRIGGERED_ABILITY) return null
    val origin = objectReferences.origin ?: return null
    if (origin.entityId != sourceId || state.isCurrentObject(origin)) return null
    lastKnownSourceSnapshot?.takeIf { it.objectRef == origin }?.let { return it }
    val event = triggerContext ?: resolution?.triggerContext ?: return null
    if (event.triggeringOrigin != origin) return null
    event.triggeringLastKnownSnapshot?.takeIf { it.objectRef == origin }?.let { return it }

    // A copy may have ceased to exist before its own stack-exit trigger chooses targets.
    val spell = state.departedSpells[origin.entityId]?.takeIf { it.objectRef == origin }?.spell ?: return null
    val card = spell.get<CardComponent>() ?: return null
    return EntitySnapshot(
        entityId = origin.entityId, objectRef = origin, controllerId = spell.get<SpellOnStackComponent>()?.casterId,
        manaValue = ManaValues.ofStackSpell(spell),
        colors = card.colors.mapTo(mutableSetOf()) { it.name }, typeLine = card.typeLine,
        subtypes = card.typeLine.subtypes.mapTo(mutableSetOf()) { it.value },
        supertypes = card.typeLine.supertypes.mapTo(mutableSetOf()) { it.name }
    )
}

/**
 * Everything that stops an object from being targeted although it fits the requirement: hexproof,
 * shroud, protection and each "can't be the target of ...". The validator, the target finder and the
 * enumeration of legal actions all ask here, so what a player is offered is what the engine accepts.
 */
class TargetingRestrictions(private val predicateEvaluator: PredicateEvaluator) {

    /** Those of [candidates] this source may target: permanents are judged, and a player must still be in the game. */
    fun targetable(
        state: GameState,
        candidates: List<EntityId>,
        requirement: TargetRequirement,
        controllerId: EntityId,
        sourceId: EntityId?,
        targetingSourceType: TargetingSourceType,
        /** The cast face's subtypes when it isn't the source's own face (a disturb Aura back). */
        spellSubtypes: Set<String>? = null,
        xValue: Int? = null,
        sourceSnapshot: EntitySnapshot? = null
    ): List<EntityId> {
        if (candidates.isEmpty()) return candidates
        val source = sourceId?.let { state.getEntity(it) }
        val colors = if (source == null || sourceSnapshot != null) emptySet() else state.projectedState.colorSetOf(sourceId)
        val subtypes = sourceSnapshot?.subtypes ?: spellSubtypes ?: when {
            source == null -> emptySet()
            sourceId in state.getBattlefield() -> state.projectedState.getSubtypes(sourceId)
            else -> source.get<CardComponent>()?.typeLine?.subtypes.orEmpty().mapTo(mutableSetOf()) { it.value }
        }
        val battlefield = state.getBattlefield().toSet()
        val gone = state.turnOrder - state.activePlayers.toSet()
        return candidates.filter {
            if (it !in battlefield) it !in gone else error(
                state, ChosenTarget.Permanent(it), requirement, controllerId, sourceId, targetingSourceType,
                colors, subtypes, xValue, sourceSnapshot
            ) == null
        }
    }

    /** Why [target] can't be the target of this source, or null if nothing stops it. */
    fun error(
        state: GameState,
        target: ChosenTarget,
        requirement: TargetRequirement?,
        casterId: EntityId,
        sourceId: EntityId?,
        targetingSourceType: TargetingSourceType,
        sourceColors: Set<Color>,
        sourceSubtypes: Set<String>,
        xValue: Int? = null,
        sourceSnapshot: EntitySnapshot? = null
    ): String? {
        // Check player-level protection, e.g. The One Ring's "protection from everything" (Rule 702.16),
        // and "hexproof from [quality]" (Veil of Summer, Rule 702.11d): both depend on the source.
        if (target is ChosenTarget.Player) {
            if (target.playerId !in state.activePlayers) return "Target player has left the game"
            if (PlayerProtectionRules.isProtectedFromSource(state, target.playerId, sourceId, casterId, predicateEvaluator = predicateEvaluator)) {
                return "Target player has protection from this source"
            }
            if (PlayerProtectionRules.hasHexproofFromSource(state, target.playerId, sourceId, casterId, predicateEvaluator = predicateEvaluator)) {
                return "Target player has hexproof from this source"
            }
        }

        // Check hexproof and shroud on permanent targets (Rule 702.11, 702.18)
        val hexproofShroudError = checkHexproofAndShroud(state, target, casterId)
        if (hexproofShroudError != null) return hexproofShroudError

        // "Can't be the target of spells unless ..." (Lurker) — spells only, so an ability may
        // still target it either way.
        val spellTargetingError = checkCantBeTargetedBySpells(state, target, targetingSourceType)
        if (spellTargetingError != null) return spellTargetingError

        // CantBeTargetedBy (Tetsuo Umezawa) — read against the face being cast.
        val colors = sourceSnapshot?.colors ?: sourceColors.mapTo(mutableSetOf()) { it.name }
        val lastKnownTypes = sourceSnapshot?.typeLine?.cardTypes?.mapTo(mutableSetOf()) { it.name }
        if (target is ChosenTarget.Permanent) {
            UntargetableByRules.targetingError(
                state, target.entityId, sourceId, targetingSourceType, requirement, sourceSubtypes.ifEmpty { null }, colors
            )?.let { return it }
        }

        // "Can't be the target of abilities from <card type> sources [your opponents control]"
        // (Artifact Ward; Species 8472) — abilities only, keyed on the source's card type.
        if (target is ChosenTarget.Permanent &&
            SourceTypeTargeting.cantBeTargetedBySourceTypeAbility(
                state, target.entityId, sourceId, casterId, targetingSourceType, lastKnownTypes
            )
        ) {
            val cardName = state.getEntity(target.entityId)?.get<CardComponent>()?.name ?: "That permanent"
            return "$cardName can't be the target of abilities from this source"
        }

        // "Can't be the target of abilities your opponents control" (Shanna, Sisay's Legacy)
        if (target is ChosenTarget.Permanent &&
            SourceTypeTargeting.cantBeTargetedByOpponentAbility(
                state, target.entityId, sourceId, casterId, targetingSourceType, predicateEvaluator
            )
        ) {
            val cardName = state.getEntity(target.entityId)?.get<CardComponent>()?.name ?: "That permanent"
            return "$cardName can't be the target of abilities your opponents control"
        }

        // CardsInZonesCantBeTargeted (Ground Seal; Tomik) — an object in a locked zone.
        val lockableId = when (target) {
            is ChosenTarget.Card -> target.cardId
            is ChosenTarget.Permanent -> target.entityId
            else -> null
        }
        if (lockableId != null) {
            UntargetableByRules.zoneLockError(
                state, lockableId, casterId, predicateEvaluator, sourceId, targetingSourceType
            )?.let { return it }
        }

        // Check hexproof from a quality — color, non-color, card type (Rule 702.11d)
        val sourceKnown = sourceSnapshot != null || sourceId != null && state.getEntity(sourceId) != null
        val hexproofError = checkHexproofFrom(state, target, casterId, colors, sourceId, lastKnownTypes, sourceKnown)
        if (hexproofError != null) return hexproofError

        // Protection / hexproof from a kind of source — spells, permanents cast this turn,
        // activated or triggered abilities, a mana-value parity (Emrakul, the World Anew; Volatile
        // Stormdrake; Lavabrink Venturer). A spell's announced X counts toward its mana value.
        if (target is ChosenTarget.Permanent) {
            SourceKindProtection.targetingError(
                state, target.entityId, sourceId, casterId, targetingSourceType, predicateEvaluator, xValue, sourceSnapshot
            )?.let { return it }
        }

        // Check protection from each opponent (Rule 702.16e)
        val protectionFromOpponentError = checkProtectionFromPlayer(state, target, casterId)
        if (protectionFromOpponentError != null) return protectionFromOpponentError

        // Protection from a card type your opponents control (Crypsis)
        if (target is ChosenTarget.Permanent) {
            OpponentCardTypeProtection.targetingError(
                state, target.entityId, sourceId, sourceSnapshot?.controllerId ?: casterId, lastKnownTypes
            )?.let { return it }
        }

        // Check protection from a subtype or supertype, e.g. "protection from Goblins",
        // "protection from God creatures" (Rule 702.16)
        val protectionFromTypeError = checkProtectionFromTypeQuality(
            state, target, sourceId, sourceSubtypes, sourceSnapshot?.supertypes, lastKnownTypes
        )
        if (protectionFromTypeError != null) return protectionFromTypeError

        // Check protection from card type, e.g. "protection from instants and from sorceries"
        // (Rule 702.16). Sword of Wealth and Power.
        val protectionFromCardTypeError = checkProtectionFromCardType(state, target, sourceId, sourceSnapshot)
        if (protectionFromCardTypeError != null) return protectionFromCardTypeError

        // "Can't be enchanted" (CR 303.4): an Aura can't legally target a permanent with the
        // CANT_BE_ENCHANTED restriction (Guardian Beast). Only applies when the source is an Aura.
        val cantBeEnchantedError = checkCantBeEnchanted(state, target, sourceId, sourceSubtypes, targetingSourceType)
        if (cantBeEnchantedError != null) return cantBeEnchantedError

        // Check protection from color and creature subtype (Rule 702.16)
        return checkProtection(state, target, colors, sourceSubtypes, sourceKnown)
    }

    /** Host-side enchantment prohibitions restrict Aura spells, rather than abilities of Auras. */
    private fun checkCantBeEnchanted(
        state: GameState,
        target: ChosenTarget,
        sourceId: EntityId?,
        sourceSubtypes: Set<String>,
        targetingSourceType: TargetingSourceType
    ): String? {
        if (targetingSourceType != TargetingSourceType.SPELL) return null
        val sourceIsAura = "Aura" in sourceSubtypes ||
            sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.typeLine?.isAura } == true
        if (sourceId == null || !sourceIsAura || sourceId in state.getBattlefield()) return null
        val targetId = (target as? ChosenTarget.Permanent)?.entityId ?: return null
        return if (!com.wingedsheep.engine.handlers.predicates.EnchantRestriction.hostAllowsAura(
                state, state.projectedState, predicateEvaluator, sourceId, targetId)) {
            "That permanent can't be enchanted"
        } else null
    }

    /**
     * Check if a target has protection from one of the source's subtypes or supertypes, optionally
     * narrowed to a card type ("protection from God creatures"). Subtypes are the caller's (the
     * face being cast); supertypes and card types are projected on the battlefield, the card's
     * elsewhere.
     */
    private fun checkProtectionFromTypeQuality(
        state: GameState,
        target: ChosenTarget,
        sourceId: EntityId?,
        sourceSubtypes: Set<String>,
        lastKnownSupertypes: Set<String>?,
        lastKnownTypes: Set<String>?
    ): String? {
        val entityId = (target as? ChosenTarget.Permanent)?.entityId ?: return null
        if (entityId !in state.getBattlefield()) return null
        val projected = state.projectedState
        val onBattlefield = sourceId != null && sourceId in state.getBattlefield()
        val typeLine = sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.typeLine }
        val supertypes = lastKnownSupertypes ?: if (onBattlefield) projected.getSupertypes(sourceId)
            else typeLine?.supertypes?.map { it.name }.orEmpty()
        val cardTypes = lastKnownTypes ?: if (onBattlefield) projected.getTypes(sourceId)
            else typeLine?.cardTypes?.map { it.name }.orEmpty()
        val quality = TypeQualityProtection.matchedQuality(projected, entityId, sourceSubtypes, supertypes, cardTypes)
            ?: return null
        val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
        return "$cardName has protection from $quality"
    }

    /**
     * Check if a target has protection from one of the source's card types
     * (e.g. "protection from instants and from sorceries"). Format:
     * PROTECTION_FROM_CARDTYPE_<CARDTYPE>.
     *
     * The source's card types are read from its [CardComponent.typeLine] directly (not the
     * projected state), because the source is typically an instant/sorcery spell on the stack —
     * which the layer projector does not project. Card types of a spell aren't changed by
     * continuous effects in the cases this guards, so the printed type line is authoritative here.
     */
    private fun checkProtectionFromCardType(
        state: GameState,
        target: ChosenTarget,
        sourceId: EntityId?,
        sourceSnapshot: EntitySnapshot?
    ): String? {
        if (sourceId == null) return null
        val entityId = when (target) {
            is ChosenTarget.Permanent -> target.entityId
            else -> return null
        }
        if (entityId !in state.getBattlefield()) return null

        val sourceCardTypes = sourceSnapshot?.typeLine?.cardTypes ?: state.getEntity(sourceId)
            ?.get<CardComponent>()?.typeLine?.cardTypes ?: return null
        val projected = state.projectedState
        for (cardType in sourceCardTypes) {
            if (projected.hasKeyword(entityId, "PROTECTION_FROM_CARDTYPE_${cardType.name}")) {
                val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
                return "$cardName has protection from ${cardType.displayName.lowercase()}s"
            }
        }
        return null
    }

    /**
     * Check if a permanent target has hexproof or shroud.
     * Hexproof prevents opponents from targeting; shroud prevents all targeting.
     */
    private fun checkHexproofAndShroud(
        state: GameState,
        target: ChosenTarget,
        casterId: EntityId
    ): String? {
        val entityId = when (target) {
            is ChosenTarget.Permanent -> target.entityId
            else -> return null
        }

        if (entityId !in state.getBattlefield()) return null

        val projected = state.projectedState

        if (HexproofSuppression.shroudStops(state, projected, entityId, casterId, predicateEvaluator)) {
            val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
            return "$cardName has shroud"
        }
        if (projected.hasKeyword(entityId, Keyword.HEXPROOF) &&
            HexproofSuppression.hexproofStops(state, projected, entityId, casterId, predicateEvaluator)
        ) {
            val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
            return "$cardName has hexproof"
        }
        return null
    }

    /**
     * [AbilityFlag.CANT_BE_TARGETED_BY_SPELLS]: the target can't be the target of *spells* (Lurker).
     *
     * Only spells are restricted, which is why [TargetingSourceType] has to reach this far —
     * `Keyword.SHROUD` would also lock out abilities. An ANY-typed caller (a path that hasn't said
     * what it is) is treated as not-a-spell, so the restriction is never applied on a guess.
     *
     * The *conditional* wording ("unless it attacked or blocked this turn") is not handled here:
     * the card grants this flag through a `ConditionalStaticAbility`, so the projector has already
     * decided whether the creature has it right now. Reading projected state keeps this check a
     * single lookup with no registry and no condition evaluation.
     */
    private fun checkCantBeTargetedBySpells(
        state: GameState,
        target: ChosenTarget,
        targetingSourceType: TargetingSourceType
    ): String? {
        if (targetingSourceType != TargetingSourceType.SPELL) return null
        val entityId = (target as? ChosenTarget.Permanent)?.entityId ?: return null
        if (entityId !in state.getBattlefield()) return null
        if (!state.projectedState.hasKeyword(entityId, AbilityFlag.CANT_BE_TARGETED_BY_SPELLS)) return null
        val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "That permanent"
        return "$cardName can't be the target of spells"
    }

    /**
     * Check if a target has "hexproof from [quality]" matching the source — a color ("hexproof
     * from white"), monocolored/multicolored, a non-color ("nongreen", colorless sources included)
     * or a card type ("hexproof from instants"). CR 702.11d: it only blocks *opponents*, and
     * hexproof-suppressing effects turn it off for the caster. The quality match itself is the
     * shared [HexproofFromRules]; the source's card types resolve as for protection-from-card-type.
     */
    private fun checkHexproofFrom(
        state: GameState,
        target: ChosenTarget,
        casterId: EntityId,
        sourceColors: Set<String>,
        sourceId: EntityId?,
        lastKnownTypes: Set<String>?,
        sourceKnown: Boolean
    ): String? {
        val entityId = (target as? ChosenTarget.Permanent)?.entityId ?: return null
        if (entityId !in state.getBattlefield()) return null

        val projected = state.projectedState
        if (!HexproofSuppression.hexproofStops(state, projected, entityId, casterId, predicateEvaluator)) return null

        val quality = HexproofFromRules.blockingQuality(
            projected,
            entityId,
            sourceColors = sourceColors,
            sourceCardTypes = lastKnownTypes ?: sourceId?.let { SourceTypeTargeting.sourceCardTypes(state, it) }.orEmpty(),
            sourceKnown = sourceKnown
        ) ?: return null
        val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
        return "$cardName has hexproof from $quality"
    }

    private fun checkProtectionFromPlayer(
        state: GameState,
        target: ChosenTarget,
        casterId: EntityId
    ): String? {
        val entityId = when (target) {
            is ChosenTarget.Permanent -> target.entityId
            else -> return null
        }
        if (entityId !in state.getBattlefield()) return null

        val quality = ControllerProtection.matchedQuality(state, state.projectedState, entityId, casterId) ?: return null
        val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
        return "$cardName has protection from $quality"
    }

    /**
     * Check if a target has protection from any of the source's colors or creature subtypes.
     * Returns an error message if the target is protected, null otherwise.
     */
    private fun checkProtection(
        state: GameState,
        target: ChosenTarget,
        sourceColors: Set<String>,
        sourceSubtypes: Set<String> = emptySet(),
        sourceKnown: Boolean = false
    ): String? {
        // A known source with no colors is colorless (CR 105.2c) and still meets protection from colorless.
        if (sourceColors.isEmpty() && sourceSubtypes.isEmpty() && !sourceKnown) return null

        val entityId = when (target) {
            is ChosenTarget.Permanent -> target.entityId
            is ChosenTarget.Player -> return null  // Protection on players is handled separately
            else -> return null
        }

        // Only check permanents on the battlefield
        if (entityId !in state.getBattlefield()) return null

        val projected = state.projectedState
        if (sourceKnown || sourceColors.isNotEmpty()) {
            ColorProtection.matchedQuality(projected, entityId, sourceColors)?.let { quality ->
                val cardName = state.getEntity(entityId)?.get<CardComponent>()?.name ?: "target"
                return "$cardName has protection from ${ColorProtection.describe(quality)}"
            }
        }
        return null
    }
}
