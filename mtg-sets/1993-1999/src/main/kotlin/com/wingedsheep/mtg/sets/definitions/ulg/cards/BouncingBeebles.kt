package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.GameObjectFilter

val BouncingBeebles = card("Bouncing Beebles") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beeble"
    power = 2
    toughness = 2
    oracleText = "This creature can't be blocked as long as defending player controls an artifact."

    staticAbility {
        ability = CantBeBlockedIfDefenderControls(GameObjectFilter.Artifact)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "28"
        artist = "Jeff Miracola"
        flavorText = "Beebles are frequently hurled against stone surfaces at high speed but always zing back into the air with a giggle."
        imageUri = "https://cards.scryfall.io/normal/front/8/6/8656bdd4-0c45-43f9-b2dc-d11a355ff747.jpg?1783946249"
    }
}
