package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Stormcloud Djinn — Time Spiral #82
 * {4}{U}
 * Creature — Djinn
 * 3/3
 * Flying
 * This creature can block only creatures with flying.
 * {R}{R}: This creature gets +2/+0 until end of turn and deals 1 damage to you.
 *
 * The damage is dealt by the Djinn itself (the ability's source), not by the ability.
 */
val StormcloudDjinn = card("Stormcloud Djinn") {
    manaCost = "{4}{U}"
    colorIdentity = "UR"
    typeLine = "Creature — Djinn"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "This creature can block only creatures with flying.\n" +
        "{R}{R}: This creature gets +2/+0 until end of turn and deals 1 damage to you."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CanOnlyBlockCreaturesWith(blockerFilter = GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
    }

    activatedAbility {
        cost = Costs.Mana("{R}{R}")
        effect = Effects.ModifyStats(2, 0, EffectTarget.Self) then
            Effects.DealDamage(1, EffectTarget.PlayerRef(Player.You))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "Greg Staples"
        flavorText = "As fickle as lightning, as slippery as an eel."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea1b0791-618b-4060-b4d9-3bd7a778098e.jpg?1783943240"
    }
}
