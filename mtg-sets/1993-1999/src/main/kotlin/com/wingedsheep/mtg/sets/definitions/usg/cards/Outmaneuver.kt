package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Outmaneuver = card("Outmaneuver") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "X target blocked creatures assign their combat damage this turn as though they weren't blocked."

    spell {
        val chosen = targets(TargetFilter.Creature.blocked(), exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTargetOf(
            chosen,
            Effects.GrantStaticAbility(
                AssignCombatDamageAsUnblocked(optional = false),
                EffectTarget.IterationEntity,
                gainsAbility = false
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "205"
        artist = "Greg Staples"
        flavorText = "\"Push one goblin into sight, an' run a lot. That's tactics.\"\n—Jula, goblin raider"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a5a69fa-71ff-4e4f-9406-7cfebccb3384.jpg?1783946326"
        ruling("2008-04-01", "If a creature is attacking a planeswalker, assigning its damage as though it weren’t blocked means the damage is assigned to the planeswalker, not to the defending player.")
        ruling("2008-04-01", "Creatures damage the defending player or planeswalker even if the blocking creatures are no longer there at that time.")
    }
}
