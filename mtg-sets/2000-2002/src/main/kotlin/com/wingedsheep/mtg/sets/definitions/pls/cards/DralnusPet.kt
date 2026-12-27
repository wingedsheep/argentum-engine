package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.EntersWithAbilities
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val DralnusPet = card("Dralnu's Pet") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "UB"
    typeLine = "Creature — Shapeshifter"
    power = 2
    toughness = 2
    oracleText = "Kicker—{2}{B}, Discard a creature card. (You may pay {2}{B} and discard a creature card in " +
        "addition to any other costs as you cast this spell.)\n" +
        "If this creature was kicked, it enters with flying and with X +1/+1 counters on it, where X is " +
        "the discarded card's mana value."

    keywordAbility(KeywordAbility.kicker("{2}{B}", Costs.additional.DiscardCards(filter = GameObjectFilter.Creature)))

    replacementEffect(EntersWithAbilities(
        keywords = listOf(Keyword.FLYING),
        selfOnly = true,
        condition = Conditions.WasKicked
    ))
    replacementEffect(EntersWithDynamicCounters(
        count = DynamicAmounts.conditional(
            Conditions.WasKicked,
            DynamicAmounts.discardedAsCostTotalManaValue(),
            DynamicAmounts.fixed(0)
        )
    ))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd5f4daf-7b54-4425-a93a-19532dfb83ca.jpg?1783945626"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2009-10-01", "If Dralnu's Pet is kicked, Dralnu's Pet will have flying from the moment it enters. This will trigger abilities that look for a creature with flying entering.")
    }
}
