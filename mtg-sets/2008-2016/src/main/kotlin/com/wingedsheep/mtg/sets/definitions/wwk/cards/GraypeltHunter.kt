package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Graypelt Hunter
 * {3}{G}
 * Creature — Human Warrior Ally
 * 2/2
 * Trample
 * Whenever this creature or another Ally you control enters, you may put a +1/+1 counter on this creature.
 *
 * "This creature or another Ally you control" is exactly "an Ally you control" — the source is itself
 * an Ally — so the trigger is an Ally-filtered enters event, which also fires on this creature's own
 * arrival.
 */
val GraypeltHunter = card("Graypelt Hunter") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Warrior Ally"
    power = 2
    toughness = 2
    oracleText = "Trample\n" +
        "Whenever this creature or another Ally you control enters, you may put a +1/+1 counter on this creature."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Svetlin Velinov"
        flavorText = "He'll cleave wood and bone alike to carve a path for his allies."
        imageUri = "https://cards.scryfall.io/normal/front/e/d/ed04a5a7-f7d0-4dd8-9c23-6a767814316a.jpg"
    }
}
