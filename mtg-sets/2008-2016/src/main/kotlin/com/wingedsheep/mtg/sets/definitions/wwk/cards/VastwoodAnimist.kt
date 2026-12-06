package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Vastwood Animist
 * {2}{G}
 * Creature — Elf Shaman Ally
 * 1/1
 *
 * {T}: Target land you control becomes an X/X Elemental creature until end of turn, where X is the
 * number of Allies you control. It's still a land.
 *
 * X is locked in as the ability resolves (2010-03-01 ruling), so the count goes in `power` /
 * `toughness` rather than the continuously re-evaluated `dynamicPower` / `dynamicToughness` pair —
 * Elvish Branchbender's shape. "Allies" counts every Ally permanent you control, the Animist
 * included. [Effects.BecomeCreature] adds CREATURE and the Elemental subtype on top of the land's
 * existing types, so it stays a land.
 */
val VastwoodAnimist = card("Vastwood Animist") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Shaman Ally"
    power = 1
    toughness = 1
    oracleText = "{T}: Target land you control becomes an X/X Elemental creature until end of turn, " +
        "where X is the number of Allies you control. It's still a land."

    activatedAbility {
        cost = Costs.Tap
        val land = target(TargetFilter(GameObjectFilter.Land.youControl()))
        val allies = DynamicAmounts.battlefield(
            Player.You,
            GameObjectFilter.Permanent.withSubtype("Ally")
        ).count()
        effect = Effects.BecomeCreature(
            target = land,
            power = allies,
            toughness = allies,
            creatureTypes = setOf("Elemental"),
            duration = Duration.EndOfTurn,
        )
        description = "{T}: Target land you control becomes an X/X Elemental creature until end of turn, " +
            "where X is the number of Allies you control. It's still a land."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "116"
        artist = "Raymond Swanland"
        flavorText = "He calls on the forests for counsel and summons the earth to his cause."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5cc40e7-fb31-4540-81a1-d0c0f514c8a8.jpg?1783942042"
        ruling(
            "2010-03-01",
            "The value of X is determined as Vastwood Animist's activated ability resolves. The power and " +
                "toughness of the Elemental won't change if the number of Allies you control changes later in the turn."
        )
        ruling(
            "2010-03-01",
            "If you control no Allies when the ability resolves, the land becomes a 0/0 creature and is put " +
                "into its owner's graveyard as a state-based action."
        )
    }
}
