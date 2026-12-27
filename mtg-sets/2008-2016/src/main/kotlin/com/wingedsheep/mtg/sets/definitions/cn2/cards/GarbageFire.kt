package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.dsl.DynamicAmounts

val GarbageFire = card("Garbage Fire") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Reveal this card as you draft it and note how many cards you've drafted this draft round, including this card.\n" +
        "Garbage Fire deals damage to target creature equal to the highest number you noted for cards named Garbage Fire."

    draftAbility = DraftAbility.GARBAGE_FIRE

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.draftCount(DraftAbility.GARBAGE_FIRE), creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d76b91e-e79c-4c7e-ae3c-2b27b7e871ef.jpg?1783937348"
        ruling("2016-08-23", "For example, if you draft Garbage Fire as the third card in a draft round and then another one as the twelfth card in a draft round, each Garbage Fire will deal 12 damage. Yikes.")
        ruling("2016-08-23", "If you somehow cast, copy, or gain control of Garbage Fire but you didn't draft one, the highest noted number is considered to be 0, so Garbage Fire won't deal any damage.")
    }
}
