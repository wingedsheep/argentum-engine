package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCyclingToCardsInHand
import com.wingedsheep.sdk.scripting.KeywordAbility

val TectonicReformation = card("Tectonic Reformation") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Each land card in your hand has cycling {R}.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    staticAbility {
        ability = GrantCyclingToCardsInHand(filter = GameObjectFilter.Land, cycling = KeywordAbility.cycling("{R}"))
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "James Paick"
        flavorText = "Alone in the charred desolation of her kingdom, she regretted many things—most of all not acting sooner."
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36223e7e-bfa7-4393-b2a4-047f1dd30b93.jpg?1783933105"
    }
}
