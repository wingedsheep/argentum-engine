package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.haunt
import com.wingedsheep.sdk.model.Rarity

val BlindHunter = card("Blind Hunter") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Bat"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Haunt (When this creature dies, exile it haunting target creature.)\n" +
        "When this creature enters or the creature it haunts dies, target player loses 2 life and you gain 2 life."

    keywords(Keyword.FLYING)

    haunt {
        effect = Effects.LoseLife(2, target(Targets.Player)) then Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "102"
        artist = "Warren Mahy"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be1c8995-be36-43f6-9bd7-7b8712894331.jpg"
    }
}
