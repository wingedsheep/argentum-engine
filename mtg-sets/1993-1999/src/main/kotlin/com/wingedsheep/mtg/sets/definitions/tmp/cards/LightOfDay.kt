package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val LightOfDay = card("Light of Day") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Black creatures can't attack or block."

    staticAbility {
        ability = CantAttack(filter = GroupFilter(GameObjectFilter.Creature.withColor(Color.BLACK)))
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter(GameObjectFilter.Creature.withColor(Color.BLACK)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "27"
        artist = "Drew Tucker"
        flavorText = "\"I do not miss sunlight. The very memory of it burns my eyes.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70fa9ebe-bdf5-4359-aa3e-6cfa1a1d96cf.jpg?1783946664"
    }
}
