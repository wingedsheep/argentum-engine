package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Panic Spellbomb
 * {1}
 * Artifact
 * {T}, Sacrifice this artifact: Target creature can't block this turn.
 * When this artifact is put into a graveyard from the battlefield, you may pay {R}. If you do,
 * draw a card.
 */
val PanicSpellbomb = card("Panic Spellbomb") {
    manaCost = "{1}"
    colorIdentity = "R"
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice this artifact: Target creature can't block this turn.\n" +
        "When this artifact is put into a graveyard from the battlefield, you may pay {R}. If you do, draw a card."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.MayPay(ManaCost.parse("{R}"), Effects.DrawCards(1))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBlock(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "191"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9a29832-8630-498a-9ac3-bc709a6dc95d.jpg?1783941699"
    }
}
