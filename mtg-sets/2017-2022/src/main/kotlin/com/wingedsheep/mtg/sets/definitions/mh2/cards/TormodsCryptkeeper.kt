package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val TormodsCryptkeeper = card("Tormod's Cryptkeeper") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 2
    oracleText = "Vigilance\n" +
        "{T}, Sacrifice this creature: Exile target player's graveyard."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val cryptGraveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, player.asPlayer))
            exile(cryptGraveyard, player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "239"
        artist = "Greg Staples"
        flavorText = "It guards not a body, but a secret."
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05900f1d-f065-4656-a8a2-2f719d3fdea8.jpg?1783926800"
    }
}
