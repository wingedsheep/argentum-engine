package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Exploding Borders
 * {2}{R}{G}
 * Sorcery
 * Domain — Search your library for a basic land card, put that card onto the battlefield tapped,
 * then shuffle. Exploding Borders deals X damage to target player or planeswalker, where X is the
 * number of basic land types among lands you control.
 *
 * The search runs first, so a basic land found this way already counts toward X when the damage
 * resolves (2009-02-01 ruling).
 */
val ExplodingBorders = card("Exploding Borders") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Sorcery"
    oracleText = "Domain — Search your library for a basic land card, put that card onto the battlefield tapped, " +
        "then shuffle. Exploding Borders deals X damage to target player or planeswalker, where X is the number " +
        "of basic land types among lands you control."

    spell {
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand,
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true,
        ) then Effects.DealDamage(DynamicAmounts.domain(), t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Reuniting a world is not a gentle process."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f247aaaf-4d65-4dfc-bab2-3c1331762647.jpg?1783942469"
        ruling(
            "2009-02-01",
            "You do what the spell says in order, so you'll put a new basic land card onto the battlefield before you determine the value of X."
        )
        ruling("2009-02-01", "Exploding Borders will still deal damage even if you don't put a land card onto the battlefield.")
        ruling(
            "2009-02-01",
            "Exploding Borders has only one target: the player. If that player becomes an illegal target by the time Exploding Borders would resolve, the entire spell doesn't resolve. You won't get to search for a basic land card."
        )
    }
}
