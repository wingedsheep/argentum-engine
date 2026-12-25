package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AtlanteanSkirmisher = card("Atlantean Skirmisher") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Rogue"
    power = 1
    toughness = 2
    oracleText = "Whenever this creature attacks, it connives. (Draw a card, then discard a card. If you discarded " +
        "a nonland card, put a +1/+1 counter on this creature.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Connive()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "616"
        artist = "Jeff Carpenter"
        flavorText = "\"Take away your air, and you're nothing but food for the crabs.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c95ad4af-bb71-4ca2-bcc0-2c27c3b9ecc3.jpg?1783903075"
    }
}
