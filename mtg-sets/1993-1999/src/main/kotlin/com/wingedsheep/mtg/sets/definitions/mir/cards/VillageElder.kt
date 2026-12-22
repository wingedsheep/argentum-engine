package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VillageElder = card("Village Elder") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 1
    oracleText = "{G}, {T}, Sacrifice a Forest: Regenerate target creature."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{G}"),
            Costs.Tap,
            Costs.Sacrifice(GameObjectFilter.Land.withSubtype(Subtype.FOREST))
        )
        val creature = target(TargetFilter.Creature)
        effect = Effects.Regenerate(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "251"
        artist = "Donato Giancola"
        flavorText = "\"Enchant me with your tale-telling. Tell about Tree, Grass, River, and Wind. / Tell why Truth must fight with Falsehood, and why Truth will always win.\"\n—\"Love Song of Night and Day\""
        imageUri = "https://cards.scryfall.io/normal/front/2/5/253a1d97-ec45-41c9-ba81-bbb6ab584b2b.jpg?1783947057"
    }
}
