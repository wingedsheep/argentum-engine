package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

val Zoologist = card("Zoologist") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 2
    oracleText = "{3}{G}, {T}: Reveal the top card of your library. If it's a creature card, put it onto the " +
        "battlefield. Otherwise, put it into your graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{G}"), Costs.Tap)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            reveal(top)
            val (creature, other) = selectAllSplit(top, GameObjectFilter.Creature)
            move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
            toGraveyard(other)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "285"
        artist = "Alex Horley-Orlandelli"
        flavorText = "\"With friends like these, who needs people?\""
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be645675-d263-42c4-9e71-f98cf4c2aab5.jpg?1783945207"
    }
}
