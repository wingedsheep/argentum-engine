package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

val ProsperTomeBound = card("Prosper, Tome-Bound") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Tiefling Warlock"
    power = 1
    toughness = 4
    oracleText = "Deathtouch\n" +
        "Mystic Arcanum — At the beginning of your end step, exile the top card of your library. Until the " +
        "end of your next turn, you may play that card.\n" +
        "Pact Boon — Whenever you play a card from exile, create a Treasure token."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Patterns.Exile.impulse(1, MayPlayExpiry.UntilEndOfNextTurn)
    }

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.you.playsLandFrom(Zone.EXILE),
            Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZone(Zone.EXILE)))
        )
        effect = Effects.CreateTreasure()
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Yongjae Choi"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d743336e-d5c7-4053-a23d-92ec7581f74e.jpg?1783926259"
        ruling("2021-07-23", "The Pact Boon ability triggers whenever you play any cards from exile, not just those exiled with the Mystic Arcanum ability.")
        ruling("2021-07-23", "You must still pay all costs and follow all timing rules for cards played with the Mystic Arcanum ability.")
    }
}
