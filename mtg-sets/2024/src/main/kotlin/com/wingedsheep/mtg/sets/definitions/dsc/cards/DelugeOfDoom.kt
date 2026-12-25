package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val DelugeOfDoom = card("Deluge of Doom") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "All creatures get -X/-X until end of turn, where X is the number of card types among cards in " +
        "your graveyard."

    spell {
        val penalty = 0 - DynamicAmounts.zone(Player.You, Zone.GRAVEYARD).distinctTypes()
        effect = Patterns.Group.modifyStatsForAll(penalty, penalty, GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Nereida"
        flavorText = "\"I told you there were no razorkin down that passage. I never said it was *safe*.\"\n—Winter"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/948927b2-087a-4f57-844e-68fc8ab01bc0.jpg?1783909659"
    }
}
