package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

val SphereOfGrace = card("Sphere of Grace") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "If a black source would deal damage to you, prevent 2 of that damage."

    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.fixed(2),
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.You,
                source = GameObjectFilter.Any.withColor(Color.BLACK)
            )
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Christopher Moeller"
        flavorText = "Grace repels darkness."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5b49d82-6d11-4294-a367-0b5b45c05e44.jpg?1783945272"
    }
}
