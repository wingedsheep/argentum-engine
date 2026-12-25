package com.wingedsheep.mtg.sets.definitions.khc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HeroOfBretagard = card("Hero of Bretagard") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Warrior"
    power = 1
    toughness = 1
    oracleText = "Whenever one or more cards are put into exile from your hand or a spell or ability you control " +
        "exiles one or more permanents from the battlefield, put that many +1/+1 counters on this creature.\n" +
        "As long as this creature has five or more counters on it, it has flying and is an Angel in " +
        "addition to its other types.\n" +
        "As long as this creature has ten or more counters on it, it has indestructible and is a God in " +
        "addition to its other types."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Any).putIntoExile(
            from = setOf(Zone.HAND, Zone.BATTLEFIELD),
            includeTokens = true,
            fromYourZones = setOf(Zone.HAND),
            exiledByYourEffectFrom = setOf(Zone.BATTLEFIELD),
        )
        effect = Effects.Pipeline {
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, triggerCaptured.count, EffectTarget.Self))
        }
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, Filters.Self)
        condition = Conditions.SourceCounterCountAtLeast(null, 5)
    }

    staticAbility {
        ability = GrantSubtype("Angel", Filters.Self)
        condition = Conditions.SourceCounterCountAtLeast(null, 5)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, Filters.Self)
        condition = Conditions.SourceCounterCountAtLeast(null, 10)
    }

    staticAbility {
        ability = GrantSubtype("God", Filters.Self)
        condition = Conditions.SourceCounterCountAtLeast(null, 10)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Heonhwa"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/4458c16c-b71d-481d-863b-f2e3b1320178.jpg?1783928340"
        ruling("2021-06-18", "Neither the second nor the third ability of Hero of Bretagard refers to a specific kind of counter. Any counter that's on it will do.")
        ruling("2021-06-18", "Hero of Bretagard has recieved an update to its Oracle text. Specifically, its triggered ability doesn't care which player is exiling the cards and permanents. Cards put into exile from your hand for any reason, such as the foretell ability, cause the ability to trigger, and permanents exiled from the battlefield cause it to trigger if you controlled the spell or ability that exiled them.")
        ruling("2021-06-18", "Hero of Bretagard's triggered ability will trigger when a spell or ability you control exiles any permanent, including token permanents and permanents you don't control.")
        ruling("2021-06-18", "With ten or more counters on it, Hero of Bretagard will have flying and indestructible, and it will be an Angel and a God (and a Human and a Warrior, but those aren't as exciting).")
    }
}
