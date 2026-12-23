package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockTax
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val AwesomePresence = card("Awesome Presence") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't be blocked unless defending player pays {3} for each creature they " +
        "control that's blocking it."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = BlockTax(
            amountPerBlocker = DynamicAmounts.fixed(3),
            attackers = GroupFilter.attachedCreature(),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23a"
        artist = "Lawrence Snelly"
        flavorText = "\"At the core of all power is raw passion.\" —Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80017e84-87bc-4eb8-a663-5c263d8df812.jpg?1783947197"
        ruling("2007-02-01", "In the Two-Headed Giant format, you still only have to pay once per creature.")
    }
}
