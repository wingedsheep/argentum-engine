package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Necrosavant = card("Necrosavant") {
    manaCost = "{3}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Giant"
    power = 5
    toughness = 5
    oracleText = "{3}{B}{B}, Sacrifice a creature: Return this card from your graveyard to the battlefield. " +
        "Activate only during your upkeep."

    activatedAbility {
        activateFromZone = Zone.GRAVEYARD
        cost = Costs.Composite(Costs.Mana("{3}{B}{B}"), Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "John Coulthart"
        flavorText = "\"Ah, I remember my first death.\"\n—Zarkuu, necrosavant"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e70cd5fa-ae66-4ea4-90d2-28af2aa34dd4.jpg?1783946995"
        ruling("2004-10-04", "The ability is activated while this card is in the graveyard.")
    }
}
