package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val ExtractPower = card("Extract Power") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Look at the top card of each player's library, then exile those cards face down. You may play " +
        "them without paying their mana costs for as long as they remain exiled."

    spell {
        effect = Effects.Pipeline {
            val tops = gather(CardSource.TopOfLibrary(1, Player.Each))
            exile(tops, faceDown = FaceDownMode.HIDDEN)
            run(Effects.GrantMayPlayFromExile(
                tops, MayPlayExpiry.Permanent, fixedAlternativeManaCost = ManaCost.parse("{0}")
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Ioannis Fiore"
        flavorText = "\"Now, it is I who possess the Power Cosmic!\"\n—Doctor Doom"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11aaa7c6-c79d-48f9-af66-3b360d3b15b5.jpg?1783903293"
    }
}
