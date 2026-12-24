package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlowstoneHellion = card("Flowstone Hellion") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Hellion Beast"
    power = 3
    toughness = 3
    oracleText = "Haste\n" +
        "{0}: This creature gets +1/-1 until end of turn."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Effects.ModifyStats(1, -1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "84"
        artist = "Daren Bader"
        flavorText = "Volrath leaves no stone untrained."
        imageUri = "https://cards.scryfall.io/normal/front/6/8/680ccbc7-aa97-4f01-9d26-0df184af3c3e.jpg?1783946556"
        ruling("2004-10-04", "It will be put into its owner's graveyard as soon as one of its abilities resolves that puts its toughness at zero (or less than the current amount of damage on it). This is a state-based action, so there is no way to activate its ability any more to increase its power further before it is put into the graveyard.")
    }
}
