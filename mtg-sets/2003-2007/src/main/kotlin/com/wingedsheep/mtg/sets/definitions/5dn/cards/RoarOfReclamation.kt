package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val RoarOfReclamation = card("Roar of Reclamation") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Each player returns all artifact cards from their graveyard to the battlefield."

    spell {
        effect = Effects.Pipeline {
            val artifacts = gather(Zone.GRAVEYARD, Player.Each, GameObjectFilter.Artifact)
            move(artifacts, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Justin Sweet"
        flavorText = "\"Yesterday's relics will determine the outcome of tomorrow's war.\"\n—Ushanti, leonin seer"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d560e242-44ef-4162-8589-965897e4cdad.jpg?1783944409"
    }
}
