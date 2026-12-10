package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Faerie Macabre
 * {1}{B}{B}
 * Creature — Faerie Rogue
 * 2/2
 * Flying
 * Discard this card: Exile up to two target cards from graveyards.
 *
 * The discard ability works only from hand, at instant speed; the targets may be in the same or
 * different graveyards.
 */
val FaerieMacabre = card("Faerie Macabre") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Faerie Rogue"
    oracleText = "Flying\nDiscard this card: Exile up to two target cards from graveyards."
    power = 2
    toughness = 2

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.DiscardSelf
        activateFromZone = Zone.HAND
        targets(TargetFilter.CardInGraveyard, count = 2, optional = true)
        effect = Effects.ForEachTarget(
            Effects.Move(EffectTarget.ContextTarget(0), Zone.EXILE)
        )
        description = "Discard this card: Exile up to two target cards from graveyards."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "rk post"
        flavorText = "The line between dream and death is gauzy and fragile. She leads those too near it from one side to the other."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ead8befa-27dd-4ec4-b317-1c231407e0ac.jpg?1783942754"
        ruling(
            "2008-05-01",
            "Faerie Macabre's second ability can be activated only while it's in your hand. You can do this any time you could cast an instant."
        )
        ruling(
            "2008-05-01",
            "The targeted cards may be in the same graveyard or in different graveyards."
        )
    }
}
