package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

/**
 * Soul Conduit
 * {6}
 * Artifact
 * {6}, {T}: Two target players exchange life totals.
 *
 * "Two target players" is one count-2 requirement, so the two players are distinct (the controller
 * may be one of them). The exchange is life gain/loss; if either player can't make their side of it,
 * the whole exchange doesn't happen (handled by ExchangeLifeTotals).
 */
val SoulConduit = card("Soul Conduit") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{6}, {T}: Two target players exchange life totals."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{6}"), Costs.Tap)
        val (firstPlayer, secondPlayer) = targets(TargetPlayer(count = 2))
        effect = Effects.ExchangeLifeTotals(target = secondPlayer, player = firstPlayer)
        description = "{6}, {T}: Two target players exchange life totals."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "158"
        artist = "Brad Rigney"
        flavorText = "\"You have an unhealthy attachment to your selfhood. I can help you with that.\"\n—Malcator, Executor of Synthesis"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa7e4989-cba7-4e0c-bb9d-140af6c006c3.jpg?1783941290"
    }
}
