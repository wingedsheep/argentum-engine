package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.EffectChoice

val AbundantHarvest = card("Abundant Harvest") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Choose land or nonland. Reveal cards from the top of your library until you reveal a card of the " +
        "chosen kind. Put that card into your hand and the rest on the bottom of your library in a random " +
        "order."

    fun harvest(kind: GameObjectFilter) = Effects.Pipeline {
        val (hit, seen) = gatherUntilMatch(kind)
        reveal(seen)
        toHand(hit)
        toLibraryBottom(exclude(seen, hit), order = CardOrder.Random)
    }

    spell {
        effect = Effects.ChooseAction(
            listOf(
                EffectChoice("Land", harvest(GameObjectFilter.Land)),
                EffectChoice("Nonland", harvest(GameObjectFilter.Nonland))
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "147"
        artist = "Iris Compiet"
        flavorText = "\"Gaea knows what you need. Do you?\""
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5ad86b17-3fed-418a-938c-c49adb409531.jpg?1783926837"
    }
}
