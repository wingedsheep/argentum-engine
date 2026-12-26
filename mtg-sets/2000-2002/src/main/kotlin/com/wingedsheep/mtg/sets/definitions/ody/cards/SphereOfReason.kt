package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

val SphereOfReason = card("Sphere of Reason") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "If a blue source would deal damage to you, prevent 2 of that damage."

    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.fixed(2),
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.You,
                source = GameObjectFilter.Any.withColor(Color.BLUE)
            )
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "51"
        artist = "Christopher Moeller"
        flavorText = "Reason exposes deception."
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76ef2016-b3c8-4615-a056-3000bcccb68e.jpg?1783945269"
    }
}
