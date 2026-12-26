package com.wingedsheep.engine.handlers.predicates

import com.wingedsheep.engine.mechanics.targeting.ControllerProtection
import com.wingedsheep.engine.mechanics.targeting.TypeQualityProtection
import com.wingedsheep.engine.mechanics.targeting.ColorProtection
import com.wingedsheep.engine.mechanics.targeting.PlayerProtectionRules
import com.wingedsheep.engine.mechanics.targeting.PlayerTargetRestriction
import com.wingedsheep.engine.mechanics.targeting.SourceKindProtection
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.GainedEnchantRestrictionComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOpponent
import com.wingedsheep.sdk.scripting.targets.TargetOther
import com.wingedsheep.sdk.scripting.targets.TargetPlayer
import com.wingedsheep.sdk.scripting.targets.TargetRequirement

/**
 * The one reading of an Aura's printed "Enchant …" restriction (CR 303.4a) against a would-be host.
 *
 * Only the requirement's *filter* is evaluated — never targeting legality — because both callers
 * ask about an Aura that isn't being cast: the enchant state-based action (CR 704.5m, an attached
 * Aura isn't re-targeted, so hexproof/shroud don't dislodge it) and `CardPredicate.CouldAttachTo`
 * ("an Aura card that could enchant it" — an Aura put onto the battlefield doesn't target,
 * CR 303.4f).
 */
object EnchantRestriction {

    /**
     * The printed enchant ability of [auraCard] in the words [auraId] has on the battlefield, or will
     * have there (CR 612.2, 614.12). Null when it isn't an Aura, or has no enchant ability.
     */
    fun requirementOf(state: GameState, auraId: EntityId, auraCard: CardComponent, cardRegistry: CardRegistry?): TargetRequirement? {
        val printed = cardRegistry?.getCard(auraCard.cardDefinitionId)?.script?.auraTarget ?: return null
        return TextChanges.forSpell(state, auraId)?.let(printed::applyTextReplacement) ?: printed
    }

    /**
     * The battlefield filter behind an Aura's `auraTarget`, or null when the requirement isn't one
     * that can be checked against a permanent host (an "enchant player" requirement, say).
     */
    fun filterOf(requirement: TargetRequirement): TargetFilter? = when (requirement) {
        is TargetObject -> requirement.filter
        // "Enchant another …" — the distinctness rule is targeting-only; the filter is the base's.
        is TargetOther -> filterOf(requirement.baseRequirement)
        else -> null
    }

    /**
     * Whether the Aura [auraId] could legally be attached to [hostId]: the host satisfies its printed
     * enchant restriction **and** doesn't have protection from one of the Aura's colors (CR 702.16c —
     * a permanent with protection can't be enchanted by Auras with that quality). The one question
     * behind "an Aura card that could enchant it" and an effect that names an Aura's host
     * (`MoveCollectionEffect.attachTo`): an Aura that fails it stays where it is (CR 303.4i) rather
     * than attaching and then being put into the graveyard. Fails closed (false) when the restriction
     * can't be judged.
     *
     * [hostZone] is the zone the host is asked about in, the battlefield unless the Aura is being
     * attached to a card elsewhere ("enchant instant card in a graveyard").
     */
    fun couldAttach(
        state: GameState,
        projected: ProjectedState,
        predicateEvaluator: PredicateEvaluator,
        cardRegistry: CardRegistry,
        auraId: EntityId,
        auraCard: CardComponent,
        hostId: EntityId,
        controllerId: EntityId,
        hostZone: Zone = Zone.BATTLEFIELD
    ): Boolean {
        if (hostId in state.turnOrder) {
            return couldEnchantPlayer(state, predicateEvaluator, cardRegistry, auraId, auraCard, hostId, controllerId)
        }
        if (!hostAllowsAura(state, projected, predicateEvaluator, auraId, hostId)) return false
        val gained = gainedRestrictionAdmits(state, projected, predicateEvaluator, auraId, hostId, controllerId)
        if (gained != null) {
            if (!gained) return false
        } else {
            val requirement = if (state.getEntity(auraId)?.has<com.wingedsheep.engine.mechanics.BestowedComponent>() == true) {
                if (!projected.hasKeyword(auraId, com.wingedsheep.engine.mechanics.BestowCasts.ENCHANT_CREATURE)) return false
                com.wingedsheep.engine.mechanics.BestowCasts.enchantCreature
            } else requirementOf(state, auraId, auraCard, cardRegistry) ?: return false
            if (hostSatisfies(state, projected, predicateEvaluator, requirement, hostId, controllerId, auraId, hostZone) != true) {
                return false
            }
        }
        return !hostProtectedFromAttachment(state, projected, auraId, auraCard, hostId)
    }

    /**
     * Whether the Aura [auraId] could legally enchant the **player** [playerId] — an "Enchant player"
     * / "Enchant opponent" Aura (a Curse) put onto the battlefield attached to a player (Curse of
     * Misfortunes; one that fails stays where it is, CR 303.4i). The player must still be in the game, the printed requirement must be
     * a player one ("opponent" is relative to [controllerId], the player who will control the Aura),
     * its candidate restriction must hold, and the player mustn't have protection from the Aura
     * (CR 702.16c). Hexproof and shroud don't matter: nothing is targeted.
     */
    fun couldEnchantPlayer(
        state: GameState,
        predicateEvaluator: PredicateEvaluator,
        cardRegistry: CardRegistry,
        auraId: EntityId,
        auraCard: CardComponent,
        playerId: EntityId,
        controllerId: EntityId
    ): Boolean {
        if (playerId !in state.activePlayers) return false
        val restriction = when (val requirement = requirementOf(state, auraId, auraCard, cardRegistry)) {
            is TargetPlayer -> requirement.restriction
            is TargetOpponent -> if (!state.isOpponentOf(playerId, controllerId)) return false else requirement.restriction
            else -> return false
        }
        if (PlayerProtectionRules.isProtectedFromSource(state, playerId, auraId, controllerId, predicateEvaluator)) return false
        return PlayerTargetRestriction.isSatisfied(
            state, restriction, playerId, controllerId, auraId, predicateEvaluator = predicateEvaluator)
    }

    /**
     * The verdict of an enchant ability the Aura *gained* in place of its printed one
     * ([GainedEnchantRestrictionComponent] — Animate Dead's "enchant creature put onto the
     * battlefield with this Aura"), or null when the Aura has none and its printed `auraTarget`
     * still rules. The host must be on the battlefield and match the gained filter — and, when the
     * ability names particular objects, be the very object recorded (CR 400.7: one that left and
     * returned is a new object).
     */
    fun gainedRestrictionAdmits(
        state: GameState,
        projected: ProjectedState,
        predicateEvaluator: PredicateEvaluator,
        auraId: EntityId,
        hostId: EntityId,
        controllerId: EntityId
    ): Boolean? {
        val gained = state.getEntity(auraId)?.get<GainedEnchantRestrictionComponent>() ?: return null
        if (hostId !in state.getBattlefield()) return false
        if (gained.hosts != null && gained.hosts.none { it.entityId == hostId && state.isCurrentObject(it) }) return false
        return predicateEvaluator.matches(
            state, projected, hostId, gained.filter, PredicateContext(controllerId = controllerId, sourceId = auraId)
        )
    }

    /** Host-side prohibitions, shared by targeting, entry, reattachment, and state-based actions. */
    fun hostAllowsAura(
        state: GameState,
        projected: ProjectedState,
        predicateEvaluator: PredicateEvaluator,
        auraId: EntityId,
        hostId: EntityId
    ): Boolean {
        if (projected.hasKeyword(hostId, com.wingedsheep.sdk.core.AbilityFlag.CANT_BE_ENCHANTED)) return false
        return sourceRestrictionsAllowAura(state, projected, predicateEvaluator, auraId, hostId)
    }

    /** Source-aware restrictions apply to existing attachments as well as new ones. */
    fun sourceRestrictionsAllowAura(
        state: GameState,
        projected: ProjectedState,
        predicateEvaluator: PredicateEvaluator,
        auraId: EntityId,
        hostId: EntityId
    ): Boolean {
        return projected.getProjectedValues(hostId)?.enchantmentRestrictions.orEmpty().none { restriction ->
            if (!restriction.survivesSourceAbilityRemoval && projected.hasLostAllAbilities(restriction.sourceId)) false
            else if (restriction.exceptSource && restriction.sourceId == auraId) false
            else {
                val controller = projected.getController(restriction.sourceId)
                    ?: state.getEntity(restriction.sourceId)?.get<com.wingedsheep.engine.state.components.identity.ControllerComponent>()?.playerId
                    ?: return@none false
                predicateEvaluator.matches(state, projected, auraId, restriction.auras,
                    PredicateContext(controllerId = controller, sourceId = restriction.sourceId))
            }
        }
    }

    /**
     * True when [hostId] has protection from one of the attachment's colors, CR 702.16c/d. The
     * attachment's colors are its projected ones while it is on the battlefield, else its card's
     * (an Aura about to enter from a library or exile).
     *
     * [alreadyAttached] asks the state-based-action question (CR 704.5m/n) about an attachment that
     * is already on [hostId]: there, a color protection whose every granting effect spares it
     * ([com.wingedsheep.sdk.scripting.ProtectionSpares] — the Ward cycle's "This effect doesn't
     * remove this Aura", Spectra Ward's "doesn't remove Auras") doesn't remove it. The sparing is
     * per effect: the same protection from any other source still does. Attaching anew (targeting,
     * entering, moving) never consults the sparing — the protected permanent still can't *become*
     * enchanted by an Aura with the quality.
     */
    fun hostProtectedFromAttachment(
        state: GameState,
        projected: ProjectedState,
        attachmentId: EntityId,
        attachmentCard: CardComponent,
        hostId: EntityId,
        alreadyAttached: Boolean = false
    ): Boolean {
        if (projected.hasKeyword(hostId, ColorProtection.PROTECTION_FROM_EVERYTHING)) return true
        val battlefield = attachmentId in state.getBattlefield()
        val types = if (battlefield) projected.getTypes(attachmentId) else attachmentCard.typeLine.cardTypes.map { it.name }.toSet()
        if (types.any { projected.hasKeyword(hostId, "PROTECTION_FROM_CARDTYPE_$it") }) return true
        val subtypes = if (battlefield) projected.getSubtypes(attachmentId) else attachmentCard.typeLine.subtypes.map { it.value }.toSet()
        val supertypes = if (battlefield) projected.getSupertypes(attachmentId) else attachmentCard.typeLine.supertypes.map { it.name }.toSet()
        if (TypeQualityProtection.matchedQuality(projected, hostId, subtypes, supertypes, types) != null) return true
        // An Aura or Equipment that was cast this turn (CR 702.16c/d) — Emrakul, the World Anew.
        if (SourceKindProtection.isProtectedFromObject(state, hostId, attachmentId)) return true
        // An attached creature an opponent controls, against "from creatures your opponents control".
        val attachmentControllerNow = projected.getController(attachmentId)
            ?: state.getEntity(attachmentId)?.get<com.wingedsheep.engine.state.components.identity.ControllerComponent>()?.playerId
        if (com.wingedsheep.engine.mechanics.targeting.OpponentCardTypeProtection.matchedType(
                state, projected, hostId, types, attachmentControllerNow
            ) != null
        ) return true
        if (ControllerProtection.matchedQuality(state, projected, hostId, attachmentControllerNow) != null) return true
        val colors: Set<String> = projected.colorsOf(attachmentId)
        // A colorless attachment meets protection from colorless (CR 105.2c, 702.16c/d).
        if (colors.isEmpty()) return projected.hasKeyword(hostId, ColorProtection.PROTECTION_FROM_COLORLESS)
        // A multicolored attachment meets protection from multicolored (CR 105.2b).
        if (colors.size >= 2 && projected.hasKeyword(hostId, ColorProtection.PROTECTION_FROM_MULTICOLORED)) return true
        val isAura = "Aura" in subtypes
        return Color.entries.any { color ->
            val keyword = "PROTECTION_FROM_${color.name}"
            color.name in colors && if (alreadyAttached && battlefield) {
                projected.protectionRemovesAttachment(hostId, keyword, attachmentId, isAura)
            } else {
                projected.hasKeyword(hostId, keyword)
            }
        }
    }

    /**
     * Whether [hostId] satisfies [requirement], with "you" in the restriction meaning
     * [controllerId] (the Aura's controller, or the player who would put it onto the battlefield).
     * Null when the requirement can't be judged against a permanent at all — callers decide
     * whether that fails open (the SBA) or closed (a search filter).
     */
    fun hostSatisfies(
        state: GameState,
        projected: ProjectedState,
        predicateEvaluator: PredicateEvaluator,
        requirement: TargetRequirement,
        hostId: EntityId,
        controllerId: EntityId,
        auraId: EntityId?,
        hostZone: Zone = Zone.BATTLEFIELD
    ): Boolean? {
        val filter = filterOf(requirement) ?: return null
        // A cross-zone union requirement is satisfied by any one clause; only the clauses scoped to
        // [hostZone] can describe the host. Usually that is the battlefield — and "an Aura card
        // that could enchant it" asks the battlefield question even of a host that has since left
        // — but the enchant state-based action also asks it of a card an Aura enchants in another
        // zone ("Enchant creature card in a graveyard", Animate Dead; CR 303.4a).
        val clauses = filter.clauses().filter { it.zone == hostZone }
        if (clauses.isEmpty()) return null
        val context = PredicateContext(controllerId = controllerId, sourceId = auraId)
        return clauses.any {
            predicateEvaluator.matches(state, projected, hostId, it.baseFilter, context)
        }
    }

    /** The zone [entityId] is in right now — the battlefield, or the card zone it actually sits in. */
    fun zoneOf(state: GameState, entityId: EntityId): Zone? {
        if (entityId in state.getBattlefield()) return Zone.BATTLEFIELD
        val key = state.logicalZone(entityId) ?: return null
        return key.zoneType.takeIf { entityId in state.getZone(key) }
    }
}
