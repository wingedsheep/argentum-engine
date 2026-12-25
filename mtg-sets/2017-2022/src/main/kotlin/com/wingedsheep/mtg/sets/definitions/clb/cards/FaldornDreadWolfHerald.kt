package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

val FaldornDreadWolfHerald = card("Faldorn, Dread Wolf Herald") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Druid"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a spell from exile or a land you control enters from exile, create a 2/2 green " +
        "Wolf creature token.\n" +
        "{1}, {T}, Discard a card: Exile the top card of your library. You may play it this turn."

    triggeredAbility {
        trigger = Triggers.or(Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZone(Zone.EXILE))), Triggers.a(GameObjectFilter.Land.youControl()).enters(from = Zone.EXILE))
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Wolf"),
            colors = setOf(Color.GREEN),
            imageUri = "https://cards.scryfall.io/normal/front/8/1/81605b8d-cf1d-49dc-aebb-a857d6796a77.jpg?1783922305"
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.DiscardCard)
        effect = Patterns.Exile.impulse(1, MayPlayExpiry.EndOfTurn)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "641"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6ba78cd7-a3b6-4ef2-b6b7-3416c0ba61f1.jpg?1783922525"
        ruling("2022-06-10", "You must pay all costs and follow all normal timing rules for cards played this way. For example, you may only play a land from exile this way during your main phase while the stack is empty, and only if you haven't played a land yet this turn.")
    }
}
