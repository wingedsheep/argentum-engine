package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CollectionFilter

/**
 * Heretic's Punishment
 * {4}{R}
 * Enchantment
 * {3}{R}: Choose any target, then mill three cards. This enchantment deals damage to that
 * permanent or player equal to the greatest mana value among the milled cards.
 *
 * The pipeline `mill` returns the milled cards; `filter(GreatestManaValue)` keeps the card(s) with
 * the greatest mana value (ties all share it), and `manaValueOf` reads that value. Milling nothing
 * (an empty library) leaves the collection empty, so the damage is 0.
 */
val HereticsPunishment = card("Heretic's Punishment") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "{3}{R}: Choose any target, then mill three cards. This enchantment deals damage to " +
        "that permanent or player equal to the greatest mana value among the milled cards."

    activatedAbility {
        cost = Costs.Mana("{3}{R}")
        val t = target(Targets.Any)
        effect = Effects.Pipeline {
            val milled = mill(3)
            val greatest = filter(milled, CollectionFilter.GreatestManaValue)
            run(Effects.DealDamage(DynamicAmounts.manaValueOf(greatest), t))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "147"
        artist = "Vincent Proce"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2c9e963-bb0c-4490-8238-9476b924abf7.jpg?1783940935"
    }
}
