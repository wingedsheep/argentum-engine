package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val Lychguard = card("Lychguard") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron"
    power = 2
    toughness = 3
    oracleText = "Guardian Protocols — {3}{B}, Sacrifice this creature: Return all legendary creature cards from " +
        "your graveyard to your hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{B}"), Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            val legends = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature.legendary()))
            toHand(legends)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Games Workshop"
        flavorText = "\"Only the deathless can truly comprehend the burden of unfailing loyalty.\"\n—Vargard Obyron of the Sautekh Dynasty"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/6737a276-b5e9-4c55-b995-ada96eca4e6e.jpg?1783920922"
    }
}
