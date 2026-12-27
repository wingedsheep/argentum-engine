package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KataraWaterbendingMaster = card("Katara, Waterbending Master") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Warrior Ally"
    power = 1
    toughness = 3
    oracleText = "Whenever you cast a spell during an opponent's turn, you get an experience counter.\n" +
        "Whenever Katara attacks, you may draw a card for each experience counter you have. If you do, " +
        "discard a card."

    triggeredAbility {
        trigger = Triggers.you.casts()
        triggerRestriction = Conditions.IsOpponentsTurn
        effect = Effects.AddCounters(CounterType.EXPERIENCE, 1, EffectTarget.Controller)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.May(
            Effects.DrawCards(DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE)) then
                Effects.Discard(1)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "93"
        artist = "Yueko"
        flavorText = "\"The strength of your heart makes you who you are.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c348122-37e0-443b-861d-ccf2837ce7a3.jpg?1783904828"
        ruling("2025-10-02", "The experience counter goes on you, the player, not on Katara. You will keep that counter even if Katara, Waterbending Master dies.")
        ruling("2025-10-02", "All experience counters are identical, no matter how you got them. For example, Katara's last ability will count experience counters that you got from the first ability, from another ability, from another copy of Katara, Waterbending Master, and so on.")
    }
}
