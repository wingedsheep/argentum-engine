package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.values.LandControllerScope

val StarCompass = card("Star Compass") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped.\n" +
        "{T}: Add one mana of any color that a basic land you control could produce."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfColorLandsCouldProduce(
            LandControllerScope.YOU, landFilter = GameObjectFilter.BasicLand
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Donato Giancola"
        flavorText = "It doesn't point north. It points home."
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1d0beb4-c3dd-4bb1-b49b-a48b2d4ad38d.jpg?1783945600"
        ruling("2017-11-17", "If a basic land you control gains another basic land type or gains another ability that lets it produce mana, consider those effects when determining what colors of mana that land can produce.")
        ruling("2017-11-17", "The colors of mana are white, blue, black, red, and green. Colorless is a type but not a color.")
    }
}
