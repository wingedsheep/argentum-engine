package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val QuicksilverDagger = card("Quicksilver Dagger") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"{T}: This creature deals 1 damage to target player or planeswalker. You " +
        "draw a card.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Tap
            val t = target(Targets.PlayerOrPlaneswalker)
            effect = Effects.DealDamage(1, t) then Effects.DrawCards(1)
        })
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "118"
        artist = "Alex Horley-Orlandelli"
        flavorText = "The dwarves call their quicksilver techniques \"improvisational weaponsmithing.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83c74012-6060-4fad-aa73-6e6afd33c482.jpg?1783945331"
        ruling("2022-12-08", "The enchanted creature is the source of both the damage ability and the resulting damage, not Quicksilver Dagger.")
    }
}
