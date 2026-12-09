package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Duergar Assailant
 * {R/W}
 * Creature — Dwarf Soldier
 * 1/1
 * Sacrifice this creature: It deals 1 damage to target attacking or blocking creature.
 */
val DuergarAssailant = card("Duergar Assailant") {
    manaCost = "{R/W}"
    colorIdentity = "RW"
    typeLine = "Creature — Dwarf Soldier"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: It deals 1 damage to target attacking or blocking creature."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val combatant = target(TargetFilter.AttackingOrBlockingCreature)
        effect = Effects.DealDamage(1, combatant)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "136"
        artist = "Paul Bonner"
        flavorText = "Some duergars dismiss the world above as a fable. " +
            "They react violently when their comfortable illusions are dispelled."
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6555cbb-97fc-4258-9b11-096c3eaec833.jpg"
    }
}
