package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ironclaw Buzzardiers — Time Spiral #165
 * {2}{R}
 * Creature — Orc Scout
 * 2/2
 * This creature can't block creatures with power 2 or greater.
 * {R}: This creature gains flying until end of turn.
 *
 * The block restriction is Ironclaw Orcs' shape: its complement, "can block only creatures with
 * power 1 or less", checked against the attacker's projected power as blockers are declared — so a
 * pump after blocks doesn't undo the block (2006-09-25 ruling).
 */
val IronclawBuzzardiers = card("Ironclaw Buzzardiers") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc Scout"
    oracleText = "This creature can't block creatures with power 2 or greater.\n" +
        "{R}: This creature gains flying until end of turn."
    power = 2
    toughness = 2

    staticAbility {
        ability = CanOnlyBlockCreaturesWith(GameObjectFilter.Creature.powerAtMost(1))
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
        description = "{R}: This creature gains flying until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "165"
        artist = "Carl Critchlow"
        flavorText = "They warn the army of danger as they squawk past in swift retreat."
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b07e37ea-aa8d-4443-9af6-4351994bc00c.jpg?1783943219"
        ruling(
            "2006-09-25",
            "\"Can't block\" abilities apply only as blockers are declared. After Ironclaw Buzzardiers blocks, " +
                "increasing the blocked creature's power won't make it become unblocked."
        )
    }
}
