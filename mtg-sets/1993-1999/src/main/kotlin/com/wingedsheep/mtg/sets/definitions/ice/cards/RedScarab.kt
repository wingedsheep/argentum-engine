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

val RedScarab = card("Red Scarab") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't be blocked by red creatures.\n" +
        "Enchanted creature gets +2/+2 as long as an opponent controls a red permanent."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantBeBlockedBy(
            blockerFilter = GameObjectFilter.Creature.withColor(Color.RED),
            filter = GroupFilter.attachedCreature()
        )
    }

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter.attachedCreature())
        condition = Conditions.OpponentControls(GameObjectFilter.Permanent.withColor(Color.RED))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Sandra Everingham"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a734154-5944-42f4-a02e-c426a45847f3.jpg?1783947520"
    }
}
