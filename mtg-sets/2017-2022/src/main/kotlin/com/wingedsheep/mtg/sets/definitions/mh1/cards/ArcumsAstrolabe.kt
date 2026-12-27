package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ArcumsAstrolabe = card("Arcum's Astrolabe") {
    manaCost = "{S}"
    colorIdentity = ""
    typeLine = "Snow Artifact"
    oracleText = "({S} can be paid with one mana from a snow source.)\n" +
        "When this artifact enters, draw a card.\n" +
        "{1}, {T}: Add one mana of any color."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        manaAbility = true
        effect = Effects.AddAnyColorMana(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "220"
        artist = "Igor Kieryluk"
        flavorText = "Though the Time of Ice has ended, its relics still slumber in New Argive."
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2462fdf-a594-47d0-8e10-b55901e350d9.jpg?1783933075"
    }
}
