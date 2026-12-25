package com.wingedsheep.mtg.sets.definitions.jud.cards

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

val ExoskeletalArmor = card("Exoskeletal Armor") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +X/+X, where X is the number of creature cards in all graveyards."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        val creatures = DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Creature)
        ability = GrantDynamicStats(GroupFilter.attachedCreature(), creatures, creatures)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e111fcab-17f7-4a02-b4eb-606ba18812b3.jpg"
    }
}
