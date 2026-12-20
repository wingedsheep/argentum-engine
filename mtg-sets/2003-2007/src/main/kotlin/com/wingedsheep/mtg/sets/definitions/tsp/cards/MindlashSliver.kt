package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Mindlash Sliver
 * {B}
 * Creature — Sliver
 * 1/1
 * All Slivers have "{1}, Sacrifice this permanent: Each player discards a card."
 *
 * "All Slivers" is the bare tribal noun — every Sliver *permanent*, whoever controls it.
 */
val MindlashSliver = card("Mindlash Sliver") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Sliver"
    power = 1
    toughness = 1
    oracleText = "All Slivers have \"{1}, Sacrifice this permanent: Each player discards a card.\""

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeSelf),
                effect = Effects.EachPlayerDiscards(1)
            ),
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "118"
        artist = "Jeff Miracola"
        flavorText = "Though Dominaria's queenless slivers lack a single purpose, in some the instinct for self-sacrifice remains extremely strong."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8c54575-dc1d-491c-a4f6-41f76eba2a2d.jpg?1783943231"
        ruling(
            "2013-07-01",
            "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some abilities, like flying, having more than one instance of the ability doesn't provide any additional benefit."
        )
        ruling(
            "2013-07-01",
            "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures."
        )
    }
}
