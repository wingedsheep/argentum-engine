package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ReclamationSpecialist = card("Reclamation Specialist") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Borg"
    power = 2
    toughness = 2
    oracleText = "{1}, Sacrifice an artifact creature: Draw a card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.ArtifactCreature))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Sean Vo"
        flavorText = "\"Knowledge lives on in the Collective as software. Components are repurposed for other drones. Not the file backup I'd prefer, but I suppose it is technically immortality.\"\n—The Doctor"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a7a48bb-5a47-4210-bb98-ef9208942303.jpg?1793020975"
    }
}
