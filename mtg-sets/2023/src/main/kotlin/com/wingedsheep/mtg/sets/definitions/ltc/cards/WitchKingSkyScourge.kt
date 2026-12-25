package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WitchKingSkyScourge = card("Witch-king, Sky Scourge") {
    manaCost = "{5}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Wraith Noble"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever you attack with one or more Wraiths, exile the top X cards of your library, where X is " +
        "their total power. You may play those cards this turn.\n" +
        "Undying (When this creature dies, if it had no +1/+1 counters on it, return it to the battlefield " +
        "under its owner's control with a +1/+1 counter on it.)"

    keywords(Keyword.FLYING, Keyword.UNDYING)

    triggeredAbility {
        trigger = Triggers.you.attacks(GameObjectFilter.Creature.withSubtype("Wraith"))
        effect = Patterns.Exile.impulse(
            DynamicAmounts.triggeringAttackersTotalPower()
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "511"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cd26961-ed53-417c-8a1e-2641d5f05640.jpg?1783914189"
        ruling("2023-11-03", "Use the power of the Wraiths as the triggered ability resolves to determine the value of X. If one or more of those Wraiths are no longer on the battlefield at that time, use their power from when they were last on the battlefield.")
    }
}
