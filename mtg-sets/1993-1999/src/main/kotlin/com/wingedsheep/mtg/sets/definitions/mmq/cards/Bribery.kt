package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val Bribery = card("Bribery") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Search target opponent's library for a creature card and put that card onto the battlefield under " +
        "your control. Then that player shuffles."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.FromZone(Zone.LIBRARY, Player.TargetOpponent, GameObjectFilter.Creature), search = true)
            val chosen = chooseUpTo(1, creatures, prompt = "Search for a creature card")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ShuffleLibrary(t))
            run(Effects.EmitLibrarySearched())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Andrew Robinson"
        flavorText = "In Mercadia City, loyalties extend only as far as your purse can stretch."
        imageUri = "https://cards.scryfall.io/normal/front/d/f/dfc0ea8a-62f6-49e8-8eec-9748870bc596.jpg?1783945970"
        ruling("2004-10-04", "You put the creature onto the battlefield, so you control it and any \"enters\" abilities it has.")
        ruling("2004-10-04", "Because the \"search\" requires you to find a card with certain characteristics, you don't have to find the card if you don't want to.")
    }
}
