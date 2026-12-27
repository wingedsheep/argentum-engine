package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SpatialMerging = card("Spatial Merging") {
    colorIdentity = ""
    typeLine = "Phenomenon"
    oracleText = "When you encounter Spatial Merging, reveal cards from the top of your planar deck until you reveal two plane cards. Simultaneously planeswalk to both of them. Put all other cards revealed this way on the bottom of your planar deck in any order."

    triggeredAbility {
        trigger = VariantTriggers.encounter()
        effect = VariantEffects.mergePlanes()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "158"
        artist = "Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac3d5e6a-64e6-4888-915f-874109e7830a.jpg?1783917209"
        ruling("2012-06-01", "Until a player planeswalks, the game will exist on both planes. The abilities of both plane cards can affect the game.")
        ruling("2012-06-01", "The next time a player planeswalks, they planeswalk away from both planes. Their owner puts them on the bottom of their planar deck in an order of their choice. This order isn't revealed to other players.")
        ruling("2012-06-01", "If a player rolls {CHAOS}, both chaos abilities will trigger. The player may put those abilities on the stack in any order.")
    }
}
