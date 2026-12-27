package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val CacklingFlames = card("Cackling Flames") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Cackling Flames deals 3 damage to any target.\n" +
        "Hellbent — Cackling Flames deals 5 damage instead if you have no cards in hand."

    spell {
        val victim = target(Targets.Any)
        effect = Effects.If(
            condition = Conditions.EmptyHand,
            then = Effects.DealDamage(5, victim),
            otherwise = Effects.DealDamage(3, victim)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Shishizaru"
        flavorText = "\"I like a little entertainment with my dinner.\"\n—Rakdos"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a54a371e-fb82-41f1-892c-975f932b668e.jpg?1783943423"
    }
}
