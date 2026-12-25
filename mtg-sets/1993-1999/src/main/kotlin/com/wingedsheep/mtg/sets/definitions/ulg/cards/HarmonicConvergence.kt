package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val HarmonicConvergence = card("Harmonic Convergence") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Put all enchantments on top of their owners' libraries."

    spell {
        effect = Effects.Pipeline {
            val enchantments = gather(GameObjectFilter.Enchantment)
            forEachPlayer(Player.ActivePlayerFirst) {
                toLibraryTop(filter(enchantments, GameObjectFilter.Any.ownedByYou()))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "103"
        artist = "John Avon"
        flavorText = "When the eternal stars align, can mere mortals resist?"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5aafc380-cf4d-4843-b9c3-c389d9c5e942.jpg?1783946230"
        ruling("2004-10-04", "If any player needs to put more than one enchantment on top of their library, they choose the order.")
    }
}
