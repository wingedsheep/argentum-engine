package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Mach1SwoopingScoundrel = card("MACH-1, Swooping Scoundrel") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact Creature — Human Villain"
    power = 1
    toughness = 3
    oracleText = "Flying\n" +
        "When MACH-1 enters and whenever you gain life, surveil 1. This ability triggers only once each " +
        "turn. (To surveil 1, look at the top card of your library. You may put it into your graveyard.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.you.gainsLife())
        oncePerTurn = true
        effect = Effects.Surveil(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "662"
        artist = "Fesbra"
        flavorText = "He's an ace pilot and fighter jet, all in one."
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3933900-a6f7-411c-be2a-96fe7c28f972.jpg?1783903060"
    }
}
