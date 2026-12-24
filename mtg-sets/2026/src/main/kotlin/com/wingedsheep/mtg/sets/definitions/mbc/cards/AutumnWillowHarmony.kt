package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val AutumnWillowHarmony = card("Autumn Willow, Harmony") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Avatar"
    power = 3
    toughness = 3
    oracleText = "Hexproof\n" +
        "When Autumn Willow enters, create a 1/1 green Forest Dryad land creature token. (It's affected by " +
        "summoning sickness.)\n" +
        "Whenever you tap a land creature for mana, add an additional {G}."

    keywords(Keyword.HEXPROOF)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreatePredefinedToken("Forest Dryad")
    }

    triggeredAbility {
        trigger = Triggers.you.tapsLandForMana(GameObjectFilter.Land and GameObjectFilter.Creature)
        effect = Effects.AddMana(Color.GREEN)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Margaret Organ-Kean"
        flavorText = "\"The land lives and breathes, as we do. Nurture it, and it will respond in kind.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/3/838ca991-a2b6-4bd2-8168-31bdb61b55ff.jpg?1796744210"
    }
}
