package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val Pyromatics = card("Pyromatics") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Replicate {1}{R} (When you cast this spell, copy it for each time you paid its replicate cost. You may choose new targets for the copies.)\n" +
        "Pyromatics deals 1 damage to any target."

    keywordAbility(KeywordAbility.replicate("{1}{R}"))

    spell {
        val recipient = target(Targets.Any)
        effect = Effects.DealDamage(1, recipient)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "72"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c22c9dab-e8d5-48b3-8fd2-9f4138ee0c7c.jpg"
    }
}
