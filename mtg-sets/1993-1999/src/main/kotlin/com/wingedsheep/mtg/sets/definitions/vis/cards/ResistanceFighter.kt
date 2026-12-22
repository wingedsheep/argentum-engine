package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ResistanceFighter = card("Resistance Fighter") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: Prevent all combat damage target creature would deal this turn."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val creature = target(TargetFilter.Creature)
        effect = Effects.PreventAllDamageDealtBy(creature, scope = PreventionScope.CombatOnly)
        description = "Sacrifice this creature: Prevent all combat damage target creature would deal this turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "18"
        artist = "Cecil Fernando"
        flavorText = "\"My soldiers fought without hesitation, died without doubt.\"\n—Sidar Jabari"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21250bdb-9431-41b3-9fef-d66a4d3f6ecd.jpg?1783947005"
    }
}
