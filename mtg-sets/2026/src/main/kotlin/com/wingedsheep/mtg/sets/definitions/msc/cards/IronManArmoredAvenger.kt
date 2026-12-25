package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val IronManArmoredAvenger = card("Iron Man, Armored Avenger") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Human Hero"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever you draw a card, put a +1/+1 counter on target creature.\n" +
        "Whenever Iron Man attacks, other attacking modified creatures gain flying until end of turn. " +
        "(Equipment, Auras you control, and counters are modifications.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.draws()
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.grantKeywordToAll(Keyword.FLYING, GroupFilter(GameObjectFilter.Creature.attacking().withStatePredicate(StatePredicate.IsModified), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Carlos Dattoli"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94af0633-59c6-4893-ab44-232d37573dde.jpg?1783903295"
    }
}
