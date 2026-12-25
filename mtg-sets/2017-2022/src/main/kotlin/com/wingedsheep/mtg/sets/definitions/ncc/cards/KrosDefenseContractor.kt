package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KrosDefenseContractor = card("Kros, Defense Contractor") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Cat Advisor"
    power = 2
    toughness = 4
    oracleText = "At the beginning of your upkeep, put a shield counter on target creature an opponent controls.\n" +
        "Whenever you put one or more counters on a creature you don't control, tap that creature and goad " +
        "it. It gains trample until your next turn. (Until your next turn, that creature attacks each " +
        "combat if able and attacks a player other than you if able.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.AddCounters(CounterType.SHIELD, 1, t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youDontControl()).getsCounters(by = Player.You)
        effect = Effects.Tap(EffectTarget.TriggeringEntity) then
            Effects.Goad(EffectTarget.TriggeringEntity) then
            Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.TriggeringEntity, Duration.UntilYourNextTurn)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Katerina Ladon"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/12e71d52-5c75-4798-9fe7-8a34a2bf0c9a.jpg?1783923381"
        ruling("2022-04-29", "“Shield” is not an ability that creatures have and shield counters are not keyword counters. If a creature with a shield counter loses its abilities, the shield counter will still protect it as normal.")
        ruling("2022-04-29", "Shield counters don't prevent players from sacrificing creatures.")
        ruling("2022-04-29", "If a permanent that would be dealt damage has more than one shield counter on it, that damage is prevented and only one shield counter is removed.")
        ruling("2022-04-29", "Removing a shield counter in this way isn't the same as regenerating a creature.")
        ruling("2022-04-29", "A creature with a shield counter on it may still be destroyed by state-based actions if it has damage marked on it equal to its toughness or has been dealt unpreventable damage by a source with deathtouch.")
        ruling("2022-04-29", "If a permanent with a shield counter is dealt unpreventable damage, that damage will be dealt and a shield counter will still be removed.")
    }
}
