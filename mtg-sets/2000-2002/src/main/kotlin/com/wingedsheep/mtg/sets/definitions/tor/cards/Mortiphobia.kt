package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Mortiphobia
 * {1}{B}{B}
 * Enchantment
 * {1}{B}, Discard a card: Exile target card from a graveyard.
 * {1}{B}, Sacrifice this enchantment: Exile target card from a graveyard.
 */
val Mortiphobia = card("Mortiphobia") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{1}{B}, Discard a card: Exile target card from a graveyard.\n{1}{B}, Sacrifice this enchantment: Exile target card from a graveyard."
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.DiscardCard)
        val t = target(TargetFilter.CardInGraveyard)
        effect = Effects.Move(t, Zone.EXILE)
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.SacrificeSelf)
        val t = target(TargetFilter.CardInGraveyard)
        effect = Effects.Move(t, Zone.EXILE)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "72"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c7b93caa-0f43-43ac-84e9-99f6bcbf9e81.jpg"
    }
}
