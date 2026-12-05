package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Keening Stone
 * {6}
 * Artifact
 * {5}, {T}: Target player mills X cards, where X is the number of cards in that player's graveyard.
 *
 * X is read at resolution off the targeted player's own graveyard (Traumatize's shape).
 */
val KeeningStone = card("Keening Stone") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{5}, {T}: Target player mills X cards, where X is the number of cards in that player's graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.Tap)
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(
            DynamicAmounts.zone(player.asPlayer, Zone.GRAVEYARD).count(),
            player
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "219"
        artist = "Jung Park"
        flavorText = "As it spins, dead voices shriek in an ever-increasing cacophony, rending the mind asunder."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6f9355b-3a3e-417c-9fbc-afddb4d8f9af.jpg?1783941956"
        ruling(
            "2010-06-15",
            "The value of X is determined as the ability starts to resolve. If the targeted player has five cards in their graveyard at that time, for example, this ability will put five more cards into that graveyard from the top of that player's library.",
        )
    }
}
