package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val StealEnchantment = card("Steal Enchantment") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant enchantment\n" +
        "You control enchanted enchantment."

    auraTarget = TargetObject(filter = TargetFilter.Enchantment)

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "90"
        artist = "Hannibal King"
        flavorText = "\"Why should I flatter another with imitation when I can satisfy myself through possession?\"\n—Ertai, wizard adept"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/734be7fa-0998-4771-9b97-4989b3fc1471.jpg?1783946650"
        ruling("2004-10-04", "When a player takes control of an enchantment, they do not get to change anything about the enchantment (such as what creature it is on, what choices it has or anything) at that time. They just become its controller.")
    }
}
