package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hada Freeblade
 * {W}
 * Creature — Human Soldier Ally
 * 0/1
 * Whenever this creature or another Ally you control enters, you may put a +1/+1 counter on this creature.
 *
 * "This creature or another Ally you control" is exactly "an Ally you control" — the source is itself
 * an Ally — so the trigger is an Ally-filtered enters event, which also fires on this creature's own
 * arrival.
 */
val HadaFreeblade = card("Hada Freeblade") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier Ally"
    power = 0
    toughness = 1
    oracleText = "Whenever this creature or another Ally you control enters, you may put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Cyril Van Der Haegen"
        flavorText = "\"I toiled in Kazuul's mines when I was eight. I think I'm tough enough for a little hiking.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22700453-e1aa-43d1-9b51-cda8a37fc00d.jpg"
    }
}
