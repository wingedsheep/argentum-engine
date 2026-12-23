package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val PentagramOfTheAges = card("Pentagram of the Ages") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}, {T}: The next time a source of your choice would deal damage to you this turn, prevent that " +
        "damage."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.PreventDamage(sources = PreventionSourceFilter.Chosen(), nextInstanceOnly = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "332"
        artist = "Douglas Shuler"
        flavorText = "\"Take this item, for instance. How would it destroy us, Relicbane?\"\n—Arcum Dagsson, Soldevi Machinist"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8d889a5-f6c7-410d-97f9-acf08b9091c8.jpg?1783947457"
    }
}
