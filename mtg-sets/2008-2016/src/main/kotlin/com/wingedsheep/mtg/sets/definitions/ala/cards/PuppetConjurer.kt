package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Puppet Conjurer
 * {1}{B}
 * Artifact Creature — Human Wizard
 * 1/2
 * {U}, {T}: Create a 0/1 blue Homunculus artifact creature token.
 * At the beginning of your upkeep, sacrifice a Homunculus.
 */
val PuppetConjurer = card("Puppet Conjurer") {
    manaCost = "{1}{B}"
    colorIdentity = "UB"
    typeLine = "Artifact Creature — Human Wizard"
    power = 1
    toughness = 2
    oracleText = "{U}, {T}: Create a 0/1 blue Homunculus artifact creature token.\n" +
        "At the beginning of your upkeep, sacrifice a Homunculus."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 0,
            toughness = 1,
            colors = setOf(Color.BLUE),
            creatureTypes = setOf("Homunculus"),
            artifactToken = true,
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.SacrificeOwn(GameObjectFilter.Permanent.withSubtype("Homunculus"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "Steven Belledin"
        flavorText = "He scowls at his imperfect creation, then crushes it to scrap. He salvages the etherium and begins anew."
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc6ee904-95ca-4ec3-ad7d-ee084aa0c00f.jpg?1783942565"
        ruling(
            "2008-10-01",
            "The Homunculus you sacrifice due to the second ability isn't limited to being a Homunculus token " +
                "put onto the battlefield by Puppet Conjurer.",
        )
        ruling(
            "2008-10-01",
            "If you control no Homunculi when the second ability resolves, nothing happens. There's no penalty " +
                "for failing to sacrifice a Homunculus.",
        )
    }
}
