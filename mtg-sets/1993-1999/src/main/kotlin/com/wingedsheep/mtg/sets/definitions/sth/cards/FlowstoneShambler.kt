package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlowstoneShambler = card("Flowstone Shambler") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 2
    oracleText = "{R}: This creature gets +1/-1 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, -1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "Jim Nelson"
        flavorText = "Flowstone troops are notoriously difficult to keep in formation."
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f2b70a5-db13-4c3f-829d-d4b9e0a16245.jpg?1783946556"
    }
}
