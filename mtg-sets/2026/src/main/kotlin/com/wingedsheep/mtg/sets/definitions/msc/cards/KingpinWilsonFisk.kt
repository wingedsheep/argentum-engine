package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val KingpinWilsonFisk = card("Kingpin, Wilson Fisk") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Villain"
    power = 3
    toughness = 6
    oracleText = "Menace\n" +
        "Whenever you sacrifice Kingpin or another creature, create two Treasure tokens. This ability " +
        "triggers only once each turn. (They're artifacts with \"{T}, Sacrifice this token: Add one mana of " +
        "any color.\")"

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Creature)
        oncePerTurn = true
        effect = Effects.CreateTreasure(2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "661"
        artist = "Jason Pastrana"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4f16314-d2eb-4117-8b28-4404c82e7343.jpg?1783903061"
    }
}
