package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.RoomComponent
import com.wingedsheep.engine.state.components.identity.RoomFace
import com.wingedsheep.engine.state.components.identity.RoomFaceId
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId

/**
 * Keeps a Room's [CardComponent] on the half-by-half characteristics CR 709.5 gives it in play: a
 * locked half's mana cost doesn't exist, so the permanent's mana value and colors come from its
 * unlocked halves alone (none, with both doors locked). Everywhere but the battlefield and the
 * stack the card has both halves' costs combined (CR 709.4b), which is what its definition carries.
 *
 * Narrowing the component itself, rather than each reader, is what makes every mana-value, color
 * and mana-symbol question about the permanent agree.
 */
object RoomCharacteristics {

    /** Door state for a Room entering the battlefield: only the cast half is unlocked (CR 709.5d). */
    fun enteringDoors(definition: CardDefinition, castFaceIndex: Int?): RoomComponent {
        val faces = facesOf(definition)
        return RoomComponent(faces, setOfNotNull(castFaceIndex?.let { faces.getOrNull(it)?.id }))
    }

    /**
     * [container], a permanent taking on [definition]'s identity, with its doors and the
     * characteristics they leave it. A Room with no door state yet — put onto the battlefield, or a
     * token copy — has both doors locked. One that became a copy of another Room keeps which halves
     * are unlocked: the designations belong to the permanent, by side (CR 709.5c). Unchanged for a
     * permanent that isn't a Room.
     */
    fun settle(container: ComponentContainer, definition: CardDefinition): ComponentContainer {
        if (!definition.isRoom) return container
        val card = container.get<CardComponent>() ?: return container
        val faces = facesOf(definition)
        val current = container.get<RoomComponent>()
        val room = when {
            current == null -> RoomComponent(faces, emptySet())
            current.faces == faces -> current
            else -> RoomComponent(
                faces,
                faces.filterIndexedTo(mutableListOf()) { side, _ ->
                    current.faces.getOrNull(side)?.let { current.isUnlocked(it.id) } == true
                }.mapTo(mutableSetOf()) { it.id },
            )
        }
        val cost = ManaCost(room.unlockedFaces.flatMap { it.manaCost.symbols })
        return container.with(room).with(card.copy(manaCost = cost, colors = cost.colors))
    }

    /** Give the Room card [id] both halves' combined cost and colors back as it leaves play. */
    fun combine(state: GameState, id: EntityId, registry: CardRegistry): GameState {
        val container = state.getEntity(id) ?: return state
        if (!container.has<RoomComponent>()) return state
        val card = container.get<CardComponent>() ?: return state
        val definition = registry.getCard(card.cardDefinitionId)?.takeIf { it.isRoom } ?: return state
        return state.updateEntity(id) {
            it.with(card.copy(manaCost = definition.manaCost, colors = definition.colors))
        }
    }

    private fun facesOf(definition: CardDefinition): List<RoomFace> =
        definition.cardFaces.map { RoomFace(RoomFaceId(it.name), it.name, it.manaCost) }
}
