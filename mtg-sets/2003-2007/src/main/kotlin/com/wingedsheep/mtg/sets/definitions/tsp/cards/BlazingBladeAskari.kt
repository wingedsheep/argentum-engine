package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Blazing Blade Askari
 * {2}{R}
 * Creature — Human Knight
 * 2/2
 * Flanking
 * {2}: This creature becomes colorless until end of turn.
 */
val BlazingBladeAskari = card("Blazing Blade Askari") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets -1/-1 until end of turn.)\n" +
        "{2}: This creature becomes colorless until end of turn."

    keywords(Keyword.FLANKING)

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.ChangeColor(EffectTarget.Self, colors = emptySet())
        description = "{2}: This creature becomes colorless until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "146"
        artist = "Dan Frazier"
        flavorText = "\"This can't be Jamuraa. We could not have failed her this badly . . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/c/a/cabf35d5-de8a-4d9d-be59-7ad7039873c6.jpg?1783943224"
    }
}
