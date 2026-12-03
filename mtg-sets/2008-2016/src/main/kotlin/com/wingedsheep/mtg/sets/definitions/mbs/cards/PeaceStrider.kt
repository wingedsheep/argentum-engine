package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Peace Strider
 * {4}
 * Artifact Creature — Construct
 * 3/3
 * When this creature enters, you gain 3 life.
 */
val PeaceStrider = card("Peace Strider") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, you gain 3 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(3)
        description = "When this creature enters, you gain 3 life."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "119"
        artist = "Igor Kieryluk"
        flavorText = "\"The Vanished must have sent it from beyond to aid us in this struggle.\"\n—Kessla, Sylvok shaman"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55710eb0-ae16-420a-9f99-6a245e0f4c14.jpg"
    }
}
