package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FalconJoaquinTorres = card("Falcon, Joaquin Torres") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Bird Human Hero"
    power = 2
    toughness = 2
    oracleText = "Flying, lifelink\n" +
        "Battalion — Whenever Falcon and at least two other creatures attack, put a +1/+1 counter on him " +
        "and scry 1. (Look at the top card of your library. You may put that card on the bottom.)"

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.AttackerCountAtLeast(3)))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.Scry(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "593"
        artist = "Nathaniel Himawan"
        flavorText = "\"Don't be jealous if he likes me better, Sam. Redwing is like, my brother now. Sort of.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfa4837b-7d37-4026-a49d-eaf311d60e33.jpg?1783903087"
    }
}
