package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val OathOfLimDul = card("Oath of Lim-Dûl") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever you lose life, for each 1 life you lost, sacrifice a permanent other than this " +
        "enchantment unless you discard a card. (Damage dealt to you causes you to lose life.)\n" +
        "{B}{B}: Draw a card."

    triggeredAbility {
        trigger = Triggers.you.losesLife()
        effect = Effects.Repeat(
            DynamicAmounts.triggerLifeLost(),
            Effects.PayOrSuffer(
                cost = Costs.pay.Discard(),
                suffer = Effects.SacrificeOwn(GameObjectFilter.Permanent, excludeSource = true)
            )
        )
    }

    activatedAbility {
        cost = Costs.Mana("{B}{B}")
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "156"
        artist = "Douglas Shuler"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f16df768-06de-43a0-b548-44fb0887490b.jpg?1783947496"
    }
}
