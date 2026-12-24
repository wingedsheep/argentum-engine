package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val CircleOfProtectionShadow = card("Circle of Protection: Shadow") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{1}: The next time a creature of your choice with shadow would deal damage to you this turn, " +
        "prevent that damage."

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(GameObjectFilter.Creature.withKeyword(Keyword.SHADOW)),
            nextInstanceOnly = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "12"
        artist = "Harold McNeill"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49f29a3b-7136-496c-bc29-8808bfff0f82.jpg?1783946668"
        ruling("2004-10-04", "It can be used on non-combat damage which happens to come from creatures with the Shadow ability.")
    }
}
