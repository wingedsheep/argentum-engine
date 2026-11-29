package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Arbalest Elite
 * {2}{W}{W}
 * Creature — Human Archer
 * 2 / 3
 *
 * {2}{W}, {T}: This creature deals 3 damage to target attacking or blocking creature. This creature
 * doesn't untap during your next untap step.
 */
val ArbalestElite = card("Arbalest Elite") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Archer"
    oracleText = "{2}{W}, {T}: This creature deals 3 damage to target attacking or blocking creature. " +
        "This creature doesn't untap during your next untap step."
    power = 2
    toughness = 3

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{W}"), Costs.Tap)
        val creature = target(TargetFilter.AttackingOrBlockingCreature)
        effect = Effects.DealDamage(3, creature) then
            Effects.GrantKeyword(
                AbilityFlag.DOESNT_UNTAP,
                EffectTarget.Self,
                Duration.UntilAfterAffectedControllersNextUntap()
            )
        description = "{2}{W}, {T}: This creature deals 3 damage to target attacking or blocking creature. " +
            "This creature doesn't untap during your next untap step."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Chris Rahn"
        flavorText = "There are few things as satisfying as a good, healthy thunk."
        imageUri = "https://cards.scryfall.io/normal/front/0/9/094c839e-0aea-4754-af37-edf6292623e1.jpg"
    }
}
