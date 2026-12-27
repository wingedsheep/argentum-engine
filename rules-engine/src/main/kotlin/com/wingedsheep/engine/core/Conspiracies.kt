package com.wingedsheep.engine.core

import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.mechanics.layers.ZoneStaticEffectsComponent
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.player.DraftNotesComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.ConspiracyChoice
import com.wingedsheep.sdk.model.DraftSetup
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import kotlinx.serialization.Serializable

/** CR 315, 905. Choices belong to individual command-zone objects, including duplicate agendas. */
@Serializable
data class ConspiracyComponent(
    val rules: Conspiracy,
    val choice: ConspiracyChoice,
    val activatedGrants: List<GrantActivatedAbility> = emptyList(),
    val triggeredGrants: List<GrantTriggeredAbility> = emptyList(),
    /** Whether [Conspiracy.needsEntirePool] was met, or not asked for. Without it nothing is granted. */
    val poolConditionMet: Boolean = true,
    /** Subset of the one or two chosen names, for name-granting effects during layer projection. */
    val nonlegendaryCreatureNames: Set<String> = emptySet(),
) : Component

internal fun GameState.activeConspiracies(player: EntityId): List<EntityId> {
    if (!anyEntityHas<ConspiracyComponent>()) return emptyList()
    return getZone(player, Zone.COMMAND).filter {
        val card = getEntity(it)
        card != null && card.has<ConspiracyComponent>() && !card.has<FaceDownComponent>()
    }
}

internal fun GameState.conspiraciesOf(player: EntityId): List<ConspiracyComponent> =
    activeConspiracies(player).mapNotNull { getEntity(it)?.get<ConspiracyComponent>() }

internal fun ComponentContainer.revealAgenda(registry: CardRegistry): ComponentContainer {
    val agenda = requireNotNull(get<ConspiracyComponent>())
    val choice = agenda.choice
    val slots = listOf(ChoiceSlot.CARD_NAME, ChoiceSlot.SECOND_CARD_NAME)
    val chosen: Map<ChoiceSlot, ChoiceValue> = slots.zip(choice.names.map { ChoiceValue.TextChoice(it) }).toMap()
    val creatureNames = choice.names.filterTo(mutableSetOf()) { name ->
        registry.getCard(name)?.typeLine?.let { it.isCreature && !it.isLegendary } == true
    }
    val choices = CastChoicesComponent(chosen = get<CastChoicesComponent>()?.chosen.orEmpty() + chosen)
    val revealed = without<FaceDownComponent>().with(choices)
        .with(agenda.copy(nonlegendaryCreatureNames = creatureNames))
    val def = registry.requireCard(choice.card)
    val statics = StaticAbilityHandler.lowerZoneScoped(def.staticAbilities)
    return if (statics == null) revealed else revealed.with(statics)
}

internal fun GameState.prepareDraft(
    player: EntityId,
    setup: DraftSetup,
    registry: CardRegistry,
    events: MutableList<GameEvent>? = null,
): GameState {
    if (setup == DraftSetup()) return this
    var state = this
    for (choice in setup.conspiracies) {
        val def = registry.requireCard(choice.card)
        val rules = requireNotNull(def.script.conspiracy)
        require(choice.names.size == rules.hiddenNames && choice.names.distinct().size == rules.hiddenNames)
        require(if (rules.numberChoices.isEmpty()) choice.number == null else choice.number in rules.numberChoices)
        val enabled = !rules.needsEntirePool || setup.entirePool
        val created = CardEntityFactory.create(def, player).with(ControllerComponent(player)).with(
            ConspiracyComponent(
                rules, choice,
                if (enabled) def.staticAbilities.filterIsInstance<GrantActivatedAbility>() else emptyList(),
                if (enabled) def.staticAbilities.filterIsInstance<GrantTriggeredAbility>() else emptyList(),
                enabled,
            )
        )
        val card = choice.number?.let {
            created.withCastChoice(ChoiceSlot.CHOSEN_NUMBER, ChoiceValue.NumberChoice(it))
        } ?: created
        val objectCard = if (rules.hiddenNames > 0) {
            card.with(FaceDownComponent).without<ZoneStaticEffectsComponent>()
        } else card
        val (id, next) = state.newEntity()
        state = next.withEntity(id, objectCard).addToZone(ZoneKey(player, Zone.COMMAND), id)
    }
    val outside = ZoneKey(player, Zone.SIDEBOARD)
    val revealed = mutableListOf<String>()
    val linked = setup.exiled.mapValues { (ability, names) ->
        val count = if (requireNotNull(ability.pregameExile).onePerRevealedCopy) names.size else 1
        val sources = state.getZone(player, Zone.LIBRARY).mapNotNull { id ->
            val card = state.getEntity(id)?.get<CardComponent>() ?: return@mapNotNull null
            card.takeIf { registry.getCard(it.cardDefinitionId)?.script?.draftAbility == ability }
        }.take(count)
        require(sources.size == count) { "Missing source for pregame exile" }
        revealed += sources.map { it.name }
        // Report names, never trackable library IDs, through the subsequent shuffle.
        events?.add(CardsRevealedEvent(player, emptyList(), sources.map { it.name }, sources.map { it.imageUri }))
        names.map { name ->
            val id = state.getZone(outside).first { state.getEntity(it)?.get<CardComponent>()?.name == name }
            state = state.moveToZone(id, outside, ZoneKey(player, Zone.EXILE))
            id
        }
    }
    val nonlegendary = setup.notes.names.values.flatten().filterTo(mutableSetOf()) { name ->
        registry.getCard(name)?.typeLine?.let { it.isCreature && !it.isLegendary } == true
    }
    val draft = DraftNotesComponent(
        setup.notes, setup.notes.trackers.intersect(turnOrder.toSet()), linked, nonlegendary, revealed
    )
    return state.updateEntity(player) { it.with(draft) }
}
