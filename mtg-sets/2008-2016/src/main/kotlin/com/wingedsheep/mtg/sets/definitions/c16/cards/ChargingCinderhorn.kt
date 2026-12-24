package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChargingCinderhorn = card("Charging Cinderhorn") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Ox"
    power = 4
    toughness = 2
    oracleText = "Haste\n" +
        "At the beginning of each player's end step, if no creatures attacked this turn, put a fury " +
        "counter on this creature. Then this creature deals damage equal to the number of fury counters on " +
        "it to that player."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.Not(Conditions.CreaturesAttackedThisTurn(1))
        effect = Effects.AddCounters(CounterType.FURY, 1, EffectTarget.Self) then
            Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.FURY), EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Lius Lasahido"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc0b61f2-4bb7-4dfa-907c-71787930d58f.jpg?1783937089"
        ruling("2016-11-08", "If a player loses the game during that player’s own turn, the turn continues to completion. If no creatures attacked, Charging Cinderhorn will get a fury counter even though it won’t deal damage to any player.")
        ruling("2016-11-08", "Charging Cinderhorn’s triggered ability doesn’t trigger at all if a creature attacked this turn. It won’t get a fury counter or deal damage.")
        ruling("2016-11-08", "If Charging Cinderhorn leaves the battlefield in response to its triggered ability, it won’t get a new fury counter, but it will deal damage equal to the number of fury counters it had before leaving the battlefield.")
        ruling("2016-11-08", "Charging Cinderhorn’s triggered ability triggers at the beginning of each player’s end step if no creatures attacked, including yours, and even if it wasn’t on the battlefield during combat.")
    }
}
