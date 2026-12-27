package com.wingedsheep.engine.state.components.identity

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.StaticAbility

/**
 * The card definition whose text this permanent has, or null when it has none to read.
 *
 * A face-down permanent has only the characteristics its face-down rule lists (CR 708.2): no name,
 * no text, none of its card's abilities. Its entity still carries the real [CardComponent], so a
 * scan that goes from the battlefield to `cardRegistry.getCard(card.cardDefinitionId)` reads a
 * card nobody may know — a rules bug, and a leak whenever the scan's result is visible (a manifested
 * Propaganda taxing attacks, a face-down Dueling Grounds capping blockers; #3340 group D).
 *
 * Use this instead of the registry lookup wherever a battlefield scan reads printed abilities.
 * Abilities granted to a face-down permanent are not printed and still apply; read those from
 * their own stores as before.
 */
fun ComponentContainer.faceUpCardDefinition(cardRegistry: CardRegistry): CardDefinition? {
    if (has<FaceDownComponent>()) return null
    val card = get<CardComponent>() ?: return null
    return cardRegistry.getCard(card.cardDefinitionId)
}

/**
 * The printed static abilities the battlefield permanent [entityId] has right now: its card's, those
 * of the Class levels it reached and of its unlocked Room doors — none while it is face down
 * (CR 708.2) or an effect says it loses all abilities. They read as its text does now. What effects gave it is
 * [com.wingedsheep.engine.mechanics.layers.ProjectedState.liveStaticGrantsOn].
 */
fun GameState.functioningPrintedStatics(entityId: EntityId, cardRegistry: CardRegistry): List<StaticAbility> {
    if (projectedState.hasLostAllAbilities(entityId)) return emptyList()
    val container = getEntity(entityId) ?: return emptyList()
    val definition = container.faceUpCardDefinition(cardRegistry) ?: return emptyList()
    return RoomFaceStatics.activeStaticAbilities(this, entityId, container, definition)
}

/** [ComponentContainer.faceUpCardDefinition] for the entity [entityId]. */
fun GameState.faceUpCardDefinition(entityId: EntityId, cardRegistry: CardRegistry): CardDefinition? =
    getEntity(entityId)?.faceUpCardDefinition(cardRegistry)

/**
 * The card whose static abilities the battlefield permanent [entityId] has right now: null when it is
 * face down (CR 708.2) or has lost all abilities. For a scan that looks for a static ability; one that
 * looks for a mana ability asks [com.wingedsheep.engine.mechanics.layers.ProjectedState] whether that
 * was spared.
 */
fun GameState.functioningCardDefinition(entityId: EntityId, cardRegistry: CardRegistry): CardDefinition? =
    if (projectedState.hasNoPrintedAbilities(entityId)) null else faceUpCardDefinition(entityId, cardRegistry)
