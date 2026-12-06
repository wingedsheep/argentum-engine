package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Merfolk Observer
 * {1}{U}
 * Creature — Merfolk Rogue
 * 2/1
 * When this creature enters, look at the top card of target player's library.
 *
 * The look is a lone non-destructive gather of the target player's top card (shown to the
 * controller only, nothing moves — Mishra's Bauble's shape on an enters trigger).
 */
val MerfolkObserver = card("Merfolk Observer") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Rogue"
    oracleText = "When this creature enters, look at the top card of target player's library."
    power = 2
    toughness = 1

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            gather(CardSource.TopOfLibrary(1, player.asPlayer))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "Anthony Francisco"
        flavorText = "\"The structure gets bigger every hour, with hedrons coalescing even deep under the surface. " +
            "If I could only get inside . . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16fa8c72-320b-4a7e-9181-bad7ec0c865c.jpg?1783941994"
    }
}
