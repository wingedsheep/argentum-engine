package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DiversionaryTactics = card("Diversionary Tactics") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Tap two untapped creatures you control: Tap target creature."

    activatedAbility {
        cost = Costs.TapPermanents(count = 2, filter = GameObjectFilter.Creature)
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Jerry Tiritilli"
        flavorText = "\"It's the oldest trick in the book,\" said Guff. \"And I ought to know—I wrote it.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e5061e4-a76d-4a7c-b196-96c81f94e0e5.jpg?1783945357"
    }
}
