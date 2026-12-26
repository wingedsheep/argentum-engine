package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination

val ThranFoundry = card("Thran Foundry") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}, Exile this artifact: Target player shuffles their graveyard into their library."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.ExileSelf)
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, t.asPlayer)
            move(cards, CardDestination.ToZone(Zone.LIBRARY, t.asPlayer))
            run(Effects.ShuffleLibrary(t))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "140"
        artist = "John Zeleznik"
        flavorText = "\"What we do not use up, we use again.\"\n—Urza"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9cdc0d42-d96f-490f-87cb-3577dfdce807.jpg?1783946054"
    }
}
