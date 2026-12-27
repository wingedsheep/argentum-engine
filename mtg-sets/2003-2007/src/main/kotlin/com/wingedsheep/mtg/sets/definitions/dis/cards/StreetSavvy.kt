package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockingAssumption
import com.wingedsheep.sdk.scripting.CanBlockAsThough
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Street Savvy — Dissension #97
 * {G} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +0/+2 and can block creatures with landwalk abilities as though they didn't
 * have those abilities.
 *
 * The permission is the enchanted creature's alone: other creatures its controller has still can't
 * block the landwalker.
 */
val StreetSavvy = card("Street Savvy") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +0/+2 and can block creatures with landwalk abilities as though they didn't have those abilities."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(0, 2)
    }

    staticAbility {
        ability = CanBlockAsThough(
            GameObjectFilter.Creature,
            BlockingAssumption.AttackerLacks(Keyword.LANDWALK),
            GroupFilter.attachedCreature()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97"
        artist = "Kev Walker"
        flavorText = "\"It takes more than swift feet and dark shadows to slip by me unnoticed.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19b5b4fc-e1de-4520-9524-f9c4aa89b252.jpg?1783943407"
        ruling("2006-05-01", "“Landwalk abilities” are abilities such as “forestwalk” or “legendary landwalk” that have “walk” in the name.")
    }
}
