package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val OniOfWildPlaces = card("Oni of Wild Places") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Demon Spirit"
    power = 6
    toughness = 5
    oracleText = "Haste\n" +
        "At the beginning of your upkeep, return a red creature you control to its owner's hand."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val red = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature.withColor(Color.RED)))
            run(Effects.ReturnToHand(chooseExactly(1, from = red).asTarget))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Mark Tedin"
        flavorText = "The oni leapt easily from peak to peak, toying with its victims, its voice a purr from the rumbling depths of nightmare."
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70bf61b5-cb7e-4303-a6b4-4abc8332fd58.jpg?1783944145"
    }
}
