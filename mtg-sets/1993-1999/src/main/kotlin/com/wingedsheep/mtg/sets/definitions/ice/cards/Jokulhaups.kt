package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Jokulhaups = card("Jokulhaups") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy all artifacts, creatures, and lands. They can't be regenerated."

    spell {
        effect = Effects.DestroyAll(
            GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land,
            noRegenerate = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "195"
        artist = "Richard Thomas"
        flavorText = "\"I was shocked when I first saw the aftermath of the Yavimaya Valley disaster. The raging waters had swept away trees, bridges, and even houses. My healers had much work to do.\"\n—Halvor Arenson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bf0d325-5928-4593-8faa-64ffa414cb48.jpg?1783947488"
    }
}
