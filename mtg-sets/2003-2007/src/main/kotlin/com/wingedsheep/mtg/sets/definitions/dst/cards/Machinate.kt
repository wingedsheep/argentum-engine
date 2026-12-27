package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val Machinate = card("Machinate") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Look at the top X cards of your library, where X is the number of artifacts you control. Put one " +
        "of those cards into your hand and the rest on the bottom of your library in any order."

    spell {
        effect = Patterns.Library.lookAtTopAndKeep(
            count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count(),
            keepCount = DynamicAmounts.fixed(1),
            restDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
            restOrder = CardOrder.ControllerChooses
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Wayne England"
        flavorText = "As long as there are questions to be asked, the vedalken will ask them."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49e815b3-373c-4b2e-beb5-c894a52ffdea.jpg?1783944448"
    }
}
