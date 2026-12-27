package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LionheartMaverick = card("Lionheart Maverick") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 1
    toughness = 1
    oracleText = "Vigilance\n" +
        "{4}{W}: This creature gets +1/+2 until end of turn."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Mana("{4}{W}")
        effect = Effects.ModifyStats(1, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "11"
        artist = "Hideaki Takamura"
        flavorText = "\"Your signet is no symbol of power. It marks only your need for numbers to aid you. What do you do, guild-rat, now that you face my blade alone?\""
        imageUri = "https://cards.scryfall.io/normal/front/7/0/704ba6ce-5d28-417b-8574-d3c097e6e39f.jpg"
    }
}
