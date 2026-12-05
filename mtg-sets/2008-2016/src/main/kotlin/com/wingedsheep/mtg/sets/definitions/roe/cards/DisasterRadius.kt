package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Disaster Radius — Rise of the Eldrazi #141 (canonical printing)
 * {5}{R}{R} · Sorcery
 *
 * As an additional cost to cast this spell, reveal a creature card from your hand.
 * Disaster Radius deals X damage to each creature your opponents control, where X is the revealed
 * card's mana value.
 *
 * The revealed card stays in hand; `EffectTarget.RevealedAsCost` reads its mana value as captured
 * when the cost was paid, which is also its last-known value if it has left the hand by resolution
 * (Induce Despair shape).
 */
val DisasterRadius = card("Disaster Radius") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, reveal a creature card from your hand.\n" +
        "Disaster Radius deals X damage to each creature your opponents control, where X is the revealed card's mana value."

    additionalCost(Costs.additional.RevealFromHand(filter = GameObjectFilter.Creature))

    spell {
        effect = Patterns.Group.dealDamageToAll(
            DynamicAmounts.manaValueOf(EffectTarget.RevealedAsCost()),
            GroupFilter.AllCreaturesOpponentsControl,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/9318ae4a-1084-49d9-b5de-dbe4d80836cb.jpg?1783941976"
    }
}
