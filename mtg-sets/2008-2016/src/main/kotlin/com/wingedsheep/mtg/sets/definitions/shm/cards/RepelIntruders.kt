package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Repel Intruders
 * {3}{W/U}
 * Instant
 *
 * Create two 1/1 white Kithkin Soldier creature tokens if {W} was spent to cast this spell. Counter up
 * to one target creature spell if {U} was spent to cast this spell. (Do both if {W}{U} was spent.)
 *
 * The optional creature-spell target is declared on cast regardless of the mana paid; each half is
 * gated by its own `ManaSpentToCastIncludes` check on resolution. The counter runs through
 * `ForEachTarget` so choosing no target leaves that half a no-op (Double Negative's shape).
 */
val RepelIntruders = card("Repel Intruders") {
    manaCost = "{3}{W/U}"
    typeLine = "Instant"
    oracleText = "Create two 1/1 white Kithkin Soldier creature tokens if {W} was spent to cast this spell. " +
        "Counter up to one target creature spell if {U} was spent to cast this spell. " +
        "(Do both if {W}{U} was spent.)"

    spell {
        target(TargetFilter.CreatureSpellOnStack, optional = true)
        effect = Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredWhite = 1),
            then = Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.WHITE),
                creatureTypes = setOf("Kithkin", "Soldier"),
                count = 2,
                imageUri = "https://cards.scryfall.io/normal/front/0/6/061cb705-695a-4f65-adbf-869ebb4eb946.jpg?1783942700",
            ),
        ) then Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredBlue = 1),
            then = Effects.ForEachTarget(Effects.CounterSpell()),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "Trevor Hairsine"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38e64b09-1a58-4669-b7f2-baa3ccc85f2d.jpg?1783942736"
        ruling("2016-06-08", "This spell cares about what mana was spent to pay its total cost, not just what mana was spent to pay the hybrid mana symbol in its cost.")
        ruling("2016-06-08", "This spell checks on resolution to see if any mana of the appropriate colors were spent to pay its cost. It doesn't matter how much mana of that color was spent; the effect isn't multiplied.")
        ruling("2016-06-08", "If this spell is copied, the copy will not have had any colors of mana paid for it, no matter what colors were spent on the original spell.")
        ruling("2008-05-01", "You choose whether or not to target a creature spell before you decide whether or not to spend {U} on Repel Intruders. If you target a creature spell but don't spend {U}, Repel Intruders simply won't affect that spell.")
        ruling("2008-05-01", "If you choose to target a creature spell and that target becomes illegal by the time Repel Intruders resolves, the entire spell won't resolve. You won't get any tokens.")
    }
}
