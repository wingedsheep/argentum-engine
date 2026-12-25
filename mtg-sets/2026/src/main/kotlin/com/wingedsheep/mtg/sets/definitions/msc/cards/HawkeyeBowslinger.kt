package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HawkeyeBowslinger = card("Hawkeye, Bowslinger") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Archer Hero"
    power = 3
    toughness = 3
    oracleText = "Reach, vigilance\n" +
        "Whenever you cast a spell that targets a creature, put a +1/+1 counter on Hawkeye. Scry 1. (Look " +
        "at the top card of your library. You may put that card on the bottom.)"

    keywords(Keyword.REACH, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.TargetsMatching(GameObjectFilter.Creature)))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.Scry(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "596"
        artist = "Nanna Marie Steffensen"
        flavorText = "\"Go out, fight hard, screw up. Save the world a few times . . . Just keep taking the shots, okay?\""
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec6889e2-14ad-4193-9272-c1c758f61724.jpg?1783903084"
    }
}
