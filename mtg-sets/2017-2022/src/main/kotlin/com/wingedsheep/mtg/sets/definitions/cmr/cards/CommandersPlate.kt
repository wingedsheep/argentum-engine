package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantProtectionFromControlledColors
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.ProtectionQualities
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CommandersPlate = card("Commander's Plate") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +3/+3 and has protection from each color that's not in your commander's " +
        "color identity.\n" +
        "Equip commander {3}\n" +
        "Equip {5}"

    staticAbility {
        ability = ModifyStats(3, 3, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantProtectionFromControlledColors(
            qualities = ProtectionQualities.MISSING_COMMANDER_COLORS,
            filter = Filters.EquippedCreature,
        )
    }

    equipAbility("{3}", quality = "commander", targetFilter = TargetFilter(GameObjectFilter.Creature.commander().youControl()))
    equipAbility("{5}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "305"
        artist = "Volkan Baǵa"
        flavorText = "Not all beautiful things are fragile."
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19992dbd-7a6a-43d3-b1db-01716b2eed27.jpg?1783928762"
        ruling("2020-11-10", "If your commander is a card that has no colors in its color identity, Commander's Plate gives it protection from each color.")
        ruling("2020-11-10", "If you have no commander, Commander's Plate grants no protection abilities. The equipped creature still gets +3/+3.")
        ruling("2020-11-10", "If you have two commanders and attach Commander's Plate to one, it has protection from each color not in your two commanders' combined color identity.")
    }
}
