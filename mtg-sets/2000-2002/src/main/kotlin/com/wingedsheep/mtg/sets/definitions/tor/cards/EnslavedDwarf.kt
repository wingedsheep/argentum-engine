package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Enslaved Dwarf
 * {R}
 * Creature — Dwarf
 * 1/1
 * {R}, Sacrifice this creature: Target black creature gets +1/+0 and gains first strike until end of turn.
 */
val EnslavedDwarf = card("Enslaved Dwarf") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf"
    oracleText = "{R}, Sacrifice this creature: Target black creature gets +1/+0 and gains first strike until end of turn."
    power = 1
    toughness = 1
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature.withColor(Color.BLACK))
        effect = Effects.ModifyStats(1, 0, t) then Effects.GrantKeyword(Keyword.FIRST_STRIKE, t)
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Terese Nielsen"
        flavorText = "Captive dwarves always regain their freedom, either through escape or through a desperate, fiery death."
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da5003a6-211e-43d3-9a3c-756496357163.jpg"
    }
}
