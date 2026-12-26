package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RhysticScrying = card("Rhystic Scrying") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw three cards. Then if any player pays {2}, discard three cards."

    spell {
        effect = Effects.DrawCards(3) then
            Effects.AnyPlayerMayPay(Costs.pay.Mana("{2}"), consequence = Effects.Discard(3))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "44"
        artist = "Roger Raupp"
        flavorText = "\"The trick is to ask when no one's listening.\"\n—Alexi, zephyr mage"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81a59737-f06f-49b7-a490-3dc1115b47b7.jpg?1783945791"
        ruling("2004-10-04", "Each player (starting with the current player and going in turn order) gets the option to pay when this spell resolves.")
    }
}
