package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Goldmeadow Lookout
 * {3}{W}
 * Creature — Kithkin Spellshaper
 * 2/2
 * {W}, {T}, Discard a card: Create a 1/1 white Kithkin Soldier creature token named Goldmeadow
 * Harrier. It has "{W}, {T}: Tap target creature."
 *
 * The token's tap ability rides on the token itself (the Brood Keeper / Mage's Attendant shape), so
 * the token's own summoning sickness gates its {T} cost. Scryfall has no token printing for
 * Goldmeadow Harrier, so no token image is set.
 */
val GoldmeadowLookout = card("Goldmeadow Lookout") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Spellshaper"
    power = 2
    toughness = 2
    oracleText = "{W}, {T}, Discard a card: Create a 1/1 white Kithkin Soldier creature token named " +
        "Goldmeadow Harrier. It has \"{W}, {T}: Tap target creature.\""

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Kithkin", "Soldier"),
            name = "Goldmeadow Harrier",
            activatedAbilities = listOf(
                grantedActivatedAbility {
                    cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
                    val creature = target(TargetFilter.Creature)
                    effect = Effects.Tap(creature)
                    description = "{W}, {T}: Tap target creature."
                },
            ),
        )
        description = "{W}, {T}, Discard a card: Create a 1/1 white Kithkin Soldier creature token named " +
            "Goldmeadow Harrier. It has \"{W}, {T}: Tap target creature.\""
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99c0eb4c-c8f1-40cf-ae0a-a413432b4c5f.jpg?1783943126"
    }
}
