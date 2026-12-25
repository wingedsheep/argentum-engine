package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Bravado = card("Bravado") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+1 for each other creature you control."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Creature.notAttachedToBySource()),
            toughnessBonus = DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Creature.notAttachedToBySource())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "177"
        artist = "Jerry Tiritilli"
        flavorText = "\"We drive the dragons from our home. Why should we fear you?\"\n—Fire Eye, viashino bey"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/019ba422-4837-400c-a913-b56d87b49e26.jpg?1783946334"
        ruling("2004-10-04", "The bonus is continuously calculated.")
    }
}
