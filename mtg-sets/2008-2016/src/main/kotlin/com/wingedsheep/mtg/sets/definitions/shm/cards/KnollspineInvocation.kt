package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Knollspine Invocation
 * {1}{R}{R}
 * Enchantment
 *
 * {X}, Discard a card with mana value X: This enchantment deals X damage to any target.
 *
 * - The cost is `{X}` mana plus [Costs.DiscardCardWithManaValueX]: the mana fixes X, and only a
 *   card of exactly that mana value may be discarded. A card with `{X}` in its own cost counts that
 *   X as 0, so it pairs with X = its fixed part. X = 0 (discarding a land) is legal and deals 0.
 */
val KnollspineInvocation = card("Knollspine Invocation") {
    manaCost = "{1}{R}{R}"
    typeLine = "Enchantment"
    oracleText = "{X}, Discard a card with mana value X: This enchantment deals X damage to any target."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.DiscardCardWithManaValueX())
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.xValue(), t)
        description = "{X}, Discard a card with mana value X: This enchantment deals X damage to any target."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "Dave Dorman"
        flavorText = "Witches tempted by the power of flame gathered to study in the ruins of Spinerock Knoll."
        imageUri = "https://cards.scryfall.io/normal/front/8/1/8157aade-9dfc-402d-8e1f-468bf2bccb9c.jpg"
    }
}
