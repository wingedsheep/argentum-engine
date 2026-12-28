package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.EntityMap
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.*
import com.wingedsheep.engine.state.components.combat.*
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.state.components.identity.TeamComponent
import com.wingedsheep.engine.state.components.player.IgnoresStaticEffectsComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ZoneScopedStaticAbility
import com.wingedsheep.sdk.scripting.conditions.AllConditions
import com.wingedsheep.sdk.scripting.conditions.AnyCondition
import com.wingedsheep.sdk.scripting.conditions.Compare
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.conditions.IsNotYourTurn
import com.wingedsheep.sdk.scripting.conditions.IsYourTurn
import com.wingedsheep.sdk.scripting.conditions.NotCondition
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.CardNumericProperty
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Carries a finished projection over to a later state it still describes.
 *
 * Most new states differ from the one before in things no layer reads: a land tapped for mana,
 * damage bookkeeping, a priority pass, an object put on the stack. Projecting each of them from
 * scratch was the engine's largest single source of garbage. The proof that the old answer still
 * holds has two halves:
 *
 *  - [readsOnlyPermanents], judged once per projection: every effect in it is of a kind that depends
 *    on nothing but the permanents, their counters and attachments, and whose turn it is. An effect
 *    that asks anything else (how many cards are in a graveyard, which creatures are tapped or
 *    attacking) means projecting afresh.
 *  - [stillHolds], judged per state: the same permanents in the same order, under the same floating
 *    effects, on the same player's turn, and no permanent changed in a component other than the
 *    [BOOKKEEPING] ones.
 *
 * Both halves list what is known to be harmless, so an effect, filter, duration or component type
 * they haven't heard of costs a projection rather than a wrong answer.
 */
internal object ProjectionReuse {
    /**
     * Project every reused state anyway and fail on a difference. For test runs: set the system
     * property `argentum.verifyProjectionReuse` to `true`. The other answers kept per state (mana
     * sources, card views) are checked the same way under it.
     */
    val verify: Boolean = System.getProperty("argentum.verifyProjectionReuse").toBoolean()

    /** The projection of [state]: the last one made for these entities if it still holds, else a new one. */
    fun projectionOf(state: GameState): ProjectedState {
        val entities = state.entities as? EntityMap ?: return StateProjector().project(state)
        val last = entities.lastProjection
        val projection = if (last != null && last.readsOnlyPermanents && state.stickerSheets.isEmpty() && state.variants == null && stillHolds(last.baseState, state)) {
            last.carriedTo(state).also { if (verify) check(it, StateProjector().project(state)) }
        } else {
            StateProjector().project(state)
        }
        entities.lastProjection = projection
        return projection
    }

    private fun check(reused: ProjectedState, fresh: ProjectedState) {
        check(fresh.readsOnlyPermanents && reused.getAllProjectedValues() == fresh.getAllProjectedValues()) {
            "Reused a projection that no longer holds:\n${reused.getAllProjectedValues()}\nprojected afresh:\n${fresh.getAllProjectedValues()}"
        }
    }

    /**
     * Whether a projection of [state] made from [effects] depends only on its permanents' own
     * characteristics and its floating effects. The caller answers for the parts of a projection
     * that aren't effects.
     */
    fun readsOnlyPermanents(state: GameState, effects: List<ContinuousEffect>): Boolean =
        // Planes and schemes are projected from the command zone, outside the permanent cache key.
        state.variants == null &&
            state.grantedStaticAbilities.isEmpty() &&
            !hasZoneStatics(state) &&
            state.floatingEffects.all { floating ->
                isPlain(floating.duration) && floating.effect.affectedEntities.none { it in state.stack } &&
                    floating.effect.dynamicGroupFilter?.chosenSubtypeKey == null
            } &&
            effects.all { isPlain(it, state) } &&
            attachmentsArePermanents(state) &&
            state.getBattlefield().none { state.getEntity(it)?.has<CantBeBlockedWhilePropertyAtMostComponent>() == true }

    /**
     * "Equipped", "enchanted" and "enchanted creature" read the object at the other end of the
     * attachment, which between a permanent leaving and its attachments coming off isn't one.
     */
    private fun attachmentsArePermanents(state: GameState): Boolean {
        val permanents = state.getBattlefield()
        return permanents.all { id ->
            val container = state.getEntity(id)
            container?.get<AttachmentsComponent>()?.attachedIds?.all { it in permanents } != false &&
                container?.get<AttachedToComponent>()?.targetId?.let { it in permanents } != false
        }
    }

    private fun isPlain(effect: ContinuousEffect, state: GameState): Boolean {
        if (!questionsArePlain(effect, state)) return false
        val source = state.getEntity(effect.sourceId)
        // Without a timestamp of its own a static takes the state's, which every step moves on.
        if (effect.fromStaticAbility && source?.has<TimestampComponent>() != true) return false
        return isPlain(effect.modification, effect.fromStaticAbility) && (effect.affectsFilter?.let(::isPlain) ?: true)
    }

    /**
     * Whether everything [effect] asks of the game (its conditions, the amounts it computes) is
     * answered by permanents. The source answers most of it, so it has to be one itself.
     */
    private fun questionsArePlain(effect: ContinuousEffect, state: GameState): Boolean {
        val conditions = listOfNotNull(effect.sourceCondition, effect.grantCondition)
        val amounts = when (val modification = effect.modification) {
            is Modification.ModifyPowerToughnessDynamic -> listOf(modification.powerBonus, modification.toughnessBonus)
            is Modification.SetPowerToughnessDynamic -> listOfNotNull(modification.power, modification.toughness)
            else -> emptyList()
        }
        if (conditions.isEmpty() && amounts.isEmpty()) return true
        val permanents = state.getBattlefield()
        return effect.sourceId in permanents && (effect.grantedBy == null || effect.grantedBy in permanents) &&
            conditions.all(::isPlain) && amounts.all(::isPlain)
    }

    private fun isPlain(condition: Condition): Boolean = when (condition) {
        // [stillHolds] compares whose turn it is.
        IsYourTurn, IsNotYourTurn -> true
        is Exists -> condition.zone == Zone.BATTLEFIELD && condition.player == Player.You && isPlain(condition.filter)
        is EntityMatches -> when (condition.entity) {
            EffectTarget.Self, EffectTarget.EnchantedPermanent, EffectTarget.EnchantedCreature,
            EffectTarget.EquippedCreature -> isPlain(condition.filter)
            else -> false
        }
        is Compare -> isPlain(condition.left) && isPlain(condition.right)
        is AllConditions -> condition.conditions.all(::isPlain)
        is AnyCondition -> condition.conditions.all(::isPlain)
        is NotCondition -> isPlain(condition.condition)
        else -> false
    }

    private fun isPlain(amount: DynamicAmount): Boolean = when (amount) {
        is DynamicAmount.Fixed -> true
        is DynamicAmount.AggregateBattlefield -> amount.player == Player.You && isPlain(amount.filter) &&
            amount.measure == null && amount.property in PLAIN_PROPERTIES && amount.aggregation in PLAIN_AGGREGATIONS
        is DynamicAmount.EntityProperty ->
            amount.entity == EffectTarget.Self && (amount.numericProperty is EntityNumericProperty.CounterCount ||
                amount.numericProperty == EntityNumericProperty.CounterKindCount)
        else -> false
    }

    private val PLAIN_PROPERTIES = setOf(null, CardNumericProperty.POWER, CardNumericProperty.TOUGHNESS, CardNumericProperty.MANA_VALUE)
    private val PLAIN_AGGREGATIONS = setOf(Aggregation.COUNT, Aggregation.SUM, Aggregation.MAX, Aggregation.MIN)

    private fun isPlain(modification: Modification, fromStaticAbility: Boolean): Boolean = when (modification) {
        is Modification.ModifyPowerToughness, is Modification.SetPowerToughness, is Modification.SetPower,
        is Modification.SetToughness, is Modification.SwitchPowerToughness,
        is Modification.GrantKeyword, is Modification.RemoveKeyword, is Modification.RemoveAllAbilities,
        is Modification.GrantStaticAbility, is Modification.GrantReplacementEffect,
        is Modification.GrantProtectionFromColor, is Modification.GrantProtectionFromCardType,
        is Modification.GrantProtectionFrom, is Modification.GrantHexproofFrom,
        is Modification.ChangeController, is Modification.SetName,
        is Modification.RemoveType, is Modification.RemoveSubtype,
        is Modification.SetCreatureSubtypes, is Modification.SetBasicLandTypes, is Modification.SetCardTypes,
        is Modification.SetAllSubtypes, is Modification.AddColor,
        Modification.SetCantAttack, Modification.SetCantBlock, Modification.SetCantBeBlocked,
        Modification.SetAssignsNoCombatDamage,
        Modification.SetMustAttack, Modification.SetMustBlock, Modification.SetAttacksWithoutTapping,
        Modification.SetLethalDamageByPower, Modification.SetSuspected, Modification.SetCantBeTurnedFaceUp,
        is Modification.CantBeBlockedExceptBy, is Modification.CanOnlyBlockCreaturesWith,
        is Modification.ManaAbilitiesCostLife, is Modification.CanAttackAsThoughHasty, Modification.NoOp -> true
        // [questionsArePlain] has judged what they compute.
        is Modification.ModifyPowerToughnessDynamic, is Modification.SetPowerToughnessDynamic -> true
        is Modification.AddType -> modification.crossZone == null
        is Modification.AddSubtype -> modification.crossZone == null
        is Modification.ChangeColor -> modification.offBattlefield == null
        is Modification.CanBlockAdditional -> modification.dynamicCount == null
        // Reads its source, which is a permanent only while the effect is a static ability's.
        is Modification.ChangeControllerToHolder -> false
        Modification.ChangeControllerToSourceController -> fromStaticAbility
        else -> false
    }

    private fun isPlain(filter: AffectsFilter): Boolean = when (filter) {
        AffectsFilter.Self, AffectsFilter.AllCreatures, AffectsFilter.AllCreaturesYouControl,
        AffectsFilter.AllCreaturesOpponentsControl, is AffectsFilter.SpecificEntities, is AffectsFilter.WithSubtype,
        is AffectsFilter.OtherCreaturesWithSubtype, AffectsFilter.OtherCreaturesYouControl,
        AffectsFilter.AllOtherCreatures, AffectsFilter.AttachedPermanent, AffectsFilter.FaceDownCreatures -> true
        is AffectsFilter.Generic -> isPlain(filter.groupFilter.baseFilter)
        else -> false
    }

    private fun isPlain(filter: GameObjectFilter): Boolean = nestedFilters(filter).all { node ->
        node.statePredicates.all(::isPlain) && node.cardPredicates.all(::isPlain) &&
            (node.controllerPredicate?.let(::isPlain) ?: true)
    }

    private fun isPlain(predicate: StatePredicate): Boolean = when (predicate) {
        StatePredicate.IsEquipped, StatePredicate.IsEnchanted, StatePredicate.IsModified,
        StatePredicate.HasAnyCounter, is StatePredicate.HasCounter,
        StatePredicate.IsFaceDown, StatePredicate.IsFaceUp -> true
        else -> false
    }

    private fun isPlain(predicate: ControllerPredicate): Boolean = when (predicate) {
        ControllerPredicate.ControlledByYou, ControllerPredicate.ControlledByOpponent,
        ControllerPredicate.ControlledByAny, ControllerPredicate.OwnedByYou, ControllerPredicate.OwnedByOpponent -> true
        else -> false
    }

    private fun isPlain(predicate: CardPredicate): Boolean = when (predicate) {
        CardPredicate.IsCreature, CardPredicate.IsLand, CardPredicate.IsArtifact, CardPredicate.IsEnchantment,
        CardPredicate.IsPlaneswalker, CardPredicate.IsPermanent, CardPredicate.IsNonland, CardPredicate.IsNoncreature,
        CardPredicate.IsNonenchantment, CardPredicate.IsNonartifact, CardPredicate.IsBasicLand,
        CardPredicate.IsToken, CardPredicate.IsNontoken, CardPredicate.IsLegendary, CardPredicate.IsNonlegendary,
        CardPredicate.IsSnow, CardPredicate.IsColorless, CardPredicate.IsColored,
        CardPredicate.IsMulticolored, CardPredicate.IsMonocolored,
        is CardPredicate.HasSubtype, is CardPredicate.NotSubtype, is CardPredicate.HasAnyOfSubtypes,
        is CardPredicate.HasBasicLandType, is CardPredicate.HasColor, is CardPredicate.NotColor,
        is CardPredicate.HasKeyword, is CardPredicate.NotKeyword,
        is CardPredicate.PowerAtMost, is CardPredicate.PowerAtLeast, is CardPredicate.PowerEquals,
        is CardPredicate.ToughnessAtMost, is CardPredicate.ToughnessAtLeast, is CardPredicate.ToughnessEquals,
        is CardPredicate.ManaValueEquals, is CardPredicate.ManaValueAtMost, is CardPredicate.ManaValueAtLeast -> true
        is CardPredicate.And -> predicate.predicates.all(::isPlain)
        is CardPredicate.Or -> predicate.predicates.all(::isPlain)
        is CardPredicate.Not -> isPlain(predicate.predicate)
        else -> false
    }

    /** Whether an effect of this [duration] applies for as long as it exists, or depends on permanents alone. */
    private fun isPlain(duration: Duration): Boolean = when (duration) {
        Duration.EndOfTurn, Duration.UntilYourNextTurn, Duration.EndOfYourNextTurn, Duration.EndOfNextTurn, Duration.EndOfYourNextUpkeep,
        Duration.UntilYourNextUpkeep, Duration.UntilNextEndStep, Duration.UntilTurnedFaceDown,
        Duration.EndOfCombat, Duration.Permanent, is Duration.WhileSourceOnBattlefield,
        is Duration.WhileYouControlSource, Duration.WhileControlledByController,
        Duration.EndOfAffectedControllersNextTurn, is Duration.WhileAffectedHasCounter -> true
        else -> false
    }

    /**
     * Whether a [readsOnlyPermanents] projection of [before] is also the projection of [now]: that
     * [now] still reads only permanents, and that they are the same ones with the same
     * characteristics.
     */
    private fun stillHolds(before: GameState, now: GameState): Boolean {
        if (now.grantedStaticAbilities.isNotEmpty()) return false
        if (now.floatingEffects !== before.floatingEffects && now.floatingEffects != before.floatingEffects) return false
        if (now.floatingEffects.isNotEmpty() && now.stack !== before.stack &&
            now.floatingEffects.any { floating -> floating.effect.affectedEntities.any { it in now.stack } }) return false
        if (now.activePlayerId != before.activePlayerId || now.turnOrder != before.turnOrder) return false
        if (now.zones !== before.zones || now.entities !== before.entities) {
            if (!now.keepsBattlefieldOf(before)) return false
            val permanents = now.getBattlefield()
            for (id in permanents) if (!sameCharacteristics(before.getEntity(id), now.getEntity(id))) return false
            for (id in now.turnOrder) {
                if (before.getEntity(id)?.get<TeamComponent>() != now.getEntity(id)?.get<TeamComponent>()) return false
                if (before.getEntity(id)?.get<IgnoresStaticEffectsComponent>() !=
                    now.getEntity(id)?.get<IgnoresStaticEffectsComponent>()) return false
            }
            if (hasZoneStatics(now)) return false
        }
        return true
    }

    private fun sameCharacteristics(before: ComponentContainer?, now: ComponentContainer?): Boolean =
        before === now || before != null && now != null && now.components.sameExcept(before.components, BOOKKEEPING)

    /** Whether some card has a static ability that functions where it is, off the battlefield (Anger). */
    private fun hasZoneStatics(state: GameState): Boolean {
        for (zone in ZoneScopedStaticAbility.PLAYER_ZONES) for (player in state.turnOrder) {
            for (id in state.getZone(player, zone)) {
                if (state.getEntity(id)?.has<ZoneStaticEffectsComponent>() == true) return true
            }
        }
        return false
    }

    /**
     * Components of a permanent that record what has happened to it. No layer reads one except to
     * answer an effect's question, and a board with such an effect isn't [readsOnlyPermanents].
     */
    private val BOOKKEEPING: Set<Class<*>> = setOf(
        TappedComponent::class.java, HasBecomeTappedComponent::class.java, EntryTapStateComponent::class.java,
        UntapCountComponent::class.java, AbilityActivatedThisTurnComponent::class.java,
        SummoningSicknessComponent::class.java, EnteredThisTurnComponent::class.java,
        TargetedByControllerThisTurnComponent::class.java,
        DamageComponent::class.java, DamageDealtThisTurnComponent::class.java, HasDealtDamageComponent::class.java,
        WasDealtDamageThisTurnComponent::class.java, DamagedBySourcesThisTurnComponent::class.java,
        DamageDealtByPlayersThisTurnComponent::class.java, DamageDealtToCreaturesThisTurnComponent::class.java,
        DealtDamageToThisGameComponent::class.java, DealtCombatDamageToPlayersThisTurnComponent::class.java,
        AttackingComponent::class.java, AttackedThisCombatComponent::class.java, TimesAttackedThisTurnComponent::class.java,
        BlockingComponent::class.java, BlockedComponent::class.java, BlockedThisCombatComponent::class.java,
        BlockedThisTurnComponent::class.java, BlockersThisCombatComponent::class.java,
        DamageAssignmentComponent::class.java, FirstStrikeStepAssignerComponent::class.java,
        ReceivedCountersThisTurnComponent::class.java, RevealedToComponent::class.java,
        // When it entered, not the [TimestampComponent] that orders its effects.
        BattlefieldEntryTimestampComponent::class.java,
        CombatPartnersThisCombatComponent::class.java, CombatPartnersThisTurnComponent::class.java,
    )
}
