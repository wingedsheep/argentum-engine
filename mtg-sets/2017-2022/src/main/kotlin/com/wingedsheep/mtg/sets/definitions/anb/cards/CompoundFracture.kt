package com.wingedsheep.mtg.sets.definitions.anb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val CompoundFracture = card("Compound Fracture") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target creature gets -1/-1 until end of turn. It gets an additional -1/-1 until end of turn for " +
        "each card named Compound Fracture in your graveyard."

    val reduction = -1 - DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Any.named("Compound Fracture"))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(reduction, reduction, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Anna Pavleeva"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fba3d009-6cd3-4a2a-9154-954812097069.jpg?1783929822"
    }
}
