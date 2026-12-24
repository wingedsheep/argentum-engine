package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val DazzlingSphinx = card("Dazzling Sphinx") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sphinx"
    power = 4
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, that player exiles cards from the top of " +
        "their library until they exile an instant or sorcery card. You may cast that card without paying " +
        "its mana cost. Then that player puts the exiled cards that weren't cast this way on the bottom of " +
        "their library in a random order."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val (spell, all) = gatherUntilMatch(GameObjectFilter.InstantOrSorcery, player = Player.TriggeringPlayer)
            exile(all, owner = Player.TriggeringPlayer)
            castOneForFree(spell)
            val rest = filter(all, GameObjectFilter.Any.currentlyIn(Zone.EXILE))
            toLibraryBottom(rest, player = Player.TriggeringPlayer, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Oriana Menendez"
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47287f15-c480-4c93-8f04-10f57a089c2e.jpg?1783927604"
        ruling("2021-04-16", "Dazzling Sphinx's triggered ability lets you cast the exiled card during the resolution of the ability. It doesn't allow you to wait and cast the card later.")
        ruling("2021-04-16", "If the exiled instant or sorcery card has an {X} in its mana cost, you must choose 0 as the value of {X}.")
        ruling("2021-04-16", "You may choose not to cast the instant or sorcery card that you exiled. In that case, it will be put on the bottom of the library with the rest of the exiled cards.")
    }
}
