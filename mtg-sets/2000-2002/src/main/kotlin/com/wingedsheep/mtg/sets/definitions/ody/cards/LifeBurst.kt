package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val LifeBurst = card("Life Burst") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target player gains 4 life, then gains 4 life for each card named Life Burst in each graveyard."

    spell {
        val t = target(Targets.Player)
        effect = Effects.GainLife(4, t) then Effects.GainLife(
            DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.named("Life Burst")) * 4,
            t
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "John Avon"
        flavorText = "As uplifting as a mystic's dreams."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f8eee50-efd2-45fd-b815-051167ef4541.jpg?1783945277"
    }
}
