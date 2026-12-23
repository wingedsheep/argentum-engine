package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyAttackAlone
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Errantry = card("Errantry") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +3/+0 and can only attack alone."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, 0)
    }

    staticAbility {
        ability = CanOnlyAttackAlone(GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "183"
        artist = "Allen Williams"
        flavorText = "\"There is no shame in solitude. The lone Knight may succeed where a hundred founder.\"\n—Arna Kennerüd, Skyknight"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/8346e741-61f8-4283-be51-f5f80e9595a5.jpg?1783947490"
        ruling("2008-10-01", "“Can only attack alone” means the enchanted creature can’t be declared as an attacker during the declare attackers step unless no other creatures are declared as attackers at that time (either by you or your Two-Headed Giant teammate).")
        ruling("2008-10-01", "If the enchanted creature attacks alone, then a spell or ability causes another creature to be put onto the battlefield attacking, that’s fine.")
    }
}
