package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.DamageType

val WallOfSouls = card("Wall of Souls") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 4
    oracleText = "Defender (This creature can't attack.)\n" +
        "Whenever this creature is dealt combat damage, it deals that much damage to target opponent or " +
        "planeswalker."

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage(damageType = DamageType.Combat)
        val t = target(Targets.OpponentOrPlaneswalker)
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "75"
        artist = "John Matson"
        flavorText = "\"It is the nature of evil to turn you against yourself.\"\n—Starke"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bca2c333-405f-4c1b-a02a-f1fadb3e1d29.jpg?1783946559"
        ruling("2004-10-04", "Redirected damage is still combat damage, so it will trigger on combat damage that is redirected to it.")
    }
}
