package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Recalibrate = card("Recalibrate") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return target creature to its owner's hand. If you've discarded a card this turn, draw a card."

    spell {
        val x = target(TargetFilter.Creature)
        effect = Effects.ReturnToHand(x) then Effects.If(Conditions.YouDiscardedACardThisTurn, Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Volkan Baǵa"
        flavorText = "\"Trial 991: Still encountering issues with accidental aetherization. Maybe if we widen the dimensional matrix to 0.7?\"\n—Izzet research notes"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b95cc841-4e4f-4896-a073-f2e246ca62e4.jpg?1783926872"
    }
}
