package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Flight Spellbomb
 * {1}
 * Artifact
 * {T}, Sacrifice this artifact: Target creature gains flying until end of turn.
 * When this artifact is put into a graveyard from the battlefield, you may pay {U}. If you do,
 * draw a card.
 *
 * The refund trigger is `Triggers.self.dies()` — "put into a graveyard from the battlefield" is the
 * same event for a noncreature permanent — so it fires on any trip there, not only the
 * self-sacrifice.
 */
val FlightSpellbomb = card("Flight Spellbomb") {
    manaCost = "{1}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice this artifact: Target creature gains flying until end of turn.\n" +
        "When this artifact is put into a graveyard from the battlefield, you may pay {U}. If you do, draw a card."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.MayPay(ManaCost.parse("{U}"), Effects.DrawCards(1))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FLYING, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "155"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fa09e06-08fd-4ecd-83fe-f0e0856547a5.jpg?1783941709"
    }
}
