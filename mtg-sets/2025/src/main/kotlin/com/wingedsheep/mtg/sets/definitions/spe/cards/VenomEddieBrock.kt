package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VenomEddieBrock = card("Venom, Eddie Brock") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Symbiote Villain"
    power = 6
    toughness = 4
    oracleText = "Menace (This creature can't be blocked except by two or more creatures.)\n" +
        "Whenever another creature dies, put a +1/+1 counter on Venom. If that creature was a Villain, draw a card."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.If(Conditions.TriggeringEntityWas(GameObjectFilter.Creature.withSubtype("Villain")), Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "12"
        artist = "Simon Dominic"
        flavorText = "Eddie Brock's prayers for vengeance were answered by a darkness from another world."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eab647ce-fe86-450d-b5e8-ebcda631f6a1.jpg?1783905371"
    }
}
