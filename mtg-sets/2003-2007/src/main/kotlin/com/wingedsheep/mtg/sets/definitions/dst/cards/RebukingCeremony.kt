package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val RebukingCeremony = card("Rebuking Ceremony") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Put two target artifacts on top of their owners' libraries."

    spell {
        targets(TargetFilter.Artifact, 2)
        effect = Effects.Pipeline {
            val artifacts = gather(CardSource.ChosenTargets)
            forEachPlayer(Player.ActivePlayerFirst) {
                toLibraryTop(filter(artifacts, GameObjectFilter.Any.ownedByYou()))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Ittoku"
        flavorText = "From the Radix at the hub of the Tangle all the way out to the Edges of Forgetting, a Viridian elf's life is built around the temporary."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/5940ed12-5224-4aed-9edc-dd4190691ee9.jpg?1783944434"
        ruling("2004-12-01", "If both cards are owned by the same player, that player decides their order on top of their library.")
    }
}
