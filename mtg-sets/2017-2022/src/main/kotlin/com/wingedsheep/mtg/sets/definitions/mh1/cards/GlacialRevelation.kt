package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

val GlacialRevelation = card("Glacial Revelation") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Reveal the top six cards of your library. You may put any number of snow permanent cards from among them into your hand. Put the rest into your graveyard."

    spell {
        effect = Effects.Pipeline {
            val shown = gather(CardSource.TopOfLibrary(6), revealed = true)
            val (chosen, rest) = chooseAnyNumberSplit(shown, filter = GameObjectFilter.Permanent.snow())
            move(chosen, CardDestination.ToZone(Zone.HAND))
            move(rest, CardDestination.ToZone(Zone.GRAVEYARD))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "167"
        artist = "Magali Villeneuve"
        flavorText = "The harshest environments offer the greatest opportunities for exploration."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f615a5e9-deec-46cc-9444-de81cb0da9c0.jpg?1783933098"
    }
}
