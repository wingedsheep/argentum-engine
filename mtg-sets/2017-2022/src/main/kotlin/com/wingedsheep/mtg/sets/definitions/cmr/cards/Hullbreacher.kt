package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DrawStepFirstCard
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Hullbreacher = card("Hullbreacher") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Pirate"
    power = 3
    toughness = 2
    oracleText = "Flash\n" +
        "If an opponent would draw a card except the first one they draw in each of their draw " +
        "steps, instead you create a Treasure token. (It's an artifact with \"{T}, Sacrifice this " +
        "token: Add one mana of any color.\")"

    keywords(Keyword.FLASH)

    replacementEffect(
        ReplaceDrawWith(
            replacementEffect = Effects.CreateTreasure(
                controller = EffectTarget.PlayerRef(Player.ControllerOfSource),
                imageUri = "https://cards.scryfall.io/normal/front/2/8/284ec798-2725-4741-8748-578c259d0623.jpg?1783928585"
            ),
            appliesTo = EventPattern.DrawEvent(
                player = Player.EachOpponent,
                firstInDrawStep = DrawStepFirstCard.EXCLUDED,
            ),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Sidharth Chaturvedi"
        flavorText = "\"I don't need a map to find riches.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4df8aabc-7fcb-4b7b-980b-18f499e6c170.jpg?1783928862"
        ruling("2020-11-10", "If you control multiple Hullbreachers while an opponent would draw a card except their first one in their draw step, you'll create only one Treasure.")
    }
}
