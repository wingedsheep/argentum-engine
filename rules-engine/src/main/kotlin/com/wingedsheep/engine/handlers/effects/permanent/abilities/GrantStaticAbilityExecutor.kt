package com.wingedsheep.engine.handlers.effects.permanent.abilities

import com.wingedsheep.engine.core.StaticAbilityGrantedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.event.GrantedStaticAbility
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ResolutionFilterBaker
import com.wingedsheep.engine.mechanics.layers.isSourceKeyed
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.AttackTax
import com.wingedsheep.sdk.scripting.BlockTax
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.PlayFromTopWithAlternativeCost
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.SuppressTargetingKeywordForGroup
import com.wingedsheep.sdk.scripting.effects.GrantStaticAbilityEffect
import kotlin.reflect.KClass

/**
 * Executor for [GrantStaticAbilityEffect].
 * "Target creature gains '[static ability]' until end of turn"
 *
 * Adds the static ability to [GameState.grantedStaticAbilities], where the relevant
 * point-of-use checks (e.g. combat blocker validation for
 * [com.wingedsheep.sdk.scripting.CantBeBlockedByMoreThan]) consult it alongside the
 * creature's printed static abilities. Mirrors [GrantTriggeredAbilityExecutor].
 */
class GrantStaticAbilityExecutor : EffectExecutor<GrantStaticAbilityEffect> {

    override val effectType: KClass<GrantStaticAbilityEffect> =
        GrantStaticAbilityEffect::class

    override fun execute(
        state: GameState,
        effect: GrantStaticAbilityEffect,
        context: EffectContext
    ): EffectResult {
        // A "for as long as …" that is over before it begins does nothing (CR 611.2b).
        if (context.sourceReferenceLost && effect.duration.isSourceKeyed()) return EffectResult.success(state)
        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.error(state, "No valid target for static ability grant")

        state.getEntity(targetId)
            ?: return EffectResult.error(state, "Target no longer exists")

        val ability = bakeResolutionPlayers(effect.ability, context, state)

        // A *player* may hold a grant. Some static abilities describe a rule about the game rather
        // than about an object — High Tide's "until end of turn, whenever a player taps an Island
        // for mana, that player adds an additional {U}" — and a spell has no permanent to anchor
        // one to. The holder then only supplies the "you" of any controller predicate in the
        // static's own filters; it is not the thing the static acts on.
        if (state.turnOrder.contains(targetId)) {
            // A declaration can happen long after the activation that set X has left the stack.
            val held = if (ability is BlockTax && ability.amountPerBlocker == DynamicAmount.XValue) {
                ability.copy(amountPerBlocker = DynamicAmount.Fixed(context.xValue ?: 0))
            } else if (ability is AttackTax && ability.amountPerAttacker == DynamicAmount.XValue) {
                ability.copy(amountPerAttacker = DynamicAmount.Fixed(context.xValue ?: 0))
            } else if (ability is SuppressTargetingKeywordForGroup) {
                // Autumn Willow: "this creature" is the ability's source, but read off the grant
                // later it would name the player holding it. Gone already, there is nothing to free.
                val pinned = ResolutionFilterBaker.pinSource(ability.filter.baseFilter, context, state)
                    ?: return EffectResult.success(state)
                ability.copy(filter = ability.filter.copy(baseFilter = pinned))
            } else ability
            return EffectResult.success(
                state.copy(
                    grantedStaticAbilities = state.grantedStaticAbilities + GrantedStaticAbility(
                        entityId = targetId,
                        ability = held,
                        duration = effect.duration,
                        startsAfterTurn = state.turnNumber.takeIf {
                            effect.duration == com.wingedsheep.sdk.scripting.Duration.DuringAffectedPlayersNextTurn
                        },
                        sourceId = context.sourceId,
                        // A restriction granted to an opponent inside a player loop protects the
                        // effect's controller. The opponent is the holder for the turn duration.
                        controllerId = if (held is com.wingedsheep.sdk.scripting.CantAttackYou && !effect.gainsAbility)
                            context.effectControllerId ?: context.controllerId else context.controllerId
                    )
                ),
                listOf(StaticAbilityGrantedEvent(targetId))
            )
        }

        state.getEntity(targetId)?.get<CardComponent>()
            ?: return EffectResult.error(state, "Target is not a card")
        // Battlefield permanents are the common case, but a static ability can also be handed to a
        // *card* — "creature cards in your graveyard gain 'You may cast this card from your
        // graveyard' until end of turn" (Case of the Uneaten Feast). The graveyard-cast read sites
        // treat a grant anchored to a graveyard card as that card's own permission, so the grant
        // has to be allowed to land there. Anywhere else is still rejected.
        val onBattlefield = state.getBattlefield().contains(targetId)
        val inAGraveyard = state.zones.any { (key, ids) ->
            key.zoneType == Zone.GRAVEYARD && targetId in ids
        }
        if (!onBattlefield && !inAGraveyard) {
            return EffectResult.error(state, "Target is not on the battlefield or in a graveyard")
        }

        val grant = GrantedStaticAbility(
            entityId = targetId,
            ability = ability,
            duration = effect.duration,
            sourceId = context.sourceId,
            // Inside a player loop the "you" of the ability is the player it has reached ("can't attack
            // you", Chaos Dragon), but the goader is still the controller of the effect (CR 701.15a).
            controllerId = if (ability is com.wingedsheep.sdk.scripting.Goaded) context.effectControllerId ?: context.controllerId
                else context.controllerId,
            whileControlledBy = when (effect.duration) {
                Duration.WhileControlledByController -> state.projectedState.getController(targetId)
                is Duration.WhileYouControlSource, is Duration.WhileYouControlSourceAndSourceTapped -> context.effectControllerId
                else -> null
            },
            // A permanent that gains a static ability has it like a printed one: its layer-system
            // half is projected (see GrantedStaticAbility.layerTimestamp). Point-of-use readers
            // keep consulting the record for the halves that never lower to a continuous effect.
            // A graveyard card's grant is dated too, so a later "Cards in graveyards lose all
            // abilities" takes it (CR 613.7).
            layerTimestamp = state.timestamp,
            isAbility = effect.gainsAbility
        )

        val newState = state.copy(
            grantedStaticAbilities = state.grantedStaticAbilities + grant
        ).tick()

        return EffectResult.success(newState, listOf(StaticAbilityGrantedEvent(targetId)))
    }

    /**
     * Freeze player references that only the resolving context can answer into concrete ids
     * (see [ResolutionFilterBaker]) — the grant's filters are read later, at block declaration,
     * where the pipeline's stored choices and the ability's targets are gone. Extend the `when`
     * below when another granted static carries a player-scoped filter.
     */
    private fun bakeResolutionPlayers(
        ability: StaticAbility,
        context: EffectContext,
        state: GameState
    ): StaticAbility = when (ability) {
        is CantBeBlockedIfDefenderControls -> {
            // Capture the pipeline choice before it leaves scope. Use a regular keyword
            // whenever one exists so type-specific suppression and keyword loss work too.
            val filter = ability.permanentFilter
            val predicates = filter.cardPredicates.map {
                if (it is CardPredicate.HasSubtypeFromVariable) {
                    context.pipeline.chosenValues[it.variableName]?.let { name -> CardPredicate.HasSubtype(Subtype(name)) } ?: it
                } else it
            }
            val type = predicates.filterIsInstance<CardPredicate.HasSubtype>().singleOrNull()?.subtype
            val prefix = if (CardPredicate.IsSnow in predicates) "SNOW_" else ""
            val keyword = if (ability.landwalk && type != null) Keyword.LANDWALK.firstOrNull {
                it.name == "$prefix${type.value.uppercase()}WALK"
            } else null
            if (keyword != null) GrantKeyword(keyword, ability.filter)
            else ability.copy(permanentFilter = filter.copy(cardPredicates = predicates))
        }
        is com.wingedsheep.sdk.scripting.ReplaceLandManaColor -> {
            val chosen = context.chosenColor
            if (ability.coloredOnly && ability.produces == null && chosen != null) {
                ability.copy(produces = com.wingedsheep.sdk.core.ManaSymbol.Colored(chosen))
            } else ability
        }
        is com.wingedsheep.sdk.scripting.CantAttackYou ->
            ability.copy(filter = ResolutionFilterBaker.bake(ability.filter, context, state))
        is com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith ->
            ability.copy(blockerFilter = ResolutionFilterBaker.bake(ability.blockerFilter, context, state))
        is CantBeBlockedBy -> {
            val baked = ResolutionFilterBaker.bake(ability.blockerFilter, context, state)
            if (baked == ability.blockerFilter) ability else ability.copy(blockerFilter = baked)
        }
        // Xanathar, Guild Kingpin: "their library" is the target opponent, fixed as the grant resolves.
        is LookAtTopOfLibrary -> {
            val baked = ResolutionFilterBaker.bakePlayer(ability.libraryOwner, context, state)
            if (baked == ability.libraryOwner) ability else ability.copy(libraryOwner = baked)
        }
        is PlayFromTopWithAlternativeCost -> {
            val baked = ResolutionFilterBaker.bakePlayer(ability.libraryOwner, context, state)
            if (baked == ability.libraryOwner) ability else ability.copy(libraryOwner = baked)
        }
        // Pin the graveyard's owner, leaving the cards available there live until cast time.
        is MayCastFromGraveyard -> {
            val filter = ResolutionFilterBaker.bake(ability.filter, context, state)
            if (filter == ability.filter) ability else ability.copy(filter = filter)
        }
        // Sen Triplets: "that player's hand" is the target opponent, fixed as the grant resolves.
        is com.wingedsheep.sdk.scripting.PlayFromHandOf -> {
            val baked = ResolutionFilterBaker.bakePlayer(ability.handOwner, context, state)
            if (baked == ability.handOwner) ability else ability.copy(handOwner = baked)
        }
        is SuppressTargetingKeywordForGroup -> {
            val baked = ResolutionFilterBaker.bake(ability.filter, context, state)
            if (baked == ability.filter) ability else ability.copy(filter = baked)
        }
        // Vines of Vastwood: "spells and abilities your opponents control can't target that
        // creature this turn" — a lock the caster holds, pinned to the creature the spell targeted.
        // The spell (and its targets) are gone by the time a later spell picks targets.
        is CardsInZonesCantBeTargeted -> {
            val baked = ResolutionFilterBaker.bake(ability.filter, context, state)
            if (baked == ability.filter) ability else ability.copy(filter = baked)
        }
        else -> ability
    }
}
