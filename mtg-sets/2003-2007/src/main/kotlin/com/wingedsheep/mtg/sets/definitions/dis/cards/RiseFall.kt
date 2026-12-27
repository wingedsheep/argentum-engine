package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RiseFall = card("Rise // Fall") {
    colorIdentity = "BRU"
    layout = CardLayout.SPLIT

    face("Rise") {
        manaCost = "{U}{B}"
        typeLine = "Sorcery"
        oracleText = "Return target creature card from a graveyard and target creature on the battlefield to their owners' hands."

        spell {
            val card = target(TargetFilter.CreatureInGraveyard)
            val creature = target(TargetFilter.Creature)
            effect = Effects.ReturnToHandFromGraveyard(card) then Effects.ReturnToHand(creature)
        }
    }

    face("Fall") {
        manaCost = "{B}{R}"
        typeLine = "Sorcery"
        oracleText = "Target player reveals two cards at random from their hand, then discards each nonland card revealed this way."

        spell {
            val t = target(Targets.Player)
            effect = Effects.Pipeline {
                val random = chooseRandom(2, gather(Zone.HAND, t.asPlayer))
                reveal(random)
                discard(filter(random, GameObjectFilter.Nonland), t.asPlayer)
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "156"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6bd585d-0155-4ed8-8b8a-9c0b7604e942.jpg?1783943383"
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
    }
}
