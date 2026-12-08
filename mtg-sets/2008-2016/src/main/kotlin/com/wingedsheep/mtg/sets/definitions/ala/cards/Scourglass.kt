package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.GameObjectFilter

/**
 * Scourglass — Shards of Alara #25 (canonical printing)
 * {3}{W}{W} · Artifact
 *
 * {T}, Sacrifice this artifact: Destroy all permanents except for artifacts and lands. Activate only
 * during your upkeep.
 *
 * "During your upkeep" is your turn AND the upkeep step, the same pairing Svyelunite Priest uses.
 */
val Scourglass = card("Scourglass") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice this artifact: Destroy all permanents except for artifacts and lands. " +
        "Activate only during your upkeep."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP)
            )
        )
        effect = Effects.DestroyAll(GameObjectFilter.NonlandPermanent and GameObjectFilter.Nonartifact)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Matt Cavotta"
        flavorText = "\"Soon I will sleep, eyes closing to a world tarnished with flesh, and then wake to a " +
            "polished vision.\"\n—Sharuum"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8993b57-3060-45ca-80ed-3366784ec61d.jpg?1783942579"
    }
}
