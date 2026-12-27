package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.haunt
import com.wingedsheep.sdk.model.Rarity

val CryOfContrition = card("Cry of Contrition") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player discards a card.\n" +
        "Haunt (When this spell card is put into a graveyard after resolving, exile it haunting target creature.)\n" +
        "When the creature this card haunts dies, target player discards a card."

    haunt {
        effect = Effects.Discard(1, target(Targets.Player))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62016f24-3f40-406b-8e29-30a6545d0fc1.jpg"
    }
}
