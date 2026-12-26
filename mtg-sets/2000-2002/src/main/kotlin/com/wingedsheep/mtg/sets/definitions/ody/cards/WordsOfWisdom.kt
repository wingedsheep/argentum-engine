package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val WordsOfWisdom = card("Words of Wisdom") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "You draw two cards, then each other player draws a card."

    spell {
        effect = Effects.DrawCards(2) then Effects.ForEachPlayer(Player.EachOtherPlayer, Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "114"
        artist = "Eric Peterson"
        flavorText = "Knowledge can't be kept in a bottle or sealed in a box. It yearns to be spread and shared."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0199cfb-5e44-40f0-b9cf-71473155eb94.jpg?1783945253"
    }
}
