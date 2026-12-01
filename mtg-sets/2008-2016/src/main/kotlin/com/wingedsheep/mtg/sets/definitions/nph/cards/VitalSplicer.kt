package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vital Splicer
 * {3}{G}
 * Creature — Phyrexian Human Artificer
 * 1/1
 * When this creature enters, create a 3/3 colorless Phyrexian Golem artifact creature token.
 * {1}: Regenerate target Golem you control.
 */
val VitalSplicer = card("Vital Splicer") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Human Artificer"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, create a 3/3 colorless Phyrexian Golem artifact creature token.\n" +
        "{1}: Regenerate target Golem you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 3,
            toughness = 3,
            creatureTypes = setOf("Phyrexian", "Golem"),
            artifactToken = true
        )
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        val golem = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Golem").youControl()))
        effect = Effects.Regenerate(golem)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/273b982d-bca2-4418-8618-c711d28fc901.jpg?1783941298"
    }
}
