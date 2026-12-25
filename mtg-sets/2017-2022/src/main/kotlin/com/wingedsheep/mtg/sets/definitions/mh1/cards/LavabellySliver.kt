package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val LavabellySliver = card("Lavabelly Sliver") {
    manaCost = "{1}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "Sliver creatures you control have \"When this creature enters, it deals 1 damage to target player " +
        "or planeswalker and you gain 1 life.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.enters()
                val t = target(Targets.PlayerOrPlaneswalker)
                effect = Effects.DealDamage(1, t) then Effects.GainLife(1)
            },
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver").youControl())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "207"
        artist = "Mark Behm"
        flavorText = "Warm enough to incubate eggs or incinerate those who would eat them."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6f0c9d6-cffc-4d8c-b455-e9feb8748aa7.jpg?1783933082"
    }
}
