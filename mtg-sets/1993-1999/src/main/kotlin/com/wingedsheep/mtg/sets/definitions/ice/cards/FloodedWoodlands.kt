package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnlessPermanentCost
import com.wingedsheep.sdk.scripting.GameObjectFilter

val FloodedWoodlands = card("Flooded Woodlands") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Enchantment"
    oracleText = "Green creatures can't attack unless their controller sacrifices a land of their choice for each " +
        "green creature they control that's attacking. (This cost is paid as attackers are declared.)"

    staticAbility {
        ability = CantAttackUnlessPermanentCost(GameObjectFilter.Land, attackers = GameObjectFilter.Creature.withColor(Color.GREEN))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "290"
        artist = "Kaja Foglio"
        flavorText = "Freyalise's tears bring life and renewal, though they also bring trouble."
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de89e9e1-485b-42e5-9728-5d6f948999e1.jpg?1783947466"
    }
}
