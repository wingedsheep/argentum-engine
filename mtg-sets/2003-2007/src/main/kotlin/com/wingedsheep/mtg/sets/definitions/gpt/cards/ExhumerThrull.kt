package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.haunt
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ExhumerThrull = card("Exhumer Thrull") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Thrull"
    power = 3
    toughness = 3
    oracleText = "Haunt (When this creature dies, exile it haunting target creature.)\n" +
        "When this creature enters or the creature it haunts dies, return target creature card from your graveyard to your hand."

    haunt {
        effect = Effects.ReturnToHand(target(TargetFilter.CreatureInYourGraveyard))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Warren Mahy"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8c53fda-3768-4cc5-8ca3-a60805c340ba.jpg"
        ruling("2006-02-01", "If you own the creature Exhumer Thrull was haunting, that creature will generally be a legal target for the haunt trigger to return to your hand.")
    }
}
