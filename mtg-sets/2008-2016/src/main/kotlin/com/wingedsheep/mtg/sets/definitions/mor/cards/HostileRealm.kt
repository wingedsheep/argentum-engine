package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Hostile Realm
 * {2}{R}
 * Enchantment — Aura
 * Enchant land
 * Enchanted land has "{T}: Target creature can't block this turn."
 *
 * The tap ability is granted to the enchanted land ([GrantActivatedAbility]), so the land's
 * controller activates it and the land itself taps — like Friendly Neighborhood.
 */
val HostileRealm = card("Hostile Realm") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land has \"{T}: Target creature can't block this turn.\""

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val creature = target(TargetFilter.Creature)
                effect = Effects.CantBlock(creature)
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "91"
        artist = "John Avon"
        flavorText = "Lorwyn's crust explodes with power when the greater elementals are born. " +
            "The flamekin use the fallout as cover for forays into enemy territory."
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e172b353-7a16-4831-b735-206230b22e59.jpg?1783942786"
    }
}
