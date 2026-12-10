package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Barrenton Medic — Shadowmoor #4
 * {4}{W} · Creature — Kithkin Cleric · 0/4
 *
 * {T}: Prevent the next 1 damage that would be dealt to any target this turn.
 * Put a -1/-1 counter on this creature: Untap this creature.
 *
 * The Samite Healer shield ([Effects.PreventNextDamage], as on Alabaster Wall) plus Devoted Druid's
 * untap, whose -1/-1 counter is an activation cost ([Costs.PutCounterOnSelf]): each untap costs a
 * point of toughness up front, so the Medic can shield four times in a turn before the fourth counter
 * kills it.
 */
val BarrentonMedic = card("Barrenton Medic") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Cleric"
    power = 0
    toughness = 4
    oracleText = "{T}: Prevent the next 1 damage that would be dealt to any target this turn.\n" +
        "Put a -1/-1 counter on this creature: Untap this creature."

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(1, t)
        description = "{T}: Prevent the next 1 damage that would be dealt to any target this turn."
    }

    activatedAbility {
        cost = Costs.PutCounterOnSelf(CounterType.MINUS_ONE_MINUS_ONE)
        effect = Effects.Untap(EffectTarget.Self)
        description = "Put a -1/-1 counter on this creature: Untap this creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "4"
        artist = "Trevor Hairsine"
        flavorText = "His dreams are filled with noxious powders and clinking vials."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/8888e0aa-3682-4800-9c50-fff5d5c9547d.jpg?1783942770"
    }
}
