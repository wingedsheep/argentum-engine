package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.inCollection
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val DiscerningTaste = card("Discerning Taste") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Look at the top four cards of your library. Put one of them into your hand and the rest into your graveyard. You gain life equal to the greatest power among creature cards put into your graveyard this way."

    spell {
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(4))
            val (chosen, rest) = chooseExactlySplit(1, top, prompt = "Choose a card to put into your hand")
            toHand(chosen)
            val milled = moveTracked(rest, CardDestination.ToZone(Zone.GRAVEYARD))
            val creatures = GameObjectFilter.Creature.inCollection(milled)
            run(Effects.GainLife(DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, creatures).maxPower()))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "82"
        artist = "Aaron Miller"
        flavorText = "\"Everyone loves a dash of crushed pixie . . . except the pixie.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f395828-9d6d-4ffa-be92-b681350031b0.jpg?1783926863"
    }
}
