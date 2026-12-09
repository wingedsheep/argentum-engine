package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Duergar Mine-Captain
 * {2}{R/W}
 * Creature — Dwarf Soldier
 * 2/1
 * {1}{R/W}, {Q}: Attacking creatures get +1/+0 until end of turn. ({Q} is the untap symbol.)
 *
 * `{Q}` is [Costs.Untap]: the Mine-Captain must already be tapped (typically from attacking) to pay it.
 */
val DuergarMineCaptain = card("Duergar Mine-Captain") {
    manaCost = "{2}{R/W}"
    colorIdentity = "RW"
    typeLine = "Creature — Dwarf Soldier"
    power = 2
    toughness = 1
    oracleText = "{1}{R/W}, {Q}: Attacking creatures get +1/+0 until end of turn. ({Q} is the untap symbol.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R/W}"), Costs.Untap)
        effect = Effects.ForEachInGroup(
            GroupFilter.AttackingCreatures,
            Effects.ModifyStats(1, 0, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "138"
        artist = "Matt Cavotta"
        flavorText = "Duergars are prodigious workers with long memories. Some still fulfill intricately " +
            "detailed orders given decades, if not centuries, before."
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e97983b9-6c93-41ce-8deb-ac08811a0834.jpg"
    }
}
