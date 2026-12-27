package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val DiligentFarmhand = card("Diligent Farmhand") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 1
    oracleText = "{1}{G}, Sacrifice this creature: Search your library for a basic land card, put that card onto " +
        "the battlefield tapped, then shuffle.\n" +
        "If this card is in a graveyard, effects from spells named Muscle Burst count it as a card named " +
        "Muscle Burst."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{G}"), Costs.SacrificeSelf)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand,
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true
        )
    }

    // Muscle Burst counts this card in graveyards when calculating its bonus.

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "237"
        artist = "Gary Ruddell"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bb40e09-6855-46d5-9bc9-bc6b2b0d7653.jpg?1783945219"
    }
}
