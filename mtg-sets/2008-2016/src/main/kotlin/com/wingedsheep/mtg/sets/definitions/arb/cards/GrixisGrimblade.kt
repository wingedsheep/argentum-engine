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
 * Grixis Grimblade
 * {U/R}{B}
 * Creature — Zombie Warrior
 * 2/1
 * As long as you control another multicolored permanent, this creature gets +1/+1 and has deathtouch. (Any amount of damage it deals to a creature is enough to destroy that creature.)
 */
val GrixisGrimblade = card("Grixis Grimblade") {
    manaCost = "{U/R}{B}"
    colorIdentity = "UBR"
    typeLine = "Creature — Zombie Warrior"
    power = 2
    toughness = 1
    oracleText = "As long as you control another multicolored permanent, this creature gets +1/+1 and has deathtouch. (Any amount of damage it deals to a creature is enough to destroy that creature.)"

    val anotherMulticolored = Conditions.YouControl(
        GameObjectFilter.Permanent and GameObjectFilter.Multicolored,
        excludeSelf = true
    )
    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.source())
        condition = anotherMulticolored
    }
    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH, GroupFilter.source())
        condition = anotherMulticolored
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "134"
        artist = "Trevor Claxton"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9dbcb812-15ad-4878-9968-cfa65a352703.jpg?1783942412"
    }
}
