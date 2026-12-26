package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CoffinPuppets = card("Coffin Puppets") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 3
    oracleText = "Sacrifice two lands: Return this card from your graveyard to the battlefield. Activate only " +
        "during your upkeep and only if you control a Swamp."

    activatedAbility {
        cost = Costs.SacrificeMultiple(2, GameObjectFilter.Land)
        activateFromZone = Zone.GRAVEYARD
        restrictions = listOf(
            ActivationRestriction.OnlyDuringYourTurn,
            ActivationRestriction.DuringStep(Step.UPKEEP),
            ActivationRestriction.OnlyIfCondition(Conditions.YouControl(Filters.SwampCard))
        )
        effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Arnie Swekel"
        flavorText = "The ground won't accept them."
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afcda8e4-d3dc-44f8-b277-b61fa261666b.jpg?1783945785"
        ruling("2004-10-04", "The ability works even if you sacrifice your last swamp to activate it. It only checks for a swamp on activation.")
    }
}
