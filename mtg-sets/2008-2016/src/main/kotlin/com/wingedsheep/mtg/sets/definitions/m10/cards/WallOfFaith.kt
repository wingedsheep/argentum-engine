package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Wall of Faith
 * {3}{W}
 * Creature — Wall
 * 0/5
 * Defender (This creature can't attack.)
 * {W}: This creature gets +0/+1 until end of turn.
 */
val WallOfFaith = card("Wall of Faith") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 5
    oracleText = "Defender (This creature can't attack.)\n" +
        "{W}: This creature gets +0/+1 until end of turn."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.ModifyStats(0, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "40"
        artist = "Martina Pilcerova"
        flavorText = "\"This is a fine suit, armorsmith. I will be safe from harm. If only you could forge rings to mail the rest of my people . . .\"\n" +
            "—Lord Hilneth"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05f30f77-75ea-4145-a4a1-106cc547f482.jpg"
    }
}
