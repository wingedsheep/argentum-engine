package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

val WoodSage = card("Wood Sage") {
    manaCost = "{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 1
    oracleText = "{T}: Choose a creature card name. Reveal the top four cards of your library and put all of them " +
        "with that name into your hand. Put the rest into your graveyard."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val name = chooseCardName(pool = CardNamePool.CREATURE)
            val cards = gather(CardSource.TopOfLibrary(4), revealed = true)
            val (matches, rest) = filterSplit(cards, GameObjectFilter.Any.namedFromVariable(name))
            toHand(matches)
            toGraveyard(rest)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "275"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b073ac1-be1b-49c0-98b4-bf8165e2f872.jpg?1783946608"
    }
}
