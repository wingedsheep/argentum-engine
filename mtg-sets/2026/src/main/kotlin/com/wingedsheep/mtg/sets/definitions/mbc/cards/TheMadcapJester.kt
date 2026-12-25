package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val TheMadcapJester = card("The Madcap Jester") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Clown Wizard"
    power = 3
    toughness = 2
    oracleText = "Whenever The Madcap Jester attacks, each opponent exiles the top card of their library.\n" +
        "Whenever a spell or ability you control causes one or more cards to be exiled from an opponent's " +
        "library, you may play those cards until the end of your next turn. Mana of any type can be spent " +
        "to cast spells this way."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val cards = collectFrom(Player.EachOpponent) { gather(CardSource.TopOfLibrary(1)) }
            exile(cards)
        }
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Any.ownedByOpponent()).putIntoExile(
            from = setOf(Zone.LIBRARY),
            exiledByYourEffectFrom = setOf(Zone.LIBRARY)
        )
        effect = Effects.GrantMayPlayFromExile(
            CollectionSlot.TriggerCaptured,
            MayPlayExpiry.UntilEndOfNextTurn,
            withAnyManaType = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Jesper Ejsing"
        flavorText = "He who bears the cap laughs last."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa3a7a06-bec1-47d6-9b62-7a343a2d3d22.jpg?1792741710"
    }
}
