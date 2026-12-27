package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DutifulKnowledgeSeeker = card("Dutiful Knowledge Seeker") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Fox Spirit"
    power = 2
    toughness = 2
    oracleText = "Whenever one or more cards are put into a library from anywhere, put a +1/+1 counter on this " +
        "creature.\n" +
        "{3}: Put target card from a graveyard on the bottom of its owner's library."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Any).putIntoLibrary()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        val t = target(TargetFilter.CardInGraveyard)
        effect = Effects.PutOnBottomOfLibrary(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "TAPIOCA"
        flavorText = "Wan Shi Tong rewards those who provide rare and insightful tomes."
        imageUri = "https://cards.scryfall.io/normal/front/3/3/332914f3-9c79-4f76-882e-f72e42681d21.jpg?1783904831"
    }
}
