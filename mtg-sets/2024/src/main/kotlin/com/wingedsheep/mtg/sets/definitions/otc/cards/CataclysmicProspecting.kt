package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CataclysmicProspecting = card("Cataclysmic Prospecting") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Cataclysmic Prospecting deals X damage to each creature. For each mana from a Desert spent to " +
        "cast this spell, create a tapped Treasure token."

    spell {
        effect = Patterns.Group.dealDamageToAll(DynamicAmounts.castX(), GroupFilter.AllCreatures) then
            Effects.CreateTreasure(DynamicAmounts.manaSpentFromSubtype(Subtype.DESERT), tapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "PINDURSKI"
        flavorText = "\"Now *that's* how you strike gold!\"\n—Jolene, plundering pugilist"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/149829e6-94bd-49a0-be35-51f37bea7ffb.jpg?1783911968"
    }
}
