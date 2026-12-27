package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forecast
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ProclamationOfRebirth = card("Proclamation of Rebirth") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Return up to three target creature cards with mana value 1 or less from your graveyard to the " +
        "battlefield.\n" +
        "Forecast — {5}{W}, Reveal this card from your hand: Return target creature card with mana value 1 or " +
        "less from your graveyard to the battlefield. (Activate only during your upkeep and only once each turn.)"

    spell {
        targets(TargetFilter.CreatureInYourGraveyard.manaValueAtMost(1), count = 3, optional = true)
        // One move, so the creatures enter together.
        effect = Effects.Pipeline {
            val returned = gather(CardSource.ChosenTargets)
            move(returned, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    forecast("{5}{W}") {
        val creature = target(TargetFilter.CreatureInYourGraveyard.manaValueAtMost(1))
        effect = Effects.Move(creature, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "William Simpson"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc799c97-3df1-4194-b220-6cf862ce3810.jpg?1783943444"
    }
}
