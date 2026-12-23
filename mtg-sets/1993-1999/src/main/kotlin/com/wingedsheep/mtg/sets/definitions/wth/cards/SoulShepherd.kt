package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SoulShepherd = card("Soul Shepherd") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 1
    oracleText = "{W}, Exile a creature card from your graveyard: You gain 1 life."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.ExileFromGraveyard(1, GameObjectFilter.Creature))
        effect = Effects.GainLife(1)
        description = "{W}, Exile a creature card from your graveyard: You gain 1 life."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "John Coulthart"
        flavorText = "\"The sidar who raised me had a saying: 'The first step into death is the hardest.'\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f45a39ba-5fbf-46c3-8dc7-3058ac6d24e8.jpg?1783946745"
    }
}
