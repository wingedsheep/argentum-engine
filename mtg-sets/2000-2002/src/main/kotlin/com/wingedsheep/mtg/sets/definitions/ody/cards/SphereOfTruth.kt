package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

val SphereOfTruth = card("Sphere of Truth") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "If a white source would deal damage to you, prevent 2 of that damage."

    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.fixed(2),
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.You,
                source = GameObjectFilter.Any.withColor(Color.WHITE)
            )
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Christopher Moeller"
        flavorText = "Truth tempers fanaticism."
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c3de9f5-a05c-4341-a2c2-a1a475d400fd.jpg?1783945270"
    }
}
