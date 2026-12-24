package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val IronSuitcase = card("Iron Suitcase") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When this artifact enters, scry 2. (Look at the top two cards of your library, then put any " +
        "number of them on the bottom and the rest on top in any order.)\n" +
        "{3}: This artifact becomes a 3/3 Construct artifact creature with flying until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Scry(2)
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.BecomeCreature(
            power = DynamicAmounts.fixed(3), toughness = DynamicAmounts.fixed(3),
            keywords = setOf(Keyword.FLYING), creatureTypes = setOf("Construct")
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "750"
        artist = "Kevin Glint"
        flavorText = "Iron Man always has a spare suit on hand."
        imageUri = "https://cards.scryfall.io/normal/front/0/1/018d8d89-c90e-4245-93d3-6f8af4c95f81.jpg?1783903028"
    }
}
