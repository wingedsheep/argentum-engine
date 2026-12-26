package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FloweringField = card("Flowering Field") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land has \"{T}: Prevent the next 1 damage that would be dealt to any target this turn.\""

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Tap
            val t = target(Targets.Any)
            effect = Effects.PreventNextDamage(1, t)
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Jeff Miracola"
        flavorText = "Some lands are soothing, and their peace can be felt in the soul."
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c241fd76-f52d-48fc-864c-57caffa700f6.jpg?1783945798"
        ruling("2004-10-04", "The land’s controller gets to activate the ability.")
    }
}
