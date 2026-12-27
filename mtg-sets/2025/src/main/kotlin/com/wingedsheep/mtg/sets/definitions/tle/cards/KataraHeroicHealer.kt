package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KataraHeroicHealer = card("Katara, Heroic Healer") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Warrior Ally"
    power = 2
    toughness = 3
    oracleText = "Lifelink (Damage dealt by this creature also causes you to gain that much life.)\n" +
        "When Katara enters, put a +1/+1 counter on each other creature you control."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl().notSourceItself()),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "215"
        artist = "Pauline Voss"
        flavorText = "\"Calm down. It's going to be okay.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc2ec498-54eb-41a7-bdf2-8772430e177f.jpg?1783904786"
    }
}
