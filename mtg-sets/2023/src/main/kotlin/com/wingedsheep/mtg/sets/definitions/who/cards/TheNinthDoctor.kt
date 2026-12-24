package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TheNinthDoctor = card("The Ninth Doctor") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 2
    toughness = 4
    oracleText = "Haste\n" +
        "Into the TARDIS — Whenever The Ninth Doctor becomes untapped during your untap step, you get an " +
        "additional upkeep step after this step."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.becomesUntapped()
        triggerRestriction = Conditions.IsInStep(Step.UNTAP)
        effect = Effects.AddAdditionalUpkeepSteps(1, afterThisStep = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "148"
        artist = "Colin Boyer"
        flavorText = "\"Fantastic!\""
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74785b3b-44df-4555-a036-082572b7f4e7.jpg?1783914627"
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "The Ninth Doctor's ability triggers during the untap step and goes onto the stack at the beginning of the next step (usually the upkeep). The additional upkeep is taken after that step, not after the untap step.")
    }
}
