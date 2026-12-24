package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CowardKiller = card("Coward // Killer") {
    colorIdentity = "R"

    layout = CardLayout.SPLIT

    face("Coward") {
        manaCost = "{1}{R}"
        typeLine = "Sorcery"
        oracleText = "Target creature can't block this turn and becomes a Coward in addition to its other types until end of turn.\nTime travel."
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.CantBlock(t) then Effects.AddSubtype("Coward", t) then Effects.TimeTravel()
        }
    }

    face("Killer") {
        manaCost = "{2}{R}{R}"
        typeLine = "Sorcery"
        oracleText = "Killer deals 3 damage to target creature and each other creature that shares a creature type with it."
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.withCardPredicate(CardPredicate.SharesCreatureTypeWith(t)) or GameObjectFilter.Creature.withStatePredicate(StatePredicate.IsEntity(t))),
                Effects.DealDamage(3, EffectTarget.IterationEntity)
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Bartek Fedyczak"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e389269-deef-4c48-b6d1-c505bf7cc6b3.jpg?1783914657"
        ruling("2023-10-13", "Time counters are usually found on cards with suspend and vanishing, but may be found on other cards as well. Notably, Sagas use lore counters to track their progress, not time counters. You can't move a Saga's chapters forward and backward this way.")
        ruling("2023-10-13", "To time travel, look at each permanent you control with a time counter on it and each suspended card you own in exile with a time counter on it. For each of them, you choose whether you want to put a time counter on that card or permanent, remove a time counter from it, or do neither. Then those changes all happen simultaneously.")
        ruling("2023-10-13", "If the target of Killer is illegal as the spell tries to resolve, it won't deal damage to any creatures.")
    }
}
