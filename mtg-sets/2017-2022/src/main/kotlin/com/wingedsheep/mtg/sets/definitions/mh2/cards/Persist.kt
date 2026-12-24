package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Persist = card("Persist") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return target nonlegendary creature card from your graveyard to the battlefield with a -1/-1 " +
        "counter on it."

    spell {
        val t = target(TargetFilter.CreatureInYourGraveyard.nonlegendary())
        effect = Effects.Move(
            t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD,
            addCounterType = CounterType.MINUS_ONE_MINUS_ONE
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Milivoj Ćeran"
        flavorText = "In the tight-knit doun of Mistmeadow, death is less important than duty."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90f390c3-af1c-424f-9721-e26e9321e5a3.jpg?1797747456"
    }
}
