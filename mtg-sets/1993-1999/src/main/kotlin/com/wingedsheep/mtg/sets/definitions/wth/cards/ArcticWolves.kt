package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val ArcticWolves = card("Arctic Wolves") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wolf"
    power = 4
    toughness = 5
    oracleText = "Cumulative upkeep {2} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "When this creature enters, draw a card."

    cumulativeUpkeep(ManaCost.parse("{2}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "118"
        artist = "Steve White"
        flavorText = "\"No matter where we cat warriors go in the world, those stupid slobberers find us.\"\n—Mirri of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5fb56a2-5138-4c31-aa4b-0824a1a24573.jpg?1783946722"
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it’s not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can’t be made. For example, if a permanent with “cumulative upkeep {1}” has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
