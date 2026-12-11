package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Midnight Ritual
 * {X}{2}{B}
 * Sorcery
 * Exile X target creature cards from your graveyard. For each creature card exiled this way,
 * create a 2/2 black Zombie creature token.
 *
 * "X target creature cards" is exactly X (`targets(…, exactly = X)`, Word of Binding's shape).
 * Targets that became illegal are dropped by the CR 608.2b re-check before the pipeline gathers
 * [CardSource.ChosenTargets], and `moveTracked` keeps only the cards that actually reached exile,
 * so the token count is literally "each creature card exiled this way".
 *
 * The token carries no `imageUri`: its art comes from the token sheet of the set the casting
 * printing belongs to (10E's Zombie for the Tenth Edition print).
 */
val MidnightRitual = card("Midnight Ritual") {
    manaCost = "{X}{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Exile X target creature cards from your graveyard. For each creature card " +
        "exiled this way, create a 2/2 black Zombie creature token."

    spell {
        targets(TargetFilter.CreatureInYourGraveyard, exactly = DynamicAmounts.xValue())
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
            run(
                Effects.CreateToken(
                    count = exiled.count,
                    power = 2,
                    toughness = 2,
                    colors = setOf(Color.BLACK),
                    creatureTypes = setOf("Zombie"),
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146"
        artist = "Jeff Easley"
        flavorText = "Bury old friends deeply, lest they return bearing worms."
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e98c4f7-b0f4-48c6-b502-3dc5802d827f.jpg?1783945950"
    }
}
