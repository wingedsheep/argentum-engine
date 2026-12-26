package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ZoneChangeCause

val SpiritualFocus = card("Spiritual Focus") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a spell or ability an opponent controls causes you to discard a card, you gain 2 life " +
        "and you may draw a card."

    triggeredAbility {
        trigger = Triggers.you.discards(cause = ZoneChangeCause.DiscardedByOpponentEffect)
        effect = Effects.GainLife(2) then Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Andrew Goldhawk"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/8521ae08-eb46-45ff-8fc4-62d8b07cfac2.jpg?1783945973"
    }
}
