package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val ExtractFromDarkness = card("Extract from Darkness") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Sorcery"
    oracleText = "Each player mills two cards. Then you put a creature card from a graveyard onto the battlefield " +
        "under your control."

    spell {
        effect = Effects.Pipeline {
            mill(2, Player.Each)
            val creatures = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.Each, GameObjectFilter.Creature))
            val chosen = chooseExactly(
                1,
                from = creatures,
                showAllCards = true,
                prompt = "Put a creature card from a graveyard onto the battlefield under your control"
            )
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "45"
        artist = "Dallas Williams"
        flavorText = "If you want to wreak havoc above, sometimes it's best to look below."
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dcaac75b-877b-4992-8cfe-c7af7c9b031b.jpg?1783939372"
        ruling("2016-06-08", "Extract from Darkness doesn't target a creature card. You choose which card you're putting onto the battlefield as it resolves. You can choose any creature card in a graveyard at that time, including one just put into a graveyard by Extract from Darkness. If there are no creature cards in graveyards at that time, Extract from Darkness simply finishes resolving.")
    }
}
