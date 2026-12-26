package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RhysticTutor = card("Rhystic Tutor") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Unless any player pays {2}, search your library for a card, put that card into your hand, then " +
        "shuffle."

    spell {
        effect = Effects.UnlessAnyPlayerPays(Costs.pay.Mana("{2}"), Patterns.Library.searchLibrary())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Dan Frazier"
        flavorText = "Any lock can be undone, any secret revealed."
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e02c1609-9cac-460f-8504-a84e28c340c1.jpg?1783945781"
    }
}
