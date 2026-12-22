package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CollectionFilter

val GuidingSpirit = card("Guiding Spirit") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Angel Spirit"
    power = 1
    toughness = 2
    oracleText = "Flying\n" +
        "{T}: If the top card of target player's graveyard is a creature card, put that card on top of " +
        "that player's library."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Tap
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            // The graveyard appends new cards last. Check only that card, even if a creature is below it.
            val top = filter(gather(Zone.GRAVEYARD, player.asPlayer), CollectionFilter.LastAdded)
            ifNotEmpty(top, GameObjectFilter.Creature) {
                toLibraryTop(top, player.asPlayer, order = CardOrder.Preserve)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Terese Nielsen"
        flavorText = "\"Retainer of eternal Sun! Life flash again upon thy wings.\"\n—\"Song to the Sun,\" Femeref song"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f96d184-0ef8-40f7-98bc-bd4c53c57072.jpg?1783946977"
    }
}
