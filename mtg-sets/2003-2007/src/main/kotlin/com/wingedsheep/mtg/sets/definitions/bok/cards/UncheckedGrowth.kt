package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val UncheckedGrowth = card("Unchecked Growth") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant — Arcane"
    oracleText = "Target creature gets +4/+4 until end of turn. If it's a Spirit, it gains trample until end of turn."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(4, 4, t) then Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Creature.withSubtype("Spirit"), t),
            Effects.GrantKeyword(Keyword.TRAMPLE, t)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "148"
        artist = "Tsutomu Kawade"
        flavorText = "\"That energy was once granted to growing things. Now the kami keep it for themselves, releasing it in sudden floods that overwhelm flesh and foliage alike.\"\n—Sakiko, Mother of Summer"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7791182-fe63-47bc-9fdf-ef346d6ad4b5.jpg?1783944179"
    }
}
