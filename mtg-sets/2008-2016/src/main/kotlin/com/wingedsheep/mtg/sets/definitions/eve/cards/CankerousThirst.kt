package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cankerous Thirst
 * {3}{B/G}
 * Instant
 *
 * If {B} was spent to cast this spell, you may have target creature get -3/-3 until end of turn. If
 * {G} was spent to cast this spell, you may have target creature get +3/+3 until end of turn. (Do both
 * if {B}{G} was spent.)
 *
 * Two independent target slots, both chosen on cast regardless of the mana that will be spent (the
 * 2008-08-01 ruling: you must target a creature for each effect, and both may be the same creature).
 * Each half is a `ManaSpentToCastIncludes` rider checked on resolution against the whole cost's
 * payment, wrapping a `May` so the caster decides on resolution whether to apply it.
 */
val CankerousThirst = card("Cankerous Thirst") {
    manaCost = "{3}{B/G}"
    typeLine = "Instant"
    oracleText = "If {B} was spent to cast this spell, you may have target creature get -3/-3 until end of turn. " +
        "If {G} was spent to cast this spell, you may have target creature get +3/+3 until end of turn. " +
        "(Do both if {B}{G} was spent.)"

    spell {
        val shrink = target(TargetFilter.Creature)
        val pump = target(TargetFilter.Creature)
        effect = Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredBlack = 1),
            then = Effects.May(Effects.ModifyStats(power = -3, toughness = -3, target = shrink)),
        ) then Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredGreen = 1),
            then = Effects.May(Effects.ModifyStats(power = 3, toughness = 3, target = pump)),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "116"
        artist = "Carl Frank"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45840408-33e7-43fa-96ab-d3bd53e3fd6b.jpg?1783942668"
        ruling("2008-08-01", "The spell cares about what mana was spent to pay its total cost, not just what mana was spent to pay the hybrid part of its cost.")
        ruling("2008-08-01", "When you cast the spell, you choose its targets before you pay for it.")
        ruling("2008-08-01", "The spell checks on resolution to see if any mana of the stated colors was spent to pay its cost. If so, it doesn't matter how much mana of that color was spent.")
        ruling("2008-08-01", "If the spell is copied, the copy will never have had mana of the stated color paid for it, no matter what colors were spent on the original spell.")
        ruling("2008-08-01", "As you cast Cankerous Thirst, you must target a creature for the first effect and you must target a creature for the second effect. Both targets may be the same. As Cankerous Thirst resolves, you decide whether to apply either effect.")
    }
}
