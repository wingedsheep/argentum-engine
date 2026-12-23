package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val KjeldoranPride = card("Kjeldoran Pride") {
    manaCost = "{1}{W}"
    colorIdentity = "WU"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+2.\n" +
        "{2}{U}: Attach this Aura to target creature other than enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 2)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{U}")
        val other = target(TargetFilter(GameObjectFilter.Creature.notAttachedToBySource()))
        effect = Effects.AttachEquipment(other)
        description = "{2}{U}: Attach this Aura to target creature other than enchanted creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9a"
        artist = "Kaja Foglio"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0acdf4d-6fdd-4430-9204-9c80dc8fb387.jpg?1783947202"
        ruling("2004-10-04", "The activated ability moves this card to a new permanent.")
    }
}
