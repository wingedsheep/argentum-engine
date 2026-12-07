package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Mirror of Fate
 * {5}
 * Artifact
 * {T}, Sacrifice this artifact: Choose up to seven face-up exiled cards you own. Exile all the cards
 * from your library, then put the chosen cards on top of your library.
 *
 * The choice is made on resolution (ruling), so it is gathered first: every card you own in exile
 * that is face up — cards exiled face down (foretell, hideaway, morph-style riders) carry a
 * `FaceDownComponent` and fail `faceUp()`. The library is then gathered and exiled (face up, so the
 * cards exiled this way are never among the chosen), and the chosen cards go on top in the order
 * you choose.
 */
val MirrorOfFate = card("Mirror of Fate") {
    manaCost = "{5}"
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice this artifact: Choose up to seven face-up exiled cards you own. " +
        "Exile all the cards from your library, then put the chosen cards on top of your library."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            val exiled = gather(
                CardSource.FromZone(Zone.EXILE, Player.You, GameObjectFilter.Any.faceUp().ownedByYou())
            )
            val chosen = chooseUpTo(
                7,
                from = exiled,
                prompt = "Choose up to seven face-up exiled cards to put on top of your library",
                selectedLabel = "Put on top",
                remainderLabel = "Leave in exile",
            )
            val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.You))
            exile(library)
            toLibraryTop(chosen, Player.You, CardOrder.ControllerChooses)
        }
        description = "Choose up to seven face-up exiled cards you own. Exile your library, then put the " +
            "chosen cards on top of it."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "215"
        artist = "Alan Pollack"
        flavorText = "As the glass shattered, forgotten realities and dead memories came flooding back."
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08b480c8-d899-4e63-b0e2-f4bec3a3ca4f.jpg?1783942356"
        ruling("2009-10-01", "You don't choose the exiled cards until Mirror of Fate's ability resolves. It doesn't matter how they wound up in the exile zone.")
        ruling("2009-10-01", "Exiled cards are face up by default; they're face down only if the effect that exiled them said so. For example, the cards from your library that Mirror of Fate exiles are exiled face up.")
        ruling("2009-10-01", "You choose the order that the chosen cards are put on top of your library. You don't have to show anyone else that order.")
    }
}
