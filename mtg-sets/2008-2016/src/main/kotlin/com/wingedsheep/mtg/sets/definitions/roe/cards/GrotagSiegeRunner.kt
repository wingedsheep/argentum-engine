package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Grotag Siege-Runner
 * {1}{R}
 * Creature — Goblin Rogue
 * 2/1
 * {R}, Sacrifice this creature: Destroy target creature with defender. This creature deals 2 damage
 * to that creature's controller.
 *
 * The damage reads the destroyed creature's controller from last-known information
 * ([EffectTarget.TargetController]), as Smash to Smithereens does. An illegal target fizzles the
 * whole ability, so no damage is dealt.
 */
val GrotagSiegeRunner = card("Grotag Siege-Runner") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Rogue"
    power = 2
    toughness = 1
    oracleText = "{R}, Sacrifice this creature: Destroy target creature with defender. " +
        "This creature deals 2 damage to that creature's controller."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{R}"),
            Costs.SacrificeSelf
        )
        val creature = target(TargetFilter(GameObjectFilter.Creature.withKeyword(Keyword.DEFENDER)))
        effect = Effects.Destroy(creature) then
            Effects.DealDamage(2, EffectTarget.TargetController)
        description = "Destroy target creature with defender. Grotag Siege-Runner deals 2 damage to that creature's controller."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "149"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "\"I don't think he's bringing in the mail . . . .\"\n—Nundari, Sea Gate militia captain"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01c1a241-38ad-453e-b6c2-a79006031e2d.jpg?1783941974"
        ruling("2010-06-15", "If the targeted creature is an illegal target by the time the ability resolves, the ability doesn't resolve. Its controller won't be dealt damage.")
    }
}
