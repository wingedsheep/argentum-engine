package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val ArjunTheShiftingFlame = card("Arjun, the Shifting Flame") {
    manaCost = "{4}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Sphinx Wizard"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever you cast a spell, put the cards in your hand on the bottom of your library in any order, " +
        "then draw that many cards."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            toLibraryBottom(hand)
            run(Effects.DrawCards(hand.count))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "42"
        artist = "Willian Murai"
        flavorText = "He speaks directly into his supplicants' minds using fiery words that inflame their thoughts and incite their passions."
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4cfcf0e1-1918-4442-b18a-e872f5055f30.jpg?1783938111"
        ruling("2015-11-04", "Arjun's triggered ability will resolve before the spell that caused it to trigger.")
        ruling("2015-11-04", "After Arjun's ability triggers, players may cast instants and activate activated abilities. Each time, you cast an instant spell \"in response, Arjun's ability triggers again.")
    }
}
