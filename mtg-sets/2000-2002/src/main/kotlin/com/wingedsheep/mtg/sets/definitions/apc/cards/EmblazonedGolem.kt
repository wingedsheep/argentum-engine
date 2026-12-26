package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.XManaPayment

val EmblazonedGolem = card("Emblazoned Golem") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 1
    toughness = 2
    oracleText = "Kicker {X} (You may pay an additional {X} as you cast this spell.)\n" +
        "Spend only colored mana on X. No more than one mana of each color may be spent this way.\n" +
        "If this creature was kicked, it enters with X +1/+1 counters on it."

    keywordAbility(KeywordAbility.kicker("{X}", xPayment = XManaPayment.DISTINCT_COLORS))
    replacementEffect(
        EntersWithDynamicCounters(
            count = DynamicAmounts.conditional(
                Conditions.WasKicked, DynamicAmounts.xValue(), DynamicAmounts.fixed(0)
            )
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98527fc6-4f4c-4ded-9e72-49186b7e5bd3.jpg?1783945326"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
