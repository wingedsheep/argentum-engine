package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val CreditVoucher = card("Credit Voucher") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice this artifact: Shuffle any number of cards from your hand into your library, " +
        "then draw that many cards."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            val cards = chooseAnyNumber(gather(Zone.HAND), prompt = "Choose cards to shuffle into your library")
            move(cards, CardDestination.ToZone(Zone.LIBRARY, Player.You))
            run(Effects.ShuffleLibrary())
            run(Effects.DrawCards(cards.count))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "289"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1ab65242-17ad-4c22-9c70-aac8076d1b4c.jpg?1783945916"
    }
}
