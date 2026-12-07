package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Stun Sniper
 * {R}{W}
 * Creature — Human Archer
 * 1/1
 * {1}, {T}: This creature deals 1 damage to target creature. Tap that creature.
 */
val StunSniper = card("Stun Sniper") {
    manaCost = "{R}{W}"
    colorIdentity = "RW"
    typeLine = "Creature \u2014 Human Archer"
    power = 1
    toughness = 1
    oracleText = "{1}, {T}: This creature deals 1 damage to target creature. Tap that creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, creature) then Effects.Tap(creature)
        description = "{1}, {T}: This creature deals 1 damage to target creature. Tap that creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "Steve Prescott"
        flavorText = "The tips of her bolts are blunt, but her aim is deadly sharp."
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f413258e-2915-41e1-ba0d-98d9d0673ab2.jpg"
    }
}
