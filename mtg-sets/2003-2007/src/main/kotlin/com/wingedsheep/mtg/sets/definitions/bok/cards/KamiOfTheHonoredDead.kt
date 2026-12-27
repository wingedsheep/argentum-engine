package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity

val KamiOfTheHonoredDead = card("Kami of the Honored Dead") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever this creature is dealt damage, you gain that much life.\n" +
        "Soulshift 6 (When this creature dies, you may return target Spirit card with mana value 6 or less from your graveyard to your hand.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
    }

    soulshift(6)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "12"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46e53299-f480-4769-bfc6-86fb19964280.jpg?1783944214"
    }
}
