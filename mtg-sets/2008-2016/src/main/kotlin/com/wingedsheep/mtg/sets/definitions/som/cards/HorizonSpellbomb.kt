package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Horizon Spellbomb
 * {1}
 * Artifact
 * {2}, {T}, Sacrifice this artifact: Search your library for a basic land card, reveal it, put it
 * into your hand, then shuffle.
 * When this artifact is put into a graveyard from the battlefield, you may pay {G}. If you do,
 * draw a card.
 */
val HorizonSpellbomb = card("Horizon Spellbomb") {
    manaCost = "{1}"
    colorIdentity = "G"
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice this artifact: Search your library for a basic land card, reveal it, " +
        "put it into your hand, then shuffle.\n" +
        "When this artifact is put into a graveyard from the battlefield, you may pay {G}. If you do, draw a card."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.MayPay(ManaCost.parse("{G}"), Effects.DrawCards(1))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand,
            destination = SearchDestination.HAND,
            reveal = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "165"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d93378e-1de2-4954-9458-dd3306f2996e.jpg?1783941707"
    }
}
