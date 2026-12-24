package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

val WakandaForever = card("Wakanda Forever!") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Reveal the top six cards of your library. You may put a permanent card from among them onto the " +
        "battlefield with an indestructible counter on it. You may put a permanent card from among them " +
        "into your hand. Put the rest into your graveyard."

    spell {
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(6), revealed = true)
            val (field, rest) = chooseUpToSplit(1, from = top, filter = GameObjectFilter.Permanent,
                prompt = "You may put a permanent onto the battlefield with an indestructible counter")
            move(field, CardDestination.ToZone(Zone.BATTLEFIELD), addCounterType = CounterType.INDESTRUCTIBLE)
            val (keep, mill) = chooseUpToSplit(1, from = rest, filter = GameObjectFilter.Permanent,
                prompt = "You may put a permanent card into your hand")
            toHand(keep)
            toGraveyard(mill)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Eli Minaya"
        flavorText = "\"Each of us is strong. Together, we are unbreakable.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b893d46-25f0-4c6a-b9a3-ff25277be918.jpg?1783903274"
    }
}
