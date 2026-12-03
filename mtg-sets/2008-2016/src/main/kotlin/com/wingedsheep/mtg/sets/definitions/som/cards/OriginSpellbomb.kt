package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Origin Spellbomb
 * {1}
 * Artifact
 * {1}, {T}, Sacrifice this artifact: Create a 1/1 colorless Myr artifact creature token.
 * When this artifact is put into a graveyard from the battlefield, you may pay {W}. If you do,
 * draw a card.
 */
val OriginSpellbomb = card("Origin Spellbomb") {
    manaCost = "{1}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "{1}, {T}, Sacrifice this artifact: Create a 1/1 colorless Myr artifact creature token.\n" +
        "When this artifact is put into a graveyard from the battlefield, you may pay {W}. If you do, draw a card."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.MayPay(ManaCost.parse("{W}"), Effects.DrawCards(1))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Myr"),
            artifactToken = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "189"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91e7faa4-160e-47d9-a9a1-5928d9d2b5e4.jpg?1783941701"
    }
}
