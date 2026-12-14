package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.layers.LayerTimestamps
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.Sublayer
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.EmblemSourceComponent
import com.wingedsheep.engine.state.components.identity.EmblemActivatedAbilityComponent
import com.wingedsheep.engine.state.components.identity.EmblemOwnedActivatedAbilityComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.engine.state.components.identity.EmblemStaticAbilityComponent
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.effects.CreatePermanentEmblemEffect
import kotlin.reflect.KClass

/**
 * Executor for [CreatePermanentEmblemEffect].
 *
 * Static-ability emblems are modeled as a set of [Duration.Permanent] floating effects whose
 * source is a synthetic "emblem" entity carrying the controller and any chosen creature type.
 * The synthetic source is placed in [GameState.entities] but never registered in a zone, so it
 * stays inert except as a target for filter resolution. Each modification (P/T bonus, granted
 * keywords) becomes its own floating effect with a `dynamicGroupFilter` so the projector
 * re-evaluates the affected entities every projection — letting later-entering creatures pick
 * up the bonus automatically.
 */
class CreatePermanentEmblemExecutor : EffectExecutor<CreatePermanentEmblemEffect> {

    override val effectType: KClass<CreatePermanentEmblemEffect> = CreatePermanentEmblemEffect::class

    override fun execute(
        state: GameState,
        effect: CreatePermanentEmblemEffect,
        context: EffectContext
    ): EffectResult {
        val controllerId = context.controllerId

        // Resolve the chosen creature type (if the filter references one) so we can both
        // attach it to the synthetic source and weave it into the badge description.
        val chosenType = if (effect.groupFilter.chosenSubtypeKey != null) {
            context.chosenCreatureType
                ?: return EffectResult.error(
                    state,
                    "Emblem references chosenSubtypeKey but no creature type was chosen"
                )
        } else null

        val sourceName = context.sourceId
            ?.let { state.getEntity(it)?.get<CardComponent>()?.name }
            ?: "Emblem"
        val resolvedDescription = chosenType
            ?.let { effect.emblemDescription.replace("the chosen type", it) }
            ?: effect.emblemDescription

        // Build the synthetic emblem source entity. It carries the controller (so "you control"
        // filters resolve correctly), the chosen creature type (so chosenSubtypeKey filters
        // find a CastChoicesComponent), and an EmblemSourceComponent that lets the
        // client transformer surface a badge on the controller's player effects panel.
        val (emblemId, stateWithId) = state.newEntity()
        var emblemContainer: ComponentContainer = ComponentContainer.EMPTY
            .with(ControllerComponent(controllerId))
            .with(
                EmblemSourceComponent(
                    sourceName = sourceName,
                    description = resolvedDescription,
                    // The creating object's battlefield visit, so the emblem's "cards exiled with
                    // <creator>" reads that visit's pile.
                    creatorId = context.sourceId,
                    creatorEntryTimestamp = context.sourceBattlefieldTimestamp
                        ?: context.sourceId?.let {
                            state.getEntity(it)?.get<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()?.timestamp
                        },
                )
            )
        if (chosenType != null) {
            emblemContainer = emblemContainer.withCastChoice(
                ChoiceSlot.CREATURE_TYPE, ChoiceValue.TextChoice(chosenType)
            )
        }
        if (effect.grantedActivatedAbilities.isNotEmpty()) {
            emblemContainer = emblemContainer.with(
                EmblemActivatedAbilityComponent(effect.groupFilter, effect.grantedActivatedAbilities)
            )
        }
        // Statics the emblem has itself (Tamiyo's "You may cast spells from your hand without
        // paying their mana costs") rather than grants to a group.
        if (effect.ownedStaticAbilities.isNotEmpty()) {
            emblemContainer = emblemContainer.with(
                EmblemStaticAbilityComponent(effect.ownedStaticAbilities)
            )
        }

        // Activated abilities the emblem has itself (Karn, Living Legacy's "Tap an untapped artifact
        // you control: This emblem deals 1 damage to any target."). The activation pipeline names,
        // prices and validates its source through a CardComponent, so the emblem gets one with no
        // types, colors or mana cost (CR 114.3); its definition id resolves to no card, so no
        // printed ability is ever read off it.
        if (effect.ownedActivatedAbilities.isNotEmpty()) {
            emblemContainer = emblemContainer
                .with(EmblemOwnedActivatedAbilityComponent(effect.ownedActivatedAbilities))
                .with(
                    CardComponent(
                        cardDefinitionId = "$EMBLEM_DEFINITION_PREFIX$sourceName",
                        name = "$sourceName emblem",
                        manaCost = ManaCost.ZERO,
                        typeLine = TypeLine(cardTypes = emptySet()),
                        oracleText = resolvedDescription,
                    )
                )
        }

        // Replacement effects the emblem has itself (Serra the Benevolent's "If you control a
        // creature, damage that would reduce your life total to less than 1 reduces it to 1
        // instead."), read beside the battlefield through GameState.emblemReplacementHolders.
        if (effect.ownedReplacementEffects.isNotEmpty()) {
            emblemContainer = emblemContainer.with(
                ReplacementEffectSourceComponent(effect.ownedReplacementEffects)
            )
        }

        // The emblem's timestamp orders the abilities it grants against a "loses all abilities" effect.
        var newState = LayerTimestamps.renew(stateWithId.withEntity(emblemId, emblemContainer), emblemId)
        val emblemContext = context.copy(sourceId = emblemId)

        // Power/toughness modification (Layer 7c).
        if (effect.powerBonus != 0 || effect.toughnessBonus != 0) {
            newState = newState.addFloatingEffect(
                layer = Layer.POWER_TOUGHNESS,
                modification = SerializableModification.ModifyPowerToughness(
                    powerMod = effect.powerBonus,
                    toughnessMod = effect.toughnessBonus
                ),
                affectedEntities = emptySet(),
                duration = Duration.Permanent,
                context = emblemContext,
                sublayer = Sublayer.MODIFICATIONS,
                dynamicGroupFilter = effect.groupFilter
            )
        }

        // One floating effect per granted keyword (Layer 6 — abilities).
        for (keyword in effect.grantedKeywords) {
            newState = newState.addFloatingEffect(
                layer = Layer.ABILITY,
                modification = SerializableModification.GrantKeyword(keyword),
                affectedEntities = emptySet(),
                duration = Duration.Permanent,
                context = emblemContext,
                dynamicGroupFilter = effect.groupFilter
            )
        }

        // An owned "<group> have ward <cost>" static triggers through BattlefieldStaticsIndex, which
        // reads the emblem's EmblemStaticAbilityComponent; the WARD keyword it shows on the group is
        // projected here, as GrantWard's own layer-6 conversion does for a printed grant.
        for (ability in effect.ownedStaticAbilities) {
            if (ability !is GrantWard || ability.filter.scope !is Scope.Battlefield) continue
            newState = newState.addFloatingEffect(
                layer = Layer.ABILITY,
                modification = SerializableModification.GrantKeyword(Keyword.WARD.name),
                affectedEntities = emptySet(),
                duration = Duration.Permanent,
                context = emblemContext,
                dynamicGroupFilter = ability.filter
            )
        }

        // An owned "<group> get +X/+X for each …" (Ellywick Tumblestrum's emblem) is a layer-7c
        // modification whose amount is re-read every projection with the emblem as its source, so
        // "you" is the emblem's controller and the bonus follows the count as it changes.
        for (ability in effect.ownedStaticAbilities) {
            if (ability !is GrantDynamicStats) continue
            newState = newState.addFloatingEffect(
                layer = Layer.POWER_TOUGHNESS,
                modification = SerializableModification.ModifyPowerToughnessDynamic(
                    powerBonus = ability.powerBonus,
                    toughnessBonus = ability.toughnessBonus
                ),
                affectedEntities = emptySet(),
                duration = Duration.Permanent,
                context = emblemContext,
                sublayer = Sublayer.MODIFICATIONS,
                dynamicGroupFilter = ability.filter
            )
        }

        return EffectResult.success(newState)
    }
}

/** Prefix of a synthetic emblem's card-definition id; never the name of a registered card. */
internal const val EMBLEM_DEFINITION_PREFIX = "emblem:"
