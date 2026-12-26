package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Confessor = card("Confessor") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "Whenever a player discards a card, you may gain 1 life."

    triggeredAbility {
        trigger = Triggers.anyPlayer.discards()
        effect = Effects.May(Effects.GainLife(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "John Avon"
        flavorText = "\"There will be gains for our losses. There will be rights for our wrongs.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/8/984c0bdb-e9e2-435e-aa68-2dbad52c3dbd.jpg?1783945281"
    }
}
