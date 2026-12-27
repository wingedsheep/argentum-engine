package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity


/**
 * Teroh's Faithful
 * {3}{W}
 * Creature — Human Cleric
 * 1/4
 * When this creature enters, you gain 4 life.
 */
val TerohsFaithful = card("Teroh's Faithful") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    oracleText = "When this creature enters, you gain 4 life."
    power = 1
    toughness = 4
    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(4)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "18"
        artist = "Tim Hildebrandt"
        flavorText = "The light of reason follows them even into battle."
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bff8cf45-c84f-49d7-ad3d-b5e046286cb3.jpg"
    }
}
