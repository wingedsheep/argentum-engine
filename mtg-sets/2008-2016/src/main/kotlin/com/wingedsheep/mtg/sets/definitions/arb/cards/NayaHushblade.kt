package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Naya Hushblade
 * {R/W}{G}
 * Creature — Elf Rogue
 * 2/1
 * As long as you control another multicolored permanent, this creature gets +1/+1 and has shroud. (It can't be the target of spells or abilities.)
 */
val NayaHushblade = card("Naya Hushblade") {
    manaCost = "{R/W}{G}"
    colorIdentity = "RGW"
    typeLine = "Creature — Elf Rogue"
    power = 2
    toughness = 1
    oracleText = "As long as you control another multicolored permanent, this creature gets +1/+1 and has shroud. (It can't be the target of spells or abilities.)"

    val anotherMulticolored = Conditions.YouControl(
        GameObjectFilter.Permanent and GameObjectFilter.Multicolored,
        excludeSelf = true
    )
    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.source())
        condition = anotherMulticolored
    }
    staticAbility {
        ability = GrantKeyword(Keyword.SHROUD, GroupFilter.source())
        condition = anotherMulticolored
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "141"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5eed1b7f-0672-4066-9e21-c5252f6dc482.jpg?1783942409"
    }
}
