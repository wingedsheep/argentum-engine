package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val IndomitableMight = card("Indomitable Might") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash\n" +
        "Enchant creature\n" +
        "Enchanted creature gets +3/+3.\n" +
        "Enchanted creature's controller may have it assign its combat damage as though it weren't blocked."

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, 3)
    }

    staticAbility {
        ability = AssignCombatDamageAsUnblocked(GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/063b156b-7e05-4b49-a40a-54d713004ebf.jpg?1783926244"
        ruling("2021-07-23", "Assigning the creature's damage as though it weren't blocked is all or nothing. You can't use this effect to assign some of the creature's damage to a blocking creature and the rest to the defending player or planeswalker.")
        ruling("2021-07-23", "Even if it assigns damage as though it were not blocked, it will still receive damage from creatures that are blocking it.")
    }
}
