package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.teamwork
import com.wingedsheep.sdk.model.Rarity

val TimelineInquiry = card("Timeline Inquiry") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Teamwork 2 (As an additional cost to cast this spell, you may tap any number of creatures you " +
        "control with total power 2 or more.)\n" +
        "Draw three cards. Then discard a card unless this spell was cast using teamwork."

    teamwork(2)

    spell {
        effect = Effects.DrawCards(3) then Effects.If(Conditions.Not(Conditions.TeamworkWasPaid), Effects.Discard(1))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "641"
        artist = "Toni Infante"
        flavorText = "At the Time Variance Authority, Chronomonitors ceaselessly scan existence for temporal misconduct."
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30a0db77-4427-42e5-b009-a1564cbe64c0.jpg?1783903067"
    }
}
