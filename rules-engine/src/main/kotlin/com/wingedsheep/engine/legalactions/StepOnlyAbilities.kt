package com.wingedsheep.engine.legalactions

import com.wingedsheep.engine.legality.LegalityKernel
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.EmblemActivatedAbilityComponent
import com.wingedsheep.engine.state.components.identity.EmblemOwnedActivatedAbilityComponent
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.HasAbilitiesOfChosenLinkedExiledCard
import com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards
import com.wingedsheep.sdk.scripting.StaticAbility

/**
 * The state-only half of [PriorityAction.onlyThisStep]: could a player have an ability that can be
 * activated in one step alone, without enumerating what they can do?
 */
internal object StepOnlyAbilities {

    /**
     * Whether [playerId] may have an ability only usable in [step] ([LegalityKernel.usableOnlyIn]).
     * Reads the abilities printed on, copied to or granted to the cards they could activate from. It
     * never misses one, but it doesn't ask whether the ability is live, legal or affordable: a true
     * means "enumerate to find out".
     */
    fun mayBeHeld(state: GameState, playerId: EntityId, step: Step, cardRegistry: CardRegistry): Boolean {
        fun List<ActivatedAbility>.haveOne() = any { LegalityKernel.usableOnlyIn(it, step) }
        fun grantsOne(raw: StaticAbility): Boolean =
            when (val ability = (raw as? ConditionalStaticAbility)?.ability ?: raw) {
                is GrantActivatedAbility -> LegalityKernel.usableOnlyIn(ability.ability, step)
                // Another card's abilities, whichever card that is right now.
                is HasAllActivatedAbilitiesOfCards, is HasAbilitiesOfChosenLinkedExiledCard -> true
                else -> false
            }
        fun carriesOne(definition: CardDefinition): Boolean {
            val script = definition.script
            return script.activatedAbilities.haveOne() || script.staticAbilities.any(::grantsOne) ||
                script.classLevels.any { it.activatedAbilities.haveOne() || it.staticAbilities.any(::grantsOne) } ||
                definition.cardFaces.any { it.script.activatedAbilities.haveOne() || it.script.staticAbilities.any(::grantsOne) }
        }
        fun List<EntityId>.holdOne() = any { id ->
            val card = state.getEntity(id)?.get<CardComponent>() ?: return@any false
            card.copyActivatedAbilities.haveOne() || card.copyStaticAbilities.any(::grantsOne) ||
                cardRegistry.getCard(card.cardDefinitionId)?.let(::carriesOne) == true
        }

        // Every permanent: another player's may let anyone activate it, or grant yours an ability.
        return state.getBattlefield().holdOne() ||
            OWN_ZONES.any { state.getZone(playerId, it).holdOne() } ||
            state.grantedActivatedAbilities.any { LegalityKernel.usableOnlyIn(it.ability, step) } ||
            state.projectedState.liveStaticGrants.any { grantsOne(it.ability) } ||
            state.emblems.any { id ->
                val emblem = state.getEntity(id) ?: return@any false
                emblem.get<EmblemOwnedActivatedAbilityComponent>()?.abilities.orEmpty().haveOne() ||
                    emblem.get<EmblemActivatedAbilityComponent>()?.abilities.orEmpty().haveOne()
            }
    }

    private val OWN_ZONES = listOf(Zone.HAND, Zone.GRAVEYARD, Zone.COMMAND, Zone.EXILE)
}
