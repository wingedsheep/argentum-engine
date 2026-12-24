package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Carnassid = card("Carnassid") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 5
    toughness = 4
    oracleText = "Trample\n" +
        "{1}{G}: Regenerate this creature."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Brom"
        flavorText = "The hunter would never forget the time or place where he first met the carnassid, for they buried him there."
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae10e7fe-ee51-4c39-86ec-503324d19f6c.jpg?1783946552"
    }
}
