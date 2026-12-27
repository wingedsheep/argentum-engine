package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MourningThrull = card("Mourning Thrull") {
    manaCost = "{1}{W/B}"
    colorIdentity = "WB"
    typeLine = "Creature — Thrull"
    power = 1
    toughness = 1
    oracleText = "({W/B} can be paid with either {W} or {B}.)\n" +
        "Flying\n" +
        "Whenever this creature deals damage, you gain that much life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "146"
        artist = "Dany Orizio"
        flavorText = "During their ascent to spirithood, patriarchs of Orzhova shed both flesh and emotion. This earthly slag is collected and formed into thrulls."
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e2a217a-e47b-4874-9861-bb57c7b1f06a.jpg"
    }
}
