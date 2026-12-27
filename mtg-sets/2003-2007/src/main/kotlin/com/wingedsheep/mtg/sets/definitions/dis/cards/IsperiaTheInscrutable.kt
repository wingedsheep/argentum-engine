package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val IsperiaTheInscrutable = card("Isperia the Inscrutable") {
    manaCost = "{1}{W}{W}{U}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Sphinx"
    power = 3
    toughness = 6
    oracleText = "Flying\n" +
        "Whenever Isperia deals combat damage to a player, choose a card name. That player reveals their hand. " +
        "If a card with the chosen name is revealed this way, search your library for a creature card with " +
        "flying, reveal it, put it into your hand, then shuffle."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val name = chooseCardName()
            val hand = gather(Zone.HAND, Player.TriggeringPlayer)
            reveal(hand)
            ifNotEmpty(hand, GameObjectFilter.Any.namedFromVariable(name)) {
                run(
                    Patterns.Library.searchLibrary(
                        filter = GameObjectFilter.Creature.withKeyword(Keyword.FLYING),
                        destination = SearchDestination.HAND,
                        reveal = true
                    )
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2b365b0-6949-41d2-be60-eb2162b1f882.jpg?1783943401"
        ruling(
            "2006-05-01",
            "The card is named when the ability resolves. The named card can't be played after it's named but " +
                "before the player's hand is revealed."
        )
    }
}
