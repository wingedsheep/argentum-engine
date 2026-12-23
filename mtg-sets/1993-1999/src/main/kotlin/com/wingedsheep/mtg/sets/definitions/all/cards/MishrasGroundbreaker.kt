package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MishrasGroundbreaker = card("Mishra's Groundbreaker") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice this artifact: Target land becomes a 3/3 artifact creature that's still a land. " +
        "(This effect lasts indefinitely.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val land = target(TargetFilter.Land)
        effect = Effects.BecomeCreature(
            target = land, power = 3, toughness = 3,
            addTypes = setOf(CardType.ARTIFACT.name),
            duration = Duration.Permanent
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "123"
        artist = "Randy Gallegos"
        flavorText = "The very ground yielded to Mishra's wishes."
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74e2dc26-30aa-4e20-84b0-ea4be8894475.jpg?1783947162"
        ruling("2008-10-01", "The ability’s effect has no duration. The affected land will remain an artifact, creature, and land until the game ends, it leaves the battlefield, or some other effect changes its types.")
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
    }
}
