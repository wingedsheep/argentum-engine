package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Dewdrop Spy
 * {1}{U}{U}
 * Creature — Faerie Rogue
 * 2/2
 * Flash
 * Flying
 * When this creature enters, look at the top card of target player's library.
 *
 * The look is a lone non-destructive gather of the target player's top card (shown to the
 * controller only, nothing moves — Merfolk Observer's shape).
 */
val DewdropSpy = card("Dewdrop Spy") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Rogue"
    oracleText = "Flash\nFlying\nWhen this creature enters, look at the top card of target player's library."
    power = 2
    toughness = 2

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            gather(CardSource.TopOfLibrary(1, player.asPlayer))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Wayne England"
        flavorText = "Only in dew from Oona herself is there clarity enough to see a victim's mind."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64b14ad2-0ac7-4ae1-8a9e-eb49c8c5cc40.jpg?1783942800"
    }
}
