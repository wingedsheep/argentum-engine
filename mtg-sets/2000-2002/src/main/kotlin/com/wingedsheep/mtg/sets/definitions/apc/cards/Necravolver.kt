package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EntersWithAbilities
import com.wingedsheep.sdk.scripting.KeywordAbility

val Necravolver = card("Necravolver") {
    manaCost = "{2}{B}"
    colorIdentity = "WBG"
    typeLine = "Creature — Volver"
    power = 2
    toughness = 2
    oracleText = "Kicker {1}{G} and/or {W} (You may pay an additional {1}{G} and/or {W} as you cast this spell.)\n" +
        "If this creature was kicked with its {1}{G} kicker, it enters with two +1/+1 counters on it and " +
        "with trample.\n" +
        "If this creature was kicked with its {W} kicker, it enters with a +1/+1 counter on it and with " +
        "\"Whenever this creature deals damage, you gain that much life.\""

    keywordAbility(KeywordAbility.kicker("{1}{G}"))
    keywordAbility(KeywordAbility.kicker("{W}"))

    replacementEffect(
        EntersWithCounters(count = 2, selfOnly = true, condition = Conditions.WasKickedWithFirstKicker)
    )
    replacementEffect(
        EntersWithAbilities(
            selfOnly = true,
            condition = Conditions.WasKickedWithFirstKicker,
            keywords = listOf(Keyword.TRAMPLE)
        )
    )

    replacementEffect(
        EntersWithCounters(count = 1, selfOnly = true, condition = Conditions.WasKickedWithSecondKicker)
    )
    replacementEffect(
        EntersWithAbilities(
            selfOnly = true,
            condition = Conditions.WasKickedWithSecondKicker,
            triggeredAbilities = listOf(grantedTriggeredAbility {
                trigger = Triggers.self.dealsDamage()
                effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
            })
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/232c32d9-9b0c-458d-b1b3-e4219bd34c82.jpg?1783945348"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
