package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val MomirVigSimicVisionary = card("Momir Vig, Simic Visionary") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Legendary Creature — Elf Wizard"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a green creature spell, you may search your library for a creature card, " +
        "reveal it, then shuffle and put that card on top.\n" +
        "Whenever you cast a blue creature spell, reveal the top card of your library. If it's a creature card, " +
        "put that card into your hand."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature.withColor(Color.GREEN))
        effect = Effects.May(
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Creature,
                destination = SearchDestination.TOP_OF_LIBRARY,
                reveal = true
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Creature.withColor(Color.BLUE))
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(1, Player.You), revealed = true)
            ifNotEmpty(revealed, GameObjectFilter.Creature) {
                toHand(revealed)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25a8c801-df0c-402b-a41c-4703a2abfb66.jpg?1783943400"
        ruling(
            "2006-05-01",
            "If you cast a green and blue creature spell, both abilities will trigger. The abilities may be " +
                "stacked so that when they resolve, you search your library for a creature card, put it on top of " +
                "your library, and then put that card into your hand. The abilities may also be stacked in the " +
                "other order, of course."
        )
    }
}
