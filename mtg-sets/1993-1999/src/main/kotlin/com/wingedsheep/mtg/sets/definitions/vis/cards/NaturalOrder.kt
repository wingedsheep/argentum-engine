package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination


/**
 * Natural Order
 * {2}{G}{G}
 * Sorcery
 * As an additional cost to cast this spell, sacrifice a green creature.
 * Search your library for a green creature card, put it onto the battlefield, then shuffle.
 */
val NaturalOrder = card("Natural Order") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice a green creature.\nSearch your library for a green creature card, put it onto the battlefield, then shuffle."
    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature.withColor(Color.GREEN)))
    spell {
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Creature.withColor(Color.GREEN),
            destination = SearchDestination.BATTLEFIELD
        )
    }
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Terese Nielsen"
        flavorText = ". . . but the price of Mangara's freedom was Asmira's life."
        imageUri = "https://cards.scryfall.io/normal/front/0/8/0845f0b0-9413-4ddd-861d-9607636bebc6.jpg"
        ruling("2016-06-08", "Sacrificing a green creature is part of Natural Order's cost. You can't sacrifice more creatures to search for more creature cards, and you can't cast Natural Order at all if you control no green creatures.")
        ruling("2016-06-08", "Players can respond to this spell only after it's been cast and all its costs have been paid. No one can try to destroy the creature you sacrificed to stop you from casting this spell or to make you sacrifice a different one.")
    }
}
