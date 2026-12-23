package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KarplusanGiant = card("Karplusan Giant") {
    manaCost = "{6}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant"
    power = 3
    toughness = 3
    oracleText = "Tap an untapped snow land you control: This creature gets +1/+1 until end of turn."

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Land.snow())
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "196"
        artist = "Daniel Gelon"
        flavorText = "\"They aren't the brightest or the quickest of Giants. For that matter, the same holds true if you compare them to rocks.\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c524ac2a-294c-4b19-b00b-999e370a3b95.jpg?1783947487"
    }
}
