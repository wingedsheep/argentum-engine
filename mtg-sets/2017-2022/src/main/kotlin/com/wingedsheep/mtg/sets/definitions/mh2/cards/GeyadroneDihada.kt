package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GeyadroneDihada = card("Geyadrone Dihada") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "BRU"
    typeLine = "Legendary Planeswalker — Dihada"
    oracleText = "Protection from permanents with corruption counters on them\n" +
        "+1: Each opponent loses 2 life and you gain 2 life. Put a corruption counter on up to one other target creature or planeswalker.\n" +
        "−3: Gain control of target creature or planeswalker until end of turn. Untap it and put a corruption counter on it. It gains haste until end of turn.\n" +
        "−7: Gain control of each permanent with a corruption counter on it."

    startingLoyalty = 4
    keywordAbility(KeywordAbility.Protection(ProtectionScope.WithCounter(CounterType.CORRUPTION)))

    loyaltyAbility(+1) {
        val t = target(TargetFilter(GameObjectFilter.CreatureOrPlaneswalker).other(), optional = true)
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(2) then
            Effects.AddCounters(CounterType.CORRUPTION, 1, t)
        description = "Each opponent loses 2 life and you gain 2 life. Put a corruption counter on up to one other target creature or planeswalker."
    }

    loyaltyAbility(-3) {
        val t = target(TargetFilter(GameObjectFilter.CreatureOrPlaneswalker))
        effect = Effects.GainControl(t, Duration.EndOfTurn) then Effects.Untap(t) then
            Effects.AddCounters(CounterType.CORRUPTION, 1, t) then Effects.GrantKeyword(Keyword.HASTE, t)
        description = "Gain control of target creature or planeswalker until end of turn. Untap it and put a corruption counter on it. It gains haste until end of turn."
    }

    loyaltyAbility(-7) {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Permanent.withCounter(CounterType.CORRUPTION)),
            Effects.GainControl(EffectTarget.IterationEntity)
        )
        description = "Gain control of each permanent with a corruption counter on it."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "199"
        artist = "Ekaterina Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d228005-91f1-451e-ab6f-1f86316708a7.jpg?1783926815"
        ruling("2021-06-18", "Creatures with corruption counters can still attack Dihada, but the damage they would deal will be prevented.")
        ruling("2021-06-18", "Geyadrone Dihada can't be targeted, dealt damage, or enchanted by any permanent with a corruption counter on it. If it somehow becomes a creature, it also can't be blocked or equipped by those permanents. This includes being the target of activated and triggered abilities of those permanents.")
        ruling("2021-06-18", "When Dihada leaves the battlefield, permanents keep their corruption counters. If you later control another Geyadrone Dihada, it will have protection from those permanents.")
    }
}
