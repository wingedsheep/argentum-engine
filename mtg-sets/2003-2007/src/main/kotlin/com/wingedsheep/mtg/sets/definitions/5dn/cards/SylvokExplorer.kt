package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.values.LandControllerScope

val SylvokExplorer = card("Sylvok Explorer") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 1
    oracleText = "{T}: Add one mana of any color that a land an opponent controls could produce."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfColorLandsCouldProduce(LandControllerScope.OPPONENTS)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Wayne England"
        flavorText = "Any creature on a druid's shoulder is his family, any land under his feet his home."
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3ed328af-bc0d-4a9d-a9ee-bc0196a2afaf.jpg?1783944388"
    }
}
