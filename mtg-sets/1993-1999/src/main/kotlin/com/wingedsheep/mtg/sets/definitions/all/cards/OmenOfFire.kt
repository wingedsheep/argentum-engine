package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OmenOfFire = card("Omen of Fire") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Return all Islands to their owners' hands. Each player sacrifices a Plains or a white permanent " +
        "of their choice for each white permanent they control."

    spell {
        val white = GameObjectFilter.Permanent.withColor(Color.WHITE)
        effect = Patterns.Group.returnAllToHand(GroupFilter(GameObjectFilter.Land.withSubtype(Subtype.ISLAND))) then
            Effects.Sacrifice(
                filter = GameObjectFilter.Land.withSubtype(Subtype.PLAINS) or white,
                count = DynamicAmounts.battlefield(Player.You, white).count(),
                target = EffectTarget.PlayerRef(Player.ActivePlayerFirst),
                countPerPlayer = true
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Pete Venters"
        flavorText = "\"Let Balduvia burn to warm Kjeldor's hearth!\"\n—General Varchild"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c724b46-6e17-4bee-9bc6-e9fc5a379dd7.jpg?1783947176"
    }
}
