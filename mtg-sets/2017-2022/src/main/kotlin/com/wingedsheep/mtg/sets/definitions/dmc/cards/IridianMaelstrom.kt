package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val IridianMaelstrom = card("Iridian Maelstrom") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Sorcery"
    oracleText = "Destroy each creature that isn't all colors."

    spell {
        effect = Effects.DestroyAll(GameObjectFilter.Creature.notExactlyColors(5))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Justyna Dura"
        flavorText = "A thousand years ago, Phyrexia poisoned Serra's Realm and engineered its collapse. On shimmering waves generations in the making, the angels finally took their revenge."
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe784eab-fd21-4812-8172-42af3eb18fe2.jpg?1783921474"
    }
}
