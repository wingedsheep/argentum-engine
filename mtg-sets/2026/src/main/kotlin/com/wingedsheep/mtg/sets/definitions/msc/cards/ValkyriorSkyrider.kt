package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ValkyriorSkyrider = card("Valkyrior Skyrider") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — God Warrior Hero"
    power = 3
    toughness = 4
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "When this creature enters, you gain 4 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(4)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "525"
        artist = "Kevin Glint"
        flavorText = "For warriors of Asgard, there can be no more welcome sight than the Valkyries entering the fray atop their noble steeds."
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b75958b-7b72-4c0f-a75e-5e62e3727a7d.jpg?1783903106"
    }
}
