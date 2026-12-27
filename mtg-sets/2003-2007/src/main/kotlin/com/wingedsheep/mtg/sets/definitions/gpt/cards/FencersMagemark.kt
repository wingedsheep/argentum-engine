package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FencersMagemark = card("Fencer's Magemark") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Creatures you control that are enchanted get +1/+1 and have first strike."

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    val enchanted = GameObjectFilter.Creature.youControl().enchanted()

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(enchanted))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter(enchanted))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Brandon Kitkouski"
        flavorText = "\"The first blow is the most important. It often negates the need for a second.\"\n—Agrus Kos"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/318a33fb-8b36-4dad-9eef-e0e601723f78.jpg"
        ruling("2006-02-01", "Each Magemark gives its bonus to the creature it's attached to, as long as the same player controls both the creature and the Aura.")
    }
}
