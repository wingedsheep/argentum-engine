package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MonstrosityOfTheLake = card("Monstrosity of the Lake") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Kraken"
    power = 4
    toughness = 6
    oracleText = "When Monstrosity of the Lake enters, you may pay {5}. If you do, tap all creatures your opponents " +
        "control, then put a stun counter on each of those creatures. (If a permanent with a stun counter " +
        "would become untapped, remove one from it instead.)\n" +
        "Islandcycling {2} ({2}, Discard this card: Search your library for an Island card, reveal it, put " +
        "it into your hand, then shuffle.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.MayPay(ManaCost.parse("{5}"), Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.opponentControls()), Effects.Tap(EffectTarget.IterationEntity) then Effects.AddCounters(CounterType.STUN, 1, EffectTarget.IterationEntity)))
    }

    keywordAbility(KeywordAbility.typecycling("Island", ManaCost.parse("{2}")))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Ben Wootten"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d72aa8fc-6808-4865-879e-417a300c40de.jpg?1783916033"
        ruling("2023-06-16", "Typecycling is a form of cycling. Any ability that triggers on a card being cycled also triggers on a card being typecycled. Any ability that stops a cycling ability from being activated also stops a typecycling ability from being activated.")
        ruling("2023-06-16", "Unlike the normal cycling ability, typecycling doesn't allow you to draw a card. Rather, it lets you search your library for a card with the type or types indicated by the ability name. For example, a card with basic landcycling lets you search for a basic land card, and a card with Wizardcycling lets you search for a Wizard card.")
    }
}
