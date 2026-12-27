package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val UncleSMusings = card("Uncle's Musings") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Converge — Return up to X permanent cards from your graveyard to your hand, where X is the number " +
        "of colors of mana spent to cast this spell.\n" +
        "Exile Uncle's Musings."

    spell {
        effect = Effects.Pipeline {
            val permanents = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Permanent))
            toHand(chooseUpTo(DynamicAmounts.colorsOfManaSpent(), permanents))
        }
        selfExile()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Brian Yuen"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55724dab-93c8-4a7f-89c2-13e94820635b.jpg?1783904837"
    }
}
