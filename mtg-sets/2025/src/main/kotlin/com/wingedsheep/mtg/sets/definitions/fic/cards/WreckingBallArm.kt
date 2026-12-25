package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WreckingBallArm = card("Wrecking Ball Arm") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Equipped creature has base power and toughness 7/7 and can't be blocked by creatures with power 2 " +
        "or less.\n" +
        "Equip legendary creature {3}\n" +
        "Equip {7}"

    staticAbility {
        ability = SetBasePowerToughnessStatic(7, 7)
    }

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.powerAtMost(2), GroupFilter.attachedCreature())
    }

    equipAbility("{3}", quality = "legendary creature", targetFilter = TargetFilter(GameObjectFilter.Creature.legendary().youControl()))

    equipAbility("{7}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Norikatsu Miyoshi"
        flavorText = "\"I don't care what it is! I'm gonna bust him up!\""
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e1f16620-08d6-49bd-9f75-d89ae46bfd1f.jpg?1783906340"
        ruling("2025-06-06", "Effects that modify the creature's power and/or toughness without setting base power and/or toughness will apply to the creature no matter when they started to take effect. The same is true for counters that change its power and/or toughness and effects that switch its power and toughness.")
        ruling("2025-06-06", "Wrecking Ball Arm overwrites all previous effects that set the creature's base power and toughness to specific values. Any power- or toughness-setting effects that start to apply afterward will overwrite this effect.")
        ruling("2025-06-06", "Once a creature equipped with Wrecking Ball Arm has been blocked, changing the blocking creature's power to 2 or less won't cause the creature to become unblocked.")
    }
}
