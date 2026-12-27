package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val NornSSeedcore = card("Norn's Seedcore") {
    colorIdentity = ""
    typeLine = "Plane — New Phyrexia"
    oracleText = "When you planeswalk to Norn's Seedcore, chaos ensues.\nWhenever chaos ensues, reveal cards from the top of your planar deck until you reveal a plane card. Planeswalk to it, except don't planeswalk away from any plane. Put the rest of the revealed cards on the bottom of your planar deck in any order."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        effect = VariantEffects.chaos()
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = VariantEffects.addPlane()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Alexander Forssberg"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a4238ce-2a8f-404f-a893-9bb8b3f26835.jpg?1783917264"
        ruling("2023-04-14", "If a player rolls {CHAOS}, chaos ensues and all chaos abilities will trigger. The player may put those abilities on the stack in any order.")
        ruling("2023-04-14", "Until a player planeswalks, the game will continue on multiple planes. The abilities of all face-up plane cards can affect the game.")
        ruling("2023-04-14", "The next time a player planeswalks, they planeswalk away from all face-up planes. Their owners’ put them on the bottom of their planar decks in an order of their choice. This order isn’t revealed to other players.")
    }
}
