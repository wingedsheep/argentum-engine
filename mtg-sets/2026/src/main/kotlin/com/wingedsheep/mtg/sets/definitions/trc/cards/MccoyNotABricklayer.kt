package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MccoyNotABricklayer = card("McCoy, Not a Bricklayer") {
    manaCost = "{3}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Doctor"
    power = 0
    toughness = 4
    oracleText = "Whenever McCoy or another Doctor you control enters, put a +1/+1 counter on each creature you " +
        "control.\n" +
        "Creatures you control with counters on them have lifelink."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.another(GameObjectFilter.Creature.youControl().withSubtype("Doctor")).enters())
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK, GroupFilter(GameObjectFilter.Creature.youControl().withAnyCounter()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "Randy Gallegos"
        flavorText = "\"By golly, Jim, I'm beginning to think I can cure a rainy day.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b19d93bc-dfa9-466c-9ebb-44e28ac3d8ff.jpg?1794300023"
    }
}
