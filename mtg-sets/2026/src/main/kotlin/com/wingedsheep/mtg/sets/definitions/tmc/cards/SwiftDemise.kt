package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SwiftDemise = card("Swift Demise") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Swift Demise deals 1 damage to target creature. Then destroy each creature you don't control that was dealt damage this turn."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, t) then
            Effects.DestroyAll(GameObjectFilter.Creature.youDontControl().wasDealtDamageThisTurn())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Anna Pavleeva"
        flavorText = "\"My patience wears thin!\""
        imageUri = "https://cards.scryfall.io/normal/front/4/4/442feb65-9c0f-4962-8518-78e6d314c916.jpg?1783904168"
    }
}
