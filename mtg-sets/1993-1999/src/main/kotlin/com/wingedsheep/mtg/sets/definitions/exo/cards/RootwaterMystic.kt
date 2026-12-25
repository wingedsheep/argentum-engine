package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val RootwaterMystic = card("Rootwater Mystic") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 1
    oracleText = "{1}{U}: Look at the top card of target player's library."

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            gather(CardSource.TopOfLibrary(1, t.asPlayer))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44"
        artist = "Michael Sutfin"
        flavorText = "\"Read the roots tell the tale\nFuture forms in waving weeds\nHigher than truth is hope.\"\n—*Rootwater Saga*"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94af81f2-383c-4129-b8dc-60633c3f4ea1.jpg?1783946522"
    }
}
