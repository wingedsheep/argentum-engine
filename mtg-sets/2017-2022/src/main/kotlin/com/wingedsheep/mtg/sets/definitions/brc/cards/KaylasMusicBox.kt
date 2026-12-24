package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val KaylasMusicBox = card("Kayla's Music Box") {
    manaCost = "{2}"
    colorIdentity = "W"
    typeLine = "Legendary Artifact"
    oracleText = "{W}, {T}: Look at the top card of your library, then exile it face down. (You may look at it any " +
        "time.)\n" +
        "{T}: Until end of turn, you may play cards you own exiled with Kayla's Music Box."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            move(
                top, CardDestination.ToZone(Zone.EXILE), faceDown = FaceDownMode.HIDDEN,
                linkToSource = true, lookableInExile = true
            )
        }
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val cards = filter(gather(CardSource.FromLinkedExile()), GameObjectFilter.Any.ownedByYou())
            run(Effects.GrantMayPlayFromExile(cards, MayPlayExpiry.EndOfTurn))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Aaron Miller"
        flavorText = "Kayla wondered if Urza's repair of the music box was a display of affection, or just of skill."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0e9819f-6bda-4fd3-8d61-3746e1e67418.jpg?1783919719"
        ruling("2022-10-14", "No other player may look at the face-down cards you own exiled with Kayla’s Music Box, even if another player takes control of it.")
    }
}
