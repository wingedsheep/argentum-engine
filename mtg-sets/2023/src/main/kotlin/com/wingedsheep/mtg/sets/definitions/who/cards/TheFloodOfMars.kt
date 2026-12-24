package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheFloodOfMars = card("The Flood of Mars") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Alien Zombie Horror"
    power = 3
    toughness = 3
    oracleText = "Islandwalk (This creature can't be blocked as long as defending player controls an Island.)\n" +
        "Water Always Wins — Whenever this creature attacks, put a flood counter on another target " +
        "creature or land. If it's a creature, it becomes a copy of this creature. If it's a land, it " +
        "becomes an Island in addition to its other types."

    keywords(Keyword.ISLANDWALK)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter(GameObjectFilter.Creature or GameObjectFilter.Land).other())
        effect = Effects.AddCounters(CounterType.FLOOD, 1, t) then
            Effects.If(
                Conditions.TargetMatchesFilter(GameObjectFilter.Creature, t),
                Effects.EachPermanentBecomesCopyOfTarget(
                    EffectTarget.Self, GroupFilter(GameObjectFilter.Creature.withStatePredicate(StatePredicate.IsEntity(t)))
                )
            ) then
            Effects.If(
                Conditions.TargetMatchesFilter(GameObjectFilter.Land, t),
                Effects.AddSubtype("Island", t, Duration.Permanent)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Andrey Kuzinskiy"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c3474c4-9466-46fc-8327-50950d75e79f.jpg?1783914667"
        ruling("2023-10-13", "If the target is both a creature and a land as the triggered ability resolves, it will become a copy of The Flood of Mars. Excepting some very unusual cases, that copy won't be a land, so it won't also become an Island.")
    }
}
