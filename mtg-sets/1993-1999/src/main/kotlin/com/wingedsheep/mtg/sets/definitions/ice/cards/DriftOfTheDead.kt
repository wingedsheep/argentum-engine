package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val DriftOfTheDead = card("Drift of the Dead") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Wall"
    oracleText = "Defender (This creature can't attack.)\n" +
        "Drift of the Dead's power and toughness are each equal to the number of snow lands you control."

    keywords(Keyword.DEFENDER)

    dynamicStats(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.snow()).count())

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "123"
        artist = "Brian Snõddy"
        flavorText = "\"Take their dead, and entomb them in the snow. Risen, they shall serve a new purpose.\"\n—Lim-Dûl, the Necromancer"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8b65656-9f8c-4179-81aa-4b15d8280baa.jpg?1783947503"
    }
}
