package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val SongsOfTheDamned = card("Songs of the Damned") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Add {B} for each creature card in your graveyard."

    spell {
        effect = Effects.AddMana(Color.BLACK, DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "160"
        artist = "Pete Venters"
        flavorText = "Not wind, but the breath of the dead."
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6cff3547-8c72-439a-91fe-ebe729dab748.jpg?1783947495"
    }
}
