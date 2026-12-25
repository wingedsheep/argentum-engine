package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MirkoObsessiveTheorist = card("Mirko, Obsessive Theorist") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Vampire Detective"
    power = 1
    toughness = 3
    oracleText = "Flying, vigilance\n" +
        "Whenever you surveil, put a +1/+1 counter on Mirko.\n" +
        "At the beginning of your end step, you may return target creature card with power less than " +
        "Mirko's from your graveyard to the battlefield with a finality counter on it. (If it would die, " +
        "exile it instead.)"

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.surveils()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val t = target(TargetFilter(GameObjectFilter.Creature.ownedByYou().powerLessThanEntity(EffectTarget.Self), zone = Zone.GRAVEYARD))
        effect = Effects.May(Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD, addCounterType = CounterType.FINALITY))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Heonhwa"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/690acbbf-5e92-4323-b939-31bdb07f9905.jpg?1783913056"
        ruling("2024-02-02", "An ability that triggers \"whenever you surveil\" triggers after you're done surveilling, even if you have fewer cards in your library than the number of cards you're instructed to surveil. It even triggers if you have no cards in your library.")
        ruling("2024-02-02", "Multiple finality counters on a single permanent are redundant.")
        ruling("2024-02-02", "Finality counters work on any permanent, not only creatures. If a permanent with a finality counter on it would go to a graveyard from the battlefield, exile it instead.")
        ruling("2024-02-02", "Finality counters don't stop permanents from going to zones other than the graveyard from the battlefield. For example, if a permanent with a finality counter on it would be put into its owner's hand from the battlefield, it does so normally.")
        ruling("2024-02-02", "Finality counters aren't keyword counters, and a finality counter doesn't give any abilities to the permanent it's on. If that permanent loses its abilities and then would go to a graveyard, it will still be exiled instead.")
    }
}
