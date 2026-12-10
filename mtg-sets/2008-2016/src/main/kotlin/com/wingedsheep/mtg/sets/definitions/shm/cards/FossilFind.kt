package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Fossil Find
 * {R/G}
 * Sorcery
 *
 * Return a card at random from your graveyard to your hand, then reorder your graveyard as you choose.
 *
 * The reorder ([Effects.ReorderGraveyard]) leaves every card where it is and only asks for an order
 * when the game tracks graveyard order (a card in it reads that order, as Nether Shadow does).
 */
val FossilFind = card("Fossil Find") {
    manaCost = "{R/G}"
    typeLine = "Sorcery"
    oracleText = "Return a card at random from your graveyard to your hand, then reorder your graveyard as you choose."

    spell {
        effect = Effects.Pipeline {
            val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You))
            val returned = chooseRandom(1, from = graveyard)
            toHand(returned)
            run(Effects.ReorderGraveyard())
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "206"
        artist = "Dave DeVries"
        flavorText = "\"Some secrets want to be revealed. They burst through the soil of their own accord.\"\n—Dindun of Kulrath Mine"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2ff61d34-f38f-440b-a234-7bb7251eb5b8.jpg?1783942723"
    }
}
