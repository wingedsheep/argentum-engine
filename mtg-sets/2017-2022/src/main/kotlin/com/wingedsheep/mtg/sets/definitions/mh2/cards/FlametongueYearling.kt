package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FlametongueYearling = card("Flametongue Yearling") {
    manaCost = "{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Kavu"
    power = 2
    toughness = 1
    oracleText = "Multikicker {2} (You may pay an additional {2} any number of times as you cast this spell.)\n" +
        "This creature enters with a +1/+1 counter on it for each time it was kicked.\n" +
        "When this creature enters, it deals damage equal to its power to target creature."

    keywordAbility(KeywordAbility.multikicker("{2}"))

    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = DynamicAmounts.castChoice(ChoiceSlot.KICKED)
        )
    )

    triggeredAbility {
        trigger = Triggers.self.enters()
        val x = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), x)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "125"
        artist = "Milivoj Ćeran"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33ab05b5-d6f5-439c-9aed-1a58ceb282ad.jpg?1783926845"
        ruling("2021-06-18", "Flametongue Yearling's last triggered ability checks its power when it resolves. If it isn't on the battlefield when it resolves, its last known information will be used. This may result in no damage being dealt if it had 0 or less power when it left the battlefield.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
