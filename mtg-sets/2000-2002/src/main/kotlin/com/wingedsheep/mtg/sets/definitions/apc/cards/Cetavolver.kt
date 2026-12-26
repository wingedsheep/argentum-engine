package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EntersWithAbilities
import com.wingedsheep.sdk.scripting.KeywordAbility

val Cetavolver = card("Cetavolver") {
    manaCost = "{1}{U}"
    colorIdentity = "URG"
    typeLine = "Creature — Volver"
    power = 1
    toughness = 1
    oracleText = "Kicker {1}{R} and/or {G} (You may pay an additional {1}{R} and/or {G} as you cast this spell.)\n" +
        "If this creature was kicked with its {1}{R} kicker, it enters with two +1/+1 counters on it and " +
        "with first strike.\n" +
        "If this creature was kicked with its {G} kicker, it enters with a +1/+1 counter on it and with " +
        "trample."

    keywordAbility(KeywordAbility.kicker("{1}{R}"))
    keywordAbility(KeywordAbility.kicker("{G}"))

    replacementEffect(
        EntersWithCounters(count = 2, selfOnly = true, condition = Conditions.WasKickedWithFirstKicker)
    )
    replacementEffect(
        EntersWithAbilities(
            selfOnly = true,
            condition = Conditions.WasKickedWithFirstKicker,
            keywords = listOf(Keyword.FIRST_STRIKE)
        )
    )

    replacementEffect(
        EntersWithCounters(count = 1, selfOnly = true, condition = Conditions.WasKickedWithSecondKicker)
    )
    replacementEffect(
        EntersWithAbilities(
            selfOnly = true,
            condition = Conditions.WasKickedWithSecondKicker,
            keywords = listOf(Keyword.TRAMPLE)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Gary Ruddell"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69063cc2-4f6e-4cce-bb09-ccd57b69b993.jpg?1783945354"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
