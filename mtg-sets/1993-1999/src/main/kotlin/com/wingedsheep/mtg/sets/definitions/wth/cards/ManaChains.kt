package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeepAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ManaChains = card("Mana Chains") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"Cumulative upkeep {1}.\" (At the beginning of its controller's upkeep, " +
        "that player puts an age counter on it, then sacrifices it unless they pay its upkeep cost for " +
        "each age counter on it.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantTriggeredAbility(cumulativeUpkeepAbility(ManaCost.parse("{1}")))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "41"
        artist = "Bryan Talbot"
        flavorText = "\"The Lord of the Wastes must be destroyed; I am bound to this destiny by the chains of fate. If only Gerrard would see his part.\"\n—Sisay, journal"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77802038-0d86-4911-97ed-e6bd2ed55e23.jpg?1783946741"
        ruling("2013-04-15", "If a permanent has multiple instances of cumulative upkeep, each triggers separately. However, the age counters are not connected to any particular ability; each cumulative upkeep ability will count the total number of age counters on the permanent at the time that ability resolves.")
    }
}
