package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ThopterShop = card("Thopter Shop") {
    manaCost = "{3}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "Whenever one or more artifact creatures you control die, draw a card. This ability triggers only " +
        "once each turn.\n" +
        "{2}{W}, {T}: Create a 1/1 colorless Thopter artifact creature token with flying."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.ArtifactCreature.youControl()).dies()
        oncePerTurn = true
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{W}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Thopter"),
            keywords = setOf(Keyword.FLYING),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/4/5/4501d15d-d306-4372-9516-bd63cf788f45.jpg?1783919902"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Craig J Spearing"
        flavorText = "Rushed repairs once sent a thopter back to combat with a mechanic's still-warm lunch in the gunner's seat."
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e72a798b-8dab-41f4-9c2d-1d461e1b46c5.jpg?1783919718"
    }
}
