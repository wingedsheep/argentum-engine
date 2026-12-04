package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mystifying Maze
 * Land
 *
 * {T}: Add {C}.
 * {4}, {T}: Exile target attacking creature an opponent controls. At the beginning of the next end
 * step, return it to the battlefield tapped under its owner's control.
 *
 * Long Road Home's shape: exile, then a delayed end-step `Move` of the same card, here with
 * [ZonePlacement.Tapped]. The returning card is a new object, so it is no longer attacking; an
 * exiled token ceases to exist and never comes back.
 */
val MystifyingMaze = card("Mystifying Maze") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n{4}, {T}: Exile target attacking creature an opponent controls. " +
        "At the beginning of the next end step, return it to the battlefield tapped under its owner's control."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        val attacker = target(TargetFilter.AttackingCreature.opponentControls())
        effect = Effects.Exile(attacker) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Move(attacker, Zone.BATTLEFIELD, placement = ZonePlacement.Tapped)
            )
        description = "{4}, {T}: Exile target attacking creature an opponent controls. At the beginning " +
            "of the next end step, return it to the battlefield tapped under its owner's control."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "226"
        artist = "Robh Ruppel"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16e92409-d301-49f5-a8a9-acd531a928d4.jpg?1783941787"
    }
}
