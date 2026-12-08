package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Identity Crisis — Alara Reborn #81 (canonical printing)
 * {2}{W}{W}{B}{B}
 * Sorcery
 * Exile all cards from target player's hand and graveyard.
 *
 * Bojuka Bog's graveyard-exile pipeline with Worldfire's hand gather in front of it, both scoped to
 * the one target player.
 */
val IdentityCrisis = card("Identity Crisis") {
    manaCost = "{2}{W}{W}{B}{B}"
    colorIdentity = "BW"
    typeLine = "Sorcery"
    oracleText = "Exile all cards from target player's hand and graveyard."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            exile(gather(CardSource.FromZone(Zone.HAND, player.asPlayer)), player.asPlayer)
            exile(gather(CardSource.FromZone(Zone.GRAVEYARD, player.asPlayer)), player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Thomas M. Baxa"
        flavorText = "\"To join our ranks, one must be pure. To be pure, one must be blessed by etherium. " +
            "To be blessed, one must forget oneself.\"\n—Ethersworn prayer"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/930d0de1-39af-4b08-81a3-2cca8aae5d40.jpg?1783942424"
    }
}
