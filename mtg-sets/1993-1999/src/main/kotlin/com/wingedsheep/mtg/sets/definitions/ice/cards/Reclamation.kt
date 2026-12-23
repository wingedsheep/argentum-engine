package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnlessPermanentCost
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Reclamation = card("Reclamation") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Enchantment"
    oracleText = "Black creatures can't attack unless their controller sacrifices a land of their choice for each " +
        "black creature they control that's attacking. (This cost is paid as attackers are declared.)"

    staticAbility {
        ability = CantAttackUnlessPermanentCost(GameObjectFilter.Land, attackers = GameObjectFilter.Creature.withColor(Color.BLACK))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "300"
        artist = "Dameon Willich"
        flavorText = "\"We shall oppose Lim-Dûl and his forces by any means necessary, even if the very earth be torn asunder.\"\n—Arna Kennerüd, Skyknight"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca335f4f-d345-4eb9-9bc6-74595c501078.jpg?1783947464"
    }
}
