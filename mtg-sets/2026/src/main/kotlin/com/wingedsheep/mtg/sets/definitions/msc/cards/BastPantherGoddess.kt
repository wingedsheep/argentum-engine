package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BastPantherGoddess = card("Bast, Panther Goddess") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Cat God"
    power = 4
    toughness = 4
    oracleText = "Reach, trample, indestructible\n" +
        "Bast can't attack or block unless you control three or more creatures.\n" +
        "Whenever you attack, target attacking creature gets +X/+X until end of turn, where X is the " +
        "number of creatures you control."

    keywords(Keyword.REACH, Keyword.TRAMPLE, Keyword.INDESTRUCTIBLE)

    staticAbility {
        ability = CantAttack(GroupFilter.source())
        condition = Conditions.Not(Conditions.YouControlAtLeast(3, GameObjectFilter.Creature))
    }

    staticAbility {
        ability = CantBlock(GroupFilter.source())
        condition = Conditions.Not(Conditions.YouControlAtLeast(3, GameObjectFilter.Creature))
    }

    triggeredAbility {
        trigger = Triggers.you.attacks()
        val t = target(TargetFilter.Creature.attacking())
        effect = Effects.ModifyStats(DynamicAmounts.creaturesYouControl(), DynamicAmounts.creaturesYouControl(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Leesha Hannigan"
        flavorText = "\"Will you prove worthy of my blessing?\""
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c53a05f1-8e95-4a39-b2a3-a21d3d19b5b3.jpg?1783903277"
    }
}
