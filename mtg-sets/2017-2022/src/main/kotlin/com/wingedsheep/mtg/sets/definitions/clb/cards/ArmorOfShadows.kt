package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArmorOfShadows = card("Armor of Shadows") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Until end of turn, target creature gets +1/+0 and gains indestructible. (Damage and effects that " +
        "say \"destroy\" don't destroy it.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 0, t) then Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "112"
        artist = "Craig J Spearing"
        flavorText = "\"What's softer than silk, stronger than steel, and quieter than thought?\"\n—Warlock riddle"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32f5d5be-777f-4e7b-b18c-ce4a9cedb7d0.jpg?1783922769"
    }
}
