package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val WeightOfSpires = card("Weight of Spires") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Weight of Spires deals damage to target creature equal to the number of nonbasic lands that " +
        "creature's controller controls."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(
            DynamicAmounts.count(
                Player.ControllerOf("target creature"),
                Zone.BATTLEFIELD,
                GameObjectFilter.NonbasicLand
            ),
            creature
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "78"
        artist = "Michael Sutfin"
        flavorText = "\"Finally, a good use for an Azorius courthouse.\"\n—Ghut Rak, Gruul guildmage"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5f26a87-4562-450c-800b-7d4acc1ae17b.jpg?1783943416"
    }
}
