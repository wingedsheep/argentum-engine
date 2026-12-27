package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Narcissism
 * {2}{G}
 * Enchantment
 * {G}, Discard a card: Target creature gets +2/+2 until end of turn.
 * {G}, Sacrifice this enchantment: Target creature gets +2/+2 until end of turn.
 */
val Narcissism = card("Narcissism") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "{G}, Discard a card: Target creature gets +2/+2 until end of turn.\n{G}, Sacrifice this enchantment: Target creature gets +2/+2 until end of turn."
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.DiscardCard)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 2, t)
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 2, t)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/eea658dd-7567-4b93-88a4-08b4ffb3dad7.jpg"
    }
}
