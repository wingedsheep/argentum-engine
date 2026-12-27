package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val DetainedByLegionnaires = card("Detained by Legionnaires") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't attack or block."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantAttack(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "277"
        artist = "Néstor Ossandón Leal"
        flavorText = "\"Sleep? I never sleep. I just wait. In the shadows. And I will kill you all. Everyone who sniffed the air that day in Siwa.\"\n—Bayek of Siwa"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe06e87f-8915-4fc2-81fd-168a371dc407.jpg?1783910898"
    }
}
