package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Myr Galvanizer — Scars of Mirrodin #181
 * {3} · Artifact Creature — Myr 2/2
 *
 * Other Myr creatures you control get +1/+1.
 * {1}, {T}: Untap each other Myr you control.
 *
 * The untap reaches every other Myr *permanent* you control (not only creatures), so it uses a
 * permanent filter; the lord bonus is creature-only.
 */
val MyrGalvanizer = card("Myr Galvanizer") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Myr"
    power = 2
    toughness = 2
    oracleText = "Other Myr creatures you control get +1/+1.\n{1}, {T}: Untap each other Myr you control."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.MYR).youControl(), excludeSelf = true)
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Patterns.Group.untapGroup(
            GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.MYR).youControl(), excludeSelf = true)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "181"
        artist = "Greg Staples"
        flavorText = "\"We can't quite determine what they're doing, but they seem to be doing it quite well.\"\n—Vedalken research notes"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e55ca835-b7f3-497c-b0bc-50a182cabecf.jpg?1783941702"
    }
}
