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

val Rakavolver = card("Rakavolver") {
    manaCost = "{2}{R}"
    colorIdentity = "WUR"
    typeLine = "Creature — Volver"
    power = 2
    toughness = 2
    oracleText = "Kicker {1}{W} and/or {U} (You may pay an additional {1}{W} and/or {U} as you cast this spell.)\n" +
        "If this creature was kicked with its {1}{W} kicker, it enters with two +1/+1 counters on it and " +
        "with \"Whenever this creature deals damage, you gain that much life.\"\n" +
        "If this creature was kicked with its {U} kicker, it enters with a +1/+1 counter on it and with " +
        "flying."

    keywordAbility(KeywordAbility.kicker("{1}{W}"))
    keywordAbility(KeywordAbility.kicker("{U}"))

    replacementEffect(
        EntersWithCounters(count = 2, selfOnly = true, condition = Conditions.WasKickedWithFirstKicker)
    )
    replacementEffect(
        EntersWithAbilities(
            selfOnly = true,
            condition = Conditions.WasKickedWithFirstKicker,
            triggeredAbilities = listOf(grantedTriggeredAbility {
                trigger = Triggers.self.dealsDamage()
                effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount())
            })
        )
    )

    replacementEffect(
        EntersWithCounters(count = 1, selfOnly = true, condition = Conditions.WasKickedWithSecondKicker)
    )
    replacementEffect(
        EntersWithAbilities(
            selfOnly = true,
            condition = Conditions.WasKickedWithSecondKicker,
            keywords = listOf(Keyword.FLYING)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43787e24-0b7d-4005-8db4-68544476bd34.jpg?1783945342"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
