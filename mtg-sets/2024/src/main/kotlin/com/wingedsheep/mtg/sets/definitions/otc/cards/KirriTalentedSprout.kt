package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KirriTalentedSprout = card("Kirri, Talented Sprout") {
    manaCost = "{1}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Plant Druid"
    power = 0
    toughness = 3
    oracleText = "Other Plants and Treefolk you control get +2/+0.\n" +
        "At the beginning of each of your postcombat main phases, return target Plant, Treefolk, or land " +
        "card from your graveyard to your hand."

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter(GameObjectFilter.Creature.youControl().withAnyOfSubtypes(listOf(Subtype("Plant"), Subtype("Treefolk"))), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.POSTCOMBAT_MAIN)
        val t = target(TargetFilter((GameObjectFilter.Land or GameObjectFilter.Any.withAnyOfSubtypes(listOf(Subtype("Plant"), Subtype("Treefolk")))).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Simon Dominic"
        flavorText = "\"He may be a little green, but trust me, he's far from spineless.\"\n—Yuma, proud protector"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22cc9c49-54d7-4989-8d7d-651b17b84b4e.jpg?1783911971"
        ruling("2024-04-12", "A creature that’s both a Plant and a Treefolk gets only +2/+0 from Kirri’s first ability.")
    }
}
