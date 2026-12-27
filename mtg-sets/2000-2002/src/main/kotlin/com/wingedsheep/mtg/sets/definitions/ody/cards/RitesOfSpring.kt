package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val RitesOfSpring = card("Rites of Spring") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Discard any number of cards. Search your library for up to that many basic land cards, reveal " +
        "them, put them into your hand, then shuffle."

    spell {
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val discarded = chooseAnyNumber(hand)
            discard(discarded)
            run(Patterns.Library.searchLibrary(
                filter = GameObjectFilter.BasicLand, count = discarded.count, reveal = true
            ))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "265"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1bddb0ef-fdda-491b-a0cf-48cbdd761918.jpg?1783945213"
        ruling("2004-10-04", "You can choose to find fewer basic land cards if you want to.")
    }
}
