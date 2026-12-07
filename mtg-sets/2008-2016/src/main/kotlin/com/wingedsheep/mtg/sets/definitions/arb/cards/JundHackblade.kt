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
 * Jund Hackblade
 * {B/G}{R}
 * Creature — Goblin Berserker
 * 2/1
 * As long as you control another multicolored permanent, this creature gets +1/+1 and has haste.
 */
val JundHackblade = card("Jund Hackblade") {
    manaCost = "{B/G}{R}"
    colorIdentity = "BRG"
    typeLine = "Creature — Goblin Berserker"
    power = 2
    toughness = 1
    oracleText = "As long as you control another multicolored permanent, this creature gets +1/+1 and has haste."

    val anotherMulticolored = Conditions.YouControl(
        GameObjectFilter.Permanent and GameObjectFilter.Multicolored,
        excludeSelf = true
    )
    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.source())
        condition = anotherMulticolored
    }
    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter.source())
        condition = anotherMulticolored
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "138"
        artist = "Dan Dos Santos"
        flavorText = "The knights were halfway through their precombat rites before they realized the foul brute meant to start without them."
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61e3b73a-598b-4854-b811-2fd40fbce2d0.jpg?1783942410"
    }
}
