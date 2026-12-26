package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.AnyTarget

val PollenRemedy = card("Pollen Remedy") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Kicker—Sacrifice a land. (You may sacrifice a land in addition to any other costs as you cast " +
        "this spell.)\n" +
        "Prevent the next 3 damage that would be dealt this turn to any number of targets, divided as you " +
        "choose. If this spell was kicked, prevent the next 6 damage this way instead."

    keywordAbility(KeywordAbility.kicker(Costs.additional.SacrificePermanent(GameObjectFilter.Land)))

    spell {
        target = AnyTarget(count = 3, minCount = 0, optional = true)
        effect = Effects.PreventDamage(amount = DynamicAmounts.fixed(3), dividedAmongTargets = true)

        kickerTarget = AnyTarget(count = 6, minCount = 0, optional = true)
        kickerEffect = Effects.PreventDamage(amount = DynamicAmounts.fixed(6), dividedAmongTargets = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/9797c813-0cda-44ad-ae41-330e9bde9cb9.jpg?1783945628"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
