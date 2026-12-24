package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val IntrepidAce = card("Intrepid Ace") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Pilot"
    power = 2
    toughness = 1
    oracleText = "This creature gets +2/+0 as long as it isn't attacking or blocking."

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter.source())
        condition = Conditions.Not(Conditions.SourceMatches(GameObjectFilter.Creature.attacking() or GameObjectFilter.Creature.blocking()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "691"
        artist = "Mushk Rizvi"
        flavorText = "\"I went the day I turned eighteen. I wanted to fly. More than anything in the world.\"\n—Colonel Carol Danvers"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/dead141b-ed26-4d20-9c2b-788fb6ecc74d.jpg?1783903048"
    }
}
