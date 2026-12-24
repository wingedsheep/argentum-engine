package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val NimblewrightSchematic = card("Nimblewright Schematic") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When this artifact enters or is put into a graveyard from the battlefield, create a 1/1 colorless " +
        "Construct artifact creature token."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.dies())
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Construct"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/0/f/0f5715cf-fbf6-4b13-af91-525edc7706ea.jpg?1783922318"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "330"
        artist = "Jakub Kasper"
        flavorText = "\"While it is certainly a unique touch, Jan, does the mustache really need to be there?\"\n—High Artificer Andar Beech"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34282856-c0f1-4845-bfc8-537466c6a5bb.jpg?1783922667"
    }
}
