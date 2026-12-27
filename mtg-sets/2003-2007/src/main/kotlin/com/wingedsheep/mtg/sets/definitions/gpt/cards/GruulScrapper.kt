package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GruulScrapper = card("Gruul Scrapper") {
    manaCost = "{3}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Human Berserker"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, if {R} was spent to cast it, it gains haste until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.ManaSpentToCastIncludes(requiredRed = 1)
        effect = Effects.GrantKeyword(Keyword.HASTE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "89"
        artist = "Liam Sharp"
        flavorText = "The Gruul aren't satisfied with just smashing things. They continue smashing other things with the things they just smashed."
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7f3fdc0-3fd1-47da-b3ed-e4a462179e75.jpg"
    }
}
