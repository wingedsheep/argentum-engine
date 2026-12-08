package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Filigree Fracture
 * {2}{G}
 * Instant
 *
 * Destroy target artifact or enchantment. If that permanent was blue or black, draw a card.
 *
 * "Was blue or black" reads the permanent as it last existed on the battlefield, so the colour
 * check is stored before the destroy — and still counts if the permanent survives (indestructible).
 */
val FiligreeFracture = card("Filigree Fracture") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Destroy target artifact or enchantment. If that permanent was blue or black, draw a card."

    spell {
        val permanent = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.Pipeline {
            val cards = storeNumber(
                DynamicAmounts.conditional(
                    Conditions.TargetMatchesFilter(GameObjectFilter.Permanent.withAnyColor(Color.BLUE, Color.BLACK), permanent),
                    DynamicAmounts.fixed(1),
                    DynamicAmounts.fixed(0)
                )
            )
            run(Effects.Destroy(permanent))
            run(Effects.DrawCards(cards.amount))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "Howard Lyon"
        flavorText = "The sphinx tyrannized Bant until a rhox mage tested the hardiness of her shiny parts."
        imageUri = "https://cards.scryfall.io/normal/front/6/5/65075828-d685-4107-866e-75a53cbc6414.jpg?1783942475"
    }
}
