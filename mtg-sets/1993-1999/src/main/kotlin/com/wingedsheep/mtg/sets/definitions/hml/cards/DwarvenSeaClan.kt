package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DwarvenSeaClan = card("Dwarven Sea Clan") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf"
    power = 1
    toughness = 1
    oracleText = "{T}: Choose target attacking or blocking creature whose controller controls an Island. This " +
        "creature deals 2 damage to that creature at end of combat. Activate only before the end of combat " +
        "step."

    activatedAbility {
        cost = Costs.Tap
        val combatant = target(TargetFilter(
            GameObjectFilter.Creature.attackingOrBlocking().controllerMeets(
                Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.ISLAND))
            )
        ))
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.DealDamage(2, combatant)
        )
        restrictions = listOf(ActivationRestriction.BeforeStep(Step.END_COMBAT))
        description = "{T}: Choose target attacking or blocking creature whose controller controls an Island. " +
            "This creature deals 2 damage to that creature at end of combat. Activate only before the end of combat step."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Amy Weber"
        flavorText = "\"No dwarf alive can best one of my crew dead.\"\n—Zeki, Reef Pirate"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4cb722d9-1998-4912-a6f2-4ffa8d21311a.jpg?1783947284"
        ruling("2008-08-01", "You can't target a creature if its controller doesn't control an Island as you are activating the ability, and the ability won't resolve if the creature's controller doesn't control an Island as the ability resolves.")
        ruling("2008-08-01", "If control of the targeted creature changes between the activating and resolution of the ability (ie, while it's on the stack), then the player who must control an Island as the ability resolves is the creature's new controller.")
    }
}
