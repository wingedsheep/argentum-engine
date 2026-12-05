package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Vent Sentinel
 * {3}{R}
 * Creature — Elemental
 * 2/4
 * Defender
 * {1}{R}, {T}: This creature deals damage to target player or planeswalker equal to the number of
 * creatures you control with defender.
 *
 * The count is taken (on projected state) as the ability resolves and includes Vent Sentinel itself
 * while it is still on the battlefield.
 */
val VentSentinel = card("Vent Sentinel") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 2
    toughness = 4
    oracleText = "Defender\n{1}{R}, {T}: This creature deals damage to target player or planeswalker " +
        "equal to the number of creatures you control with defender."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap)
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(
            DynamicAmounts.battlefield(
                Player.You,
                GameObjectFilter.Creature.withKeyword(Keyword.DEFENDER),
            ).count(),
            victim,
        )
        description = "{1}{R}, {T}: This creature deals damage to target player or planeswalker equal to " +
            "the number of creatures you control with defender."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "171"
        artist = "Chris Rahn"
        flavorText = "\"Zendikar fortifies itself against the Great Threat, making sentries of sky, sea, " +
            "and stone.\"\n—The War Diaries"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07989612-d3c4-44f7-b1ee-1ddf2d93a7da.jpg?1783941969"
    }
}
