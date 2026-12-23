package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ArmorOfThorns = card("Armor of Thorns") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "You may cast this spell as though it had flash. If you cast it any time a sorcery couldn't have " +
        "been cast, the controller of the permanent it becomes sacrifices it at the beginning of the next " +
        "cleanup step.\n" +
        "Enchant nonblack creature\n" +
        "Enchanted creature gets +2/+2."

    flashSacrificeAtStep = Step.CLEANUP
    auraTarget = TargetObject(filter = TargetFilter.Creature.notColor(Color.BLACK))

    staticAbility {
        ability = ModifyStats(2, 2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "206"
        artist = "Alan Rabinowitz"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/dacdb9e7-d79e-4d24-8678-a37ab6e3a413.jpg?1783947069"
        ruling("2022-12-08", "The sacrifice occurs only if you cast it using its own ability. If you cast it using some other effect (for example, if another effect allowed you to cast it as though it had flash), then it won't be sacrificed.")
    }
}
