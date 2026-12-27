package com.wingedsheep.engine.mechanics.stack

import com.wingedsheep.engine.mechanics.targeting.ControllerProtection
import com.wingedsheep.engine.mechanics.targeting.TypeQualityProtection
import com.wingedsheep.engine.mechanics.targeting.TargetingRestrictions
import com.wingedsheep.engine.mechanics.targeting.departedTargetingSource
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId

import com.wingedsheep.engine.mechanics.targeting.HexproofFromRules
import com.wingedsheep.engine.mechanics.targeting.ColorProtection
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.SourceTypeTargeting
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.targeting.HexproofSuppression
import com.wingedsheep.engine.mechanics.targeting.SourceKindProtection
import com.wingedsheep.engine.mechanics.targeting.UntargetableByRules
import com.wingedsheep.engine.mechanics.targeting.PlayerTargetRestriction
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.*
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.engine.handlers.ObjectReferenceEnvironment

/**
 * The CR 608.2b target re-check a spell or ability makes as it resolves: every target is checked
 * again for legality (zone, object identity, shroud / hexproof / protection, and the requirement's
 * own filter) and the illegal ones are dropped. Shared by [SpellResolver] and [AbilityResolver].
 */
internal class ResolutionTargetValidator(
    private val predicateEvaluator: PredicateEvaluator
) {
    private val restrictions = TargetingRestrictions(predicateEvaluator)

    /**
     * Validate targets and return only valid ones.
     *
     * Checks zone existence, protection (Rule 702.16), and target filter matching
     * (Rule 608.2b — targets must still be legal when the spell/ability resolves).
     */
    fun validateTargets(
        state: GameState,
        targets: List<ChosenTarget>,
        sourceColors: Set<Color> = emptySet(),
        sourceSubtypes: Set<String> = emptySet(),
        controllerId: EntityId,
        targetRequirements: List<TargetRequirement> = emptyList(),
        sourceId: EntityId? = null,
        targetingSourceType: TargetingSourceType = TargetingSourceType.ANY,
        xValue: Int? = null,
        triggeringEntityId: EntityId? = null,
        triggeringPlayerId: EntityId? = null,
        /**
         * The object-identity stamps captured when these targets were chosen
         * ([TargetsComponent.targetEntryStamps]) — a permanent that left the battlefield and came
         * back in the meantime is a different object and no longer a legal target (CR 400.7).
         */
        targetEntryStamps: Map<EntityId, Long> = emptyMap(),
        /**
         * Pipeline collections available at resolution time (e.g. the amassed Army under
         * `EffectTarget.AmassedArmy`, from a `ReflexiveTriggerEffect`'s carried pipeline) — the
         * CR 608.2b re-validation below re-checks the target filter, and a filter like Grishnákh's
         * "power <= the amassed Army's power" needs this to resolve the referenced entity, or every
         * target wrongly fails re-validation as unresolvable.
         */
        storedCollections: Map<String, List<EntityId>> = emptyMap(),
        sourceBattlefieldTimestamp: Long? = null,
        objectReferences: ObjectReferenceEnvironment =
            ObjectReferenceEnvironment(),
        lastKnownSourceSnapshot: EntitySnapshot? = null,
        resolution: EffectContext? = null,
        /** [TargetsComponent.targetingAttachmentHost] — the source's host when these targets were chosen. */
        targetingAttachmentHost: EntityId? = null,
        requiredControllers: Map<EntityId, EntityId> = emptyMap(),
    ): List<ChosenTarget> {
        // Always project state for shroud/hexproof checks (Rule 702.18, 702.11)
        val projected = state.projectedState
        val predicateContext = (resolution?.let { PredicateContext.fromEffectContext(it) } ?: PredicateContext(
            controllerId = controllerId,
            sourceId = sourceId,
            sourceBattlefieldTimestamp = sourceBattlefieldTimestamp,
            objectReferences = objectReferences,
            lastKnownSourceSnapshot = lastKnownSourceSnapshot,
            xValue = xValue,
            triggeringEntityId = triggeringEntityId,
            triggeringPlayerId = triggeringPlayerId,
            storedCollections = storedCollections,
            targets = targets,
            // A filter bound to an earlier named target ("target creature that player controls",
            // Ravager of the Fells) re-checks against the same choice at resolution.
            namedTargets = EffectContext.buildNamedTargets(targetRequirements, targets),
        )).copy(
            targets = targets,
            namedTargets = (resolution?.pipeline?.namedTargets ?: emptyMap()) +
                EffectContext.buildNamedTargets(targetRequirements, targets),
            targetingAttachmentHost = targetingAttachmentHost,
        )

        val restricted = UntargetableByRules.targetingProhibited(state, targetingSourceType, sourceId)
        val individuallyLegal = targets.indices.filter { index ->
            val target = targets[index]
            if (target is ChosenTarget.Permanent && target.entityId in requiredControllers) {
                val req = getRequirementForTargetIndex(index, targetRequirements) as? TargetObject
                if (req?.differentControllers == true && req.dynamicMaxCount != null &&
                    projected.getController(target.entityId) != requiredControllers[target.entityId]
                ) return@filter false
            }
            if (restricted && (target is ChosenTarget.Player || target is ChosenTarget.Permanent)) return@filter false
            anyTargetStillMatches(state, projected, index, target, targetRequirements, predicateContext) &&
                when (target) {
                    is ChosenTarget.Player ->
                        isPlayerTargetLegal(state, index, target, targetRequirements, controllerId, sourceId, predicateContext)

                    is ChosenTarget.Permanent -> isPermanentTargetLegal(
                        state, projected, index, target, targetRequirements, sourceColors, sourceSubtypes,
                        controllerId, sourceId, targetingSourceType, targetEntryStamps, predicateContext
                    )

                    is ChosenTarget.Card -> isCardTargetLegal(
                        state, projected, index, target, targets, targetRequirements, controllerId,
                        sourceId, targetingSourceType, predicateContext
                    )

                    is ChosenTarget.Spell -> target.spellEntityId in state.stack &&
                        stillMatchesRequirementFilter(
                            state, projected, index, target.spellEntityId, Zone.STACK, targetRequirements, predicateContext
                        )
                }
        }.toSet()
        val sharingController = targetsSharingAController(projected, state, targets, individuallyLegal, targetRequirements)
        val sharingValue = targetsSharingADifferentValue(state, targets, individuallyLegal, targetRequirements) +
            targetsSharingACreatureType(state, targets, individuallyLegal, targetRequirements) +
            targetsOverTotalCap(state, targets, individuallyLegal, targetRequirements, predicateContext)
        if (targetRequirements.none { (it as? TargetObject)?.sameNumericProperty != null }) {
            return targets.filterIndexed { index, _ ->
                index in individuallyLegal && index !in sharingController && index !in sharingValue
            }
        }
        val unequal = (individuallyLegal - sharingController).groupBy { index ->
            requirementIndexOf(index, targetRequirements)
        }.flatMap { (group, indices) ->
                val property = (group?.let { targetRequirements[it] } as? TargetObject)?.sameNumericProperty
                if (property != null && !com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.isSatisfied(
                        state, indices.map { targets[it].toEntityId() }, property
                    )) indices else emptyList()
            }.toSet()
        return targets.filterIndexed { index, _ ->
            index in individuallyLegal && index !in sharingController && index !in unequal && index !in sharingValue
        }
    }

    /**
     * "… with total power N or less" (Nethroi, Apex of Death) restricts the *set* of targets: when the
     * still-legal targets of a `totalAtMost` requirement now exceed its cap (a `*` power card grew in
     * the graveyard), every one of them is illegal and nothing is returned (the card's ruling).
     * Grouped per requirement, so two requirements with equal caps are summed apart.
     */
    private fun targetsOverTotalCap(
        state: GameState,
        targets: List<ChosenTarget>,
        legalIndices: Set<Int>,
        targetRequirements: List<TargetRequirement>,
        predicateContext: PredicateContext,
    ): Set<Int> {
        if (targetRequirements.none { (it as? TargetObject)?.totalAtMost != null }) return emptySet()
        val context = predicateContext.toEffectContext()
        return legalIndices
            .groupBy { index -> requirementIndexOf(index, targetRequirements) }
            .flatMap { (group, indices) ->
                val cap = (group?.let { targetRequirements[it] } as? TargetObject)?.totalAtMost ?: return@flatMap emptyList()
                val max = com.wingedsheep.engine.mechanics.targeting.TotalCaps.resolve(
                    state, cap, predicateEvaluator.amounts, context
                ) ?: return@flatMap emptyList()
                val total = indices.sumOf {
                    com.wingedsheep.engine.mechanics.targeting.TotalCaps.valueOf(state, targets[it].toEntityId(), cap.property)
                }
                if (total > max) indices else emptyList()
            }.toSet()
    }

    /** Which requirement the flat target [index] belongs to (each requirement owns `count` slots). */
    private fun requirementIndexOf(index: Int, targetRequirements: List<TargetRequirement>): Int? {
        var offset = 0
        return targetRequirements.indices.firstOrNull { group ->
            val end = offset + targetRequirements[group].count
            val contains = index in offset until end
            offset = end
            contains
        }
    }

    /**
     * "Two target creatures that share no creature types" (Rivals' Duel) restricts the *set* of
     * targets, so it is re-checked at resolution: when still-legal targets of a
     * `noSharedCreatureType` requirement now share a creature type, each of them is illegal (the
     * card's ruling — it "doesn't resolve for having no legal targets"). A target that already
     * left contributes no types.
     */
    private fun targetsSharingACreatureType(
        state: GameState,
        targets: List<ChosenTarget>,
        legalIndices: Set<Int>,
        targetRequirements: List<TargetRequirement>,
    ): Set<Int> {
        if (targetRequirements.none { (it as? TargetObject)?.noSharedCreatureType == true }) return emptySet()
        return legalIndices
            .filter { getRequirementForTargetIndex(it, targetRequirements)
                ?.let(com.wingedsheep.engine.mechanics.targeting.CreatureTypeTargets::noSharedOf) != null }
            .groupBy { requirementIndexOf(it, targetRequirements) }
            .values.flatMap { indices ->
                val types = indices.associateWith {
                    com.wingedsheep.engine.mechanics.targeting.CreatureTypeTargets.typesOf(state, targets[it].toEntityId())
                }
                indices.filter { index -> indices.any { other -> other != index && types.getValue(index).any { it in types.getValue(other) } } }
            }.toSet()
    }

    /**
     * "… with different mana values" (Long Rest) restricts the *set* of targets, so it is re-checked
     * at resolution like [targetsSharingAController]: still-legal targets of a
     * `differentNumericProperty` requirement that now share a value are all illegal.
     */
    private fun targetsSharingADifferentValue(
        state: GameState,
        targets: List<ChosenTarget>,
        legalIndices: Set<Int>,
        targetRequirements: List<TargetRequirement>,
    ): Set<Int> = legalIndices
        .groupBy { index -> (getRequirementForTargetIndex(index, targetRequirements) as? TargetObject)?.differentNumericProperty }
        .flatMap { (property, indices) ->
            if (property == null) return@flatMap emptyList()
            indices.groupBy { index ->
                com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality.value(state, targets[index].toEntityId(), property)
            }.values.filter { it.size > 1 }.flatten()
        }.toSet()

    /**
     * "Two target creatures controlled by different players" (Run Away Together) is a restriction on
     * the *set* of targets, so it is re-checked as one at resolution: when two still-legal targets of a
     * `differentControllers` requirement now share a controller, both are illegal (the card's ruling —
     * "if both creatures are controlled by the same player …, both targets are illegal").
     *
     * The per-opponent distribution shape ("for each opponent, up to one target creature that player
     * controls" — `dynamicMaxCount` set) is excluded: there each target is tied to its own player, so a
     * control change makes only the moved creature illegal, as checked by [validateTargets].
     * A target that already left the battlefield contributes no controller.
     */
    private fun targetsSharingAController(
        projected: ProjectedState,
        state: GameState,
        targets: List<ChosenTarget>,
        legalIndices: Set<Int>,
        targetRequirements: List<TargetRequirement>,
    ): Set<Int> {
        val byRequirement = legalIndices
            .filter { targets[it] is ChosenTarget.Permanent }
            .groupBy { index ->
                (getRequirementForTargetIndex(index, targetRequirements) as? TargetObject)
                    ?.takeIf { it.differentControllers && it.dynamicMaxCount == null }
            }
        return byRequirement.flatMap { (requirement, indices) ->
            if (requirement == null) return@flatMap emptyList()
            indices
                .groupBy { index ->
                    val id = (targets[index] as ChosenTarget.Permanent).entityId
                    projected.getController(id) ?: state.getEntity(id)?.get<ControllerComponent>()?.playerId
                }
                .values
                .filter { it.size > 1 }
                .flatten()
        }.toSet()
    }

    /** An "any target" slot (CR 115.4) still holds a creature, planeswalker, battle or player its filter accepts. */
    private fun anyTargetStillMatches(
        state: GameState,
        projected: ProjectedState,
        index: Int,
        target: ChosenTarget,
        targetRequirements: List<TargetRequirement>,
        predicateContext: PredicateContext
    ): Boolean {
        var baseRequirement = getRequirementForTargetIndex(index, targetRequirements)
        while (baseRequirement is TargetOther) baseRequirement = baseRequirement.baseRequirement
        if (baseRequirement is AnyTarget) {
            val recipient = when (target) {
                is ChosenTarget.Player -> target.playerId
                is ChosenTarget.Permanent -> target.entityId
                else -> return false
            }
            if (target is ChosenTarget.Permanent && !projected.isCreature(recipient) &&
                !projected.isPlaneswalker(recipient) && !projected.isBattle(recipient)
            ) return false
            if (!predicateEvaluator.matches(state, projected, recipient, baseRequirement.filter, predicateContext)) {
                return false
            }
        }
        return true
    }

    private fun isPlayerTargetLegal(
        state: GameState,
        index: Int,
        target: ChosenTarget.Player,
        targetRequirements: List<TargetRequirement>,
        controllerId: EntityId,
        sourceId: EntityId?,
        predicateContext: PredicateContext
    ): Boolean {
        // Player is valid if they exist and haven't lost...
        if (!state.hasEntity(target.playerId)) return false
        if (com.wingedsheep.engine.mechanics.targeting.ControllerShroud.appliesTo(
                state, target.playerId, predicateEvaluator = predicateEvaluator)) return false
        if (com.wingedsheep.engine.mechanics.targeting.ControllerHexproof.appliesAgainst(
                state, target.playerId, controllerId, predicateEvaluator = predicateEvaluator)) return false
        if (com.wingedsheep.engine.mechanics.targeting.PlayerProtectionRules.blocksTargeting(
                state, target.playerId, sourceId, controllerId, predicateEvaluator = predicateEvaluator)) return false
        // ...and (CR 608.2b) the player-target restriction still holds. A player who
        // gained life above the threshold, or whose "lost life this turn" never
        // happened, is removed at resolution.
        val requirement = getRequirementForTargetIndex(index, targetRequirements)
        if ((requirement is TargetOpponent || requirement is TargetOpponentOrPlaneswalker) &&
            !state.isOpponentOf(target.playerId, controllerId)) return false
        val restriction = when (requirement) {
            is TargetPlayer -> requirement.restriction
            is TargetOpponent -> requirement.restriction.takeUnless { requirement.restrictionOnlyWhenChosen }
            else -> null
        }
        // A trigger's restriction may read Player.TriggeringPlayer ("another target player", The Lord of Pain).
        return PlayerTargetRestriction.isSatisfied(state, restriction, target.playerId, controllerId, sourceId,
            predicateContext.triggeringEntityId, predicateContext.triggeringPlayerId, predicateEvaluator = predicateEvaluator)
    }

    private fun isPermanentTargetLegal(
        state: GameState,
        projected: ProjectedState,
        index: Int,
        target: ChosenTarget.Permanent,
        targetRequirements: List<TargetRequirement>,
        sourceColors: Set<Color>,
        sourceSubtypes: Set<String>,
        controllerId: EntityId,
        sourceId: EntityId?,
        targetingSourceType: TargetingSourceType,
        targetEntryStamps: Map<EntityId, Long>,
        predicateContext: PredicateContext
    ): Boolean {
        // Permanent is valid if still on battlefield
        if (target.entityId !in state.getBattlefield()) return false
        if (targetingSourceType == TargetingSourceType.SPELL && sourceId != null &&
            state.getEntity(sourceId)?.get<CardComponent>()?.isAura == true &&
            !com.wingedsheep.engine.handlers.predicates.EnchantRestriction.hostAllowsAura(
                state, projected, predicateEvaluator, sourceId, target.entityId)) return false

        // ...and if it's still the same object. A permanent blinked in response
        // (Personify, Cloudshift) reuses its entity id here, but it returned as a new
        // object (CR 400.7) that was never targeted, so the target is illegal.
        if (TargetsComponent.isDifferentObject(state, target.entityId, targetEntryStamps)) {
            return false
        }

        // Use the same departed source as at selection, checking the target as it is now.
        val snapshot = predicateContext.departedTargetingSource(state, sourceId, targetingSourceType)
        if (snapshot != null) {
            return restrictions.error(
                state, target, getRequirementForTargetIndex(index, targetRequirements), controllerId, sourceId,
                targetingSourceType, sourceColors, snapshot.subtypes, predicateContext.xValue, snapshot
            ) == null && stillMatchesRequirementFilter(
                state, projected, index, target.entityId, Zone.BATTLEFIELD, targetRequirements, predicateContext
            )
        }

        // CardsInZonesCantBeTargeted over the battlefield (Tomik) arriving after targeting (CR 608.2b).
        if (UntargetableByRules.zoneLockError(
                state, target.entityId, controllerId, predicateEvaluator, sourceId, targetingSourceType
            ) != null) return false

        val entityController = projected.getController(target.entityId)
            ?: state.getEntity(target.entityId)?.get<ControllerComponent>()?.playerId
        return passesTargetingRestrictions(
            state, projected, target, entityController, controllerId, sourceId, sourceColors, targetingSourceType,
            getRequirementForTargetIndex(index, targetRequirements), sourceSubtypes
        ) &&
            passesProtection(state, projected, target, controllerId, sourceId, sourceColors, sourceSubtypes) &&
            stillMatchesRequirementFilter(
                state, projected, index, target.entityId, Zone.BATTLEFIELD, targetRequirements, predicateContext
            )
    }

    /** Shroud, hexproof and the "can't be the target of …" restrictions, re-checked as at targeting. */
    private fun passesTargetingRestrictions(
        state: GameState,
        projected: ProjectedState,
        target: ChosenTarget.Permanent,
        entityController: EntityId?,
        controllerId: EntityId,
        sourceId: EntityId?,
        sourceColors: Set<Color>,
        targetingSourceType: TargetingSourceType,
        requirement: TargetRequirement?,
        sourceSubtypes: Set<String>
    ): Boolean {
        if (HexproofSuppression.shroudStops(state, projected, target.entityId, controllerId, predicateEvaluator)) return false

        // "Can't be the target of spells" (Lurker) — spells only, so an ability
        // resolving against the same permanent is unaffected. Mirrors the cast-time
        // check in TargetValidator so CR 608.2b re-validation agrees with it: a
        // permanent that gained the restriction after being targeted is dropped here.
        if (targetingSourceType == TargetingSourceType.SPELL &&
            projected.hasKeyword(target.entityId, AbilityFlag.CANT_BE_TARGETED_BY_SPELLS)
        ) {
            return false
        }

        // CantBeTargetedBy (Tetsuo Umezawa) — read against the face on the stack.
        if (UntargetableByRules.targetingError(
                state, target.entityId, sourceId, targetingSourceType, requirement, sourceSubtypes.ifEmpty { null },
                sourceColors.mapTo(mutableSetOf()) { it.name }
            ) != null
        ) {
            return false
        }

        // Check hexproof — can't be targeted by opponents (Rule 702.11)
        val hexproofStops = HexproofSuppression.hexproofStops(state, projected, target.entityId, controllerId, predicateEvaluator)
        if (hexproofStops && projected.hasKeyword(target.entityId, "HEXPROOF")) return false

        // Check hexproof from a quality — color, non-color, card type (Rule 702.11d). Same
        // shared quality match as the cast-time check, so the two can't disagree.
        if (hexproofStops &&
            HexproofFromRules.blockingQuality(
                projected,
                target.entityId,
                sourceColors = sourceColors.mapTo(mutableSetOf()) { it.name },
                sourceCardTypes = sourceId?.let { SourceTypeTargeting.sourceCardTypes(state, it) }.orEmpty(),
                sourceKnown = sourceId != null && state.getEntity(sourceId) != null
            ) != null
        ) return false

        // Protection / hexproof from a kind of source (spells, permanents cast this turn,
        // activated or triggered abilities) — the same reading as at targeting.
        if (SourceKindProtection.targetingError(
                state, target.entityId, sourceId, controllerId, targetingSourceType, predicateEvaluator
            ) != null
        ) {
            return false
        }

        // Can't be the target of abilities your opponents control (Shanna, Sisay's Legacy)
        if (SourceTypeTargeting.cantBeTargetedByOpponentAbility(
                state, target.entityId, sourceId, controllerId, targetingSourceType, predicateEvaluator
            )
        ) {
            return false
        }

        // Artifact Ward family: can't be the target of abilities from sources of a
        // given card type. Keys off the ability's source (CR 113.7) by card type; the default
        // form applies even to the warded creature's own controller's sources, the
        // opponents-only form (Species 8472) only to its controller's opponents'.
        // Spells bypass (abilities-only).
        if (SourceTypeTargeting.cantBeTargetedBySourceTypeAbility(
                state, target.entityId, sourceId, controllerId, targetingSourceType
            )
        ) {
            return false
        }
        return true
    }

    /** Protection from the source's colors, subtypes, card types, or from each opponent (CR 702.16). */
    private fun passesProtection(
        state: GameState,
        projected: ProjectedState,
        target: ChosenTarget.Permanent,
        controllerId: EntityId,
        sourceId: EntityId?,
        sourceColors: Set<Color>,
        sourceSubtypes: Set<String>
    ): Boolean {
        // Check protection from source colors/subtypes (Rule 702.16)
        val sourceKnown = sourceId != null && state.getEntity(sourceId) != null
        if ((sourceKnown || sourceColors.isNotEmpty()) &&
            ColorProtection.isProtected(projected, target.entityId, sourceColors.map { it.name })
        ) {
            return false
        }
        // Check protection from the source's card type, e.g. "protection from creatures"
        // (Rule 702.16). Prefer projected types (permanent sources); fall back to the
        // card's printed card types for spell/ability sources not in the projection.
        if (sourceId != null) {
            val projectedTypes = projected.getTypes(sourceId)
            val sourceCardTypes = if (projectedTypes.isNotEmpty()) {
                projectedTypes
            } else {
                state.getEntity(sourceId)?.get<CardComponent>()
                    ?.typeLine?.cardTypes?.map { it.name }?.toSet() ?: emptySet()
            }
            for (cardType in sourceCardTypes) {
                if (projected.hasKeyword(target.entityId, "PROTECTION_FROM_CARDTYPE_${cardType.uppercase()}")) {
                    return false
                }
            }
            // "From creatures your opponents control" (Crypsis): the type plus an opponent controller.
            val sourceController = (if (projectedTypes.isNotEmpty()) projected.getController(sourceId) else null) ?: controllerId
            if (com.wingedsheep.engine.mechanics.targeting.OpponentCardTypeProtection.matchedType(
                    state, projected, target.entityId, sourceCardTypes, sourceController
                ) != null
            ) return false
            // Protection from a subtype or supertype, optionally narrowed to a card type
            // ("protection from God creatures").
            val sourceSupertypes = if (projectedTypes.isNotEmpty()) projected.getSupertypes(sourceId)
                else state.getEntity(sourceId)?.get<CardComponent>()?.typeLine?.supertypes?.map { it.name }.orEmpty()
            if (TypeQualityProtection.matchedQuality(
                    projected, target.entityId, sourceSubtypes, sourceSupertypes, sourceCardTypes
                ) != null
            ) return false
        } else if (TypeQualityProtection.matchedQuality(
                projected, target.entityId, sourceSubtypes, emptySet(), emptySet()
            ) != null
        ) return false

        return ControllerProtection.matchedQuality(state, projected, target.entityId, controllerId) == null
    }

    /**
     * A card target outside the battlefield (graveyard, exile, …) is legal if it is still in the
     * zone it was chosen from *and* still matches the requirement's filter (CR 608.2b). The filter
     * re-check matters for dynamic caps read off the game — Unforgiving One's "creature card with
     * mana value X or less, where X is the number of modified creatures you control" no longer
     * resolves once X drops below the card's mana value. The context mirrors the cast-time one in
     * `TargetValidator`: the card's owner, and the separately-chosen player for "target player's
     * graveyard" relations.
     */
    private fun isCardTargetLegal(
        state: GameState,
        projected: ProjectedState,
        index: Int,
        target: ChosenTarget.Card,
        targets: List<ChosenTarget>,
        targetRequirements: List<TargetRequirement>,
        controllerId: EntityId,
        sourceId: EntityId?,
        targetingSourceType: TargetingSourceType,
        predicateContext: PredicateContext
    ): Boolean {
        if (target.cardId !in state.getZone(ZoneKey(target.ownerId, target.zone))) return false
        // CardsInZonesCantBeTargeted (Ground Seal) entering after the target was chosen (CR 608.2b).
        if (UntargetableByRules.zoneLockError(
                state, target.cardId, controllerId, predicateEvaluator, sourceId, targetingSourceType
            ) != null) return false
        val cardContext = predicateContext.copy(
            ownerId = target.ownerId,
            targetPlayerId = predicateContext.targetPlayerId
                ?: targets.firstNotNullOfOrNull { (it as? ChosenTarget.Player)?.playerId },
        )
        return stillMatchesRequirementFilter(
            state, projected, index, target.cardId, target.zone, targetRequirements, cardContext
        )
    }

    /**
     * Whether the object targeted in [zone] still fits its requirement's own filter (CR 608.2b) — a
     * permanent, a card, or a spell or ability on the stack ("target spell that targets a permanent you
     * control" is illegal once that permanent is gone).
     */
    private fun stillMatchesRequirementFilter(
        state: GameState,
        projected: ProjectedState,
        index: Int,
        entityId: EntityId,
        zone: Zone,
        targetRequirements: List<TargetRequirement>,
        predicateContext: PredicateContext
    ): Boolean {
        val filters = filtersForZone(getRequirementForTargetIndex(index, targetRequirements), zone) ?: return true
        return filters.any { predicateEvaluator.matches(state, projected, entityId, it, predicateContext) }
    }

    /**
     * The filters [requirement] accepts for an object in [zone], any one of which is enough; null
     * when it doesn't restrict that object. A cross-zone union ("target permanent or suspended card",
     * Clockspinning) answers with only the clauses for [zone], so an alternative clause's object isn't
     * judged by the primary clause's predicate; a non-union filter is its own single clause.
     */
    private fun filtersForZone(requirement: TargetRequirement?, zone: Zone): List<GameObjectFilter>? =
        when (requirement) {
            is TargetOther -> filtersForZone(requirement.baseRequirement, zone)
            is TargetObject -> clausesForZone(requirement.filter, zone)
            is TargetPermanentOrPlayer -> clausesForZone(requirement.permanentFilter, zone)
            is TargetSpellOrPermanent ->
                (if (zone == Zone.STACK) requirement.spellFilter else requirement.permanentFilter)?.let(::listOf)
            is TargetCreatureOrPlayer -> listOf(GameObjectFilter.Creature)
            is TargetCreatureOrPlaneswalker -> listOf(GameObjectFilter.CreatureOrPlaneswalker)
            is TargetOpponentOrPlaneswalker, is TargetPlayerOrPlaneswalker -> listOf(GameObjectFilter.Planeswalker)
            // AnyTarget is judged by [anyTargetStillMatches]; the rest name only players.
            is AnyTarget, is TargetPlayer, is TargetOpponent, null -> null
        }

    private fun clausesForZone(filter: TargetFilter, zone: Zone): List<GameObjectFilter> =
        (if (filter.isUnion) filter.clauses().filter { it.zone == zone } else listOf(filter)).map { it.baseFilter }

    /**
     * Project [validTargets] (the compacted output of [validateTargets]) back onto
     * [originalTargets] positions, returning a list parallel to [originalTargets] with
     * `null` in slots whose target was dropped by 608.2b validation. Walks both lists
     * in order — [validateTargets] preserves the relative ordering of survivors — so the
     * mapping is unambiguous even when two original targets compare structurally equal.
     */
    fun buildAlignedValidated(
        originalTargets: List<ChosenTarget>,
        validTargets: List<ChosenTarget>
    ): List<ChosenTarget?> {
        var v = 0
        return originalTargets.map { orig ->
            if (v < validTargets.size && validTargets[v] === orig) {
                v++
                orig
            } else {
                null
            }
        }
    }

    /**
     * Find the TargetRequirement that corresponds to a given target index.
     * Requirements are matched to targets in order, with each requirement
     * consuming `count` targets.
     */
    private fun getRequirementForTargetIndex(
        targetIndex: Int,
        requirements: List<TargetRequirement>
    ): TargetRequirement? {
        var idx = 0
        for (req in requirements) {
            val end = idx + req.count
            if (targetIndex in idx until end) return req
            idx = end
        }
        return null
    }
}
