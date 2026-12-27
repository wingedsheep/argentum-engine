package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.references.Player

val IgnorantBliss = card("Ignorant Bliss") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Exile all cards from your hand face down. At the beginning of the next end step, return those " +
        "cards to your hand, then draw a card."

    spell {
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.FromZone(Zone.HAND, Player.You))
            exile(exiled, faceDown = FaceDownMode.HIDDEN)
            run(
                Effects.CreateDelayedTrigger(
                    step = Step.END,
                    effect = Effects.Pipeline {
                        toHand(exiled)
                        run(Effects.DrawCards(1))
                    },
                    carry = listOf(exiled),
                )
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "64"
        artist = "Jeff Miracola"
        flavorText = "\"A quick step beyond oblivion lies a place so full of thoughts that it leaves no room for " +
            "your own.\"\n—Quyzl, chronarch prodigy"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a2db886-d394-4a8b-8fe0-dc2613500adc.jpg?1783943420"
        ruling("2006-05-01", "No player may look at the cards while they're face down.")
        ruling(
            "2006-05-01",
            "If you cast this during the End step, you won't return the cards to your hand or draw a card until " +
                "the next turn's End step."
        )
        ruling(
            "2006-05-01",
            "If the delayed triggered ability is countered (for example, with Voidslime), the cards remain " +
                "exiled forever."
        )
    }
}
