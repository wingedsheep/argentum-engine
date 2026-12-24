package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val Gumato = card("Gumato") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ape Beast"
    power = 4
    toughness = 5
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)\n" +
        "{T}: Add {G}{G}{G}."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN, 3)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "173"
        artist = "Raymond Swanland"
        flavorText = "Many sapient species hunt the ferocious gumato both for sport and the supposed medicinal benefits of its distinctive horn."
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1cf2440a-63ed-485a-806a-dd267fc6e298.jpg?1785981151"
    }
}
