package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AtrociousExperiment = card("Atrocious Experiment") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player mills two cards, draws two cards, and loses 2 life. (To mill a card, a player puts " +
        "the top card of their library into their graveyard.)"

    spell {
        val t = target(Targets.Player)
        effect = Patterns.Library.mill(2, t) then Effects.DrawCards(2, t) then Effects.LoseLife(2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "115"
        artist = "SUZHIHUI"
        flavorText = "There is no line Jon Irenicus would not cross to regain his lost immortality."
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6098b4a-a92f-4477-8122-5913ac9247f8.jpg?1783922767"
    }
}
