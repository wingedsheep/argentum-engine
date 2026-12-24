package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SpawningGrounds = card("Spawning Grounds") {
    manaCost = "{6}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land has \"{T}: Create a 5/5 green Beast creature token with trample.\""

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                effect = Effects.CreateToken(
                    power = 5,
                    toughness = 5,
                    colors = setOf(Color.GREEN),
                    creatureTypes = setOf("Beast"),
                    keywords = setOf(Keyword.TRAMPLE),
                    imageUri = "https://cards.scryfall.io/normal/front/4/4/44675b6a-ea5a-44f1-9f2c-3725cdfcc814.jpg?1783934353",
                )
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "171"
        artist = "Vincent Proce"
        flavorText = "It's the only water source in miles of desert, but the local tribes avoid it at all costs."
        imageUri = "https://cards.scryfall.io/normal/front/3/5/356f0766-2cdc-469e-8488-27e528871dd5.jpg?1783939655"
    }
}
