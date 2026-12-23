package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GreenScarab = card("Green Scarab") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't be blocked by green creatures.\n" +
        "Enchanted creature gets +2/+2 as long as an opponent controls a green permanent."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantBeBlockedBy(
            blockerFilter = GameObjectFilter.Creature.withColor(Color.GREEN),
            filter = GroupFilter.attachedCreature()
        )
    }

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter.attachedCreature())
        condition = Conditions.OpponentControls(GameObjectFilter.Permanent.withColor(Color.GREEN))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Nicola Leonard"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fbf9266-c97e-4666-b0fa-1802a69a62cc.jpg?1783947524"
    }
}
