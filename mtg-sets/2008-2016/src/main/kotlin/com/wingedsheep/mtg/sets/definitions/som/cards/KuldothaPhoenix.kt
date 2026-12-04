package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kuldotha Phoenix — Scars of Mirrodin #95
 * {2}{R}{R}{R} · Creature — Phoenix · 4/4
 *
 * Flying, haste
 * Metalcraft — {4}: Return this card from your graveyard to the battlefield. Activate only during
 * your upkeep and only if you control three or more artifacts.
 *
 * The graveyard activation is Firemane Angel's shape (`activateFromZone = GRAVEYARD`, your turn +
 * upkeep step), with metalcraft as an activation gate as on Argent Sphinx.
 */
val KuldothaPhoenix = card("Kuldotha Phoenix") {
    manaCost = "{2}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phoenix"
    power = 4
    toughness = 4
    oracleText = "Flying, haste\n" +
        "Metalcraft — {4}: Return this card from your graveyard to the battlefield. Activate only " +
        "during your upkeep and only if you control three or more artifacts."

    keywords(Keyword.FLYING, Keyword.HASTE)

    activatedAbility {
        cost = Costs.Mana("{4}")
        activateFromZone = Zone.GRAVEYARD
        effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP),
                ActivationRestriction.OnlyIfCondition(
                    Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)
                )
            )
        )
        description = "Return this card from your graveyard to the battlefield. Activate only during " +
            "your upkeep and only if you control three or more artifacts."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6bb79b56-81f1-417f-b5ad-030ad29f904b.jpg?1783941723"
        ruling("2011-01-01", "You can activate Kuldotha Phoenix's ability only if it's in your graveyard.")
    }
}
