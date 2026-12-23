package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArensonsAura = card("Arenson's Aura") {
    manaCost = "{2}{W}"
    colorIdentity = "WU"
    typeLine = "Enchantment"
    oracleText = "{W}, Sacrifice an enchantment: Destroy target enchantment.\n" +
        "{3}{U}{U}: Counter target enchantment spell."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Sacrifice(GameObjectFilter.Enchantment))
        val enchantment = target(TargetFilter.Enchantment)
        effect = Effects.Destroy(enchantment)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{U}{U}")
        target(TargetFilter(GameObjectFilter.Enchantment, zone = Zone.STACK))
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Nicola Leonard"
        flavorText = "\"I have my faith, and I have my prayers. But if push comes to shove, I've also got a little something extra.\"\n—Halvor Arenson, Kjeldoran Priest"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f94f3e87-1b39-49a8-ad0d-f18c854e298a.jpg?1783947530"
    }
}
