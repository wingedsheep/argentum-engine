package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Balthor the Stout — Torment #91
 * {1}{R}{R} · Legendary Creature — Dwarf Barbarian · 2/2
 *
 * Other Barbarian creatures get +1/+1.
 * {R}: Another target Barbarian creature gets +1/+0 until end of turn.
 */
val BalthorTheStout = card("Balthor the Stout") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Dwarf Barbarian"
    power = 2
    toughness = 2
    oracleText = "Other Barbarian creatures get +1/+1.\n" +
        "{R}: Another target Barbarian creature gets +1/+0 until end of turn."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Barbarian"), excludeSelf = true)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        val barbarian = target(TargetFilter.Creature.withSubtype("Barbarian").other())
        effect = Effects.ModifyStats(1, 0, barbarian)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e81ecdc5-d2c7-4292-9b59-fd6bf3ba29d5.jpg?1783945151"
    }
}
