package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantReplacementEffect
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TheGirlInTheFireplace = card("The Girl in the Fireplace") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Create a 1/1 white Human Noble creature token with vanishing 3 and \"Prevent all damage that " +
        "would be dealt to this token.\"\n" +
        "II — Create a 2/2 white Horse creature token with \"Doctors you control have horsemanship.\" (They " +
        "can't be blocked except by creatures with horsemanship.)\n" +
        "III — Whenever a creature you control deals combat damage to a player this turn, time travel."

    sagaChapter(1) {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, colors = setOf(Color.WHITE),
            creatureTypes = setOf("Human", "Noble"),
            keywords = setOf(Keyword.VANISHING),
            numericKeywords = listOf(KeywordAbility.Numeric(Keyword.VANISHING, 3)),
            initialCounters = mapOf(CounterType.TIME to 3),
            staticAbilities = listOf(GrantReplacementEffect(
                PreventDamage(appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self)),
                GroupFilter.source()
            )),
            imageUri = "https://cards.scryfall.io/normal/front/1/2/1207efdc-c416-4918-80d9-8b18905eaa90.jpg?1783914707"
        )
    }

    sagaChapter(2) {
        effect = Effects.CreateToken(
            power = 2, toughness = 2, colors = setOf(Color.WHITE),
            creatureTypes = setOf("Horse"),
            staticAbilities = listOf(GrantKeyword(
                Keyword.HORSEMANSHIP, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Doctor"))
            )),
            imageUri = "https://cards.scryfall.io/normal/front/d/e/dea25527-2c98-4c6b-ac1c-cabf69fda851.jpg?1783914711"
        )
    }

    sagaChapter(3) {
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer),
            effect = Effects.TimeTravel()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Torgeir Fjereide"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e3a5da4-0d8e-4db1-b827-ddfeb5ce0f1d.jpg?1783914679"
        ruling("2023-10-13", "To time travel, look at each permanent you control with a time counter on it and each suspended card you own in exile with a time counter on it. For each of them, you choose whether you want to put a time counter on that card or permanent, remove a time counter from it, or do neither. Then those changes all happen simultaneously.")
        ruling("2023-10-13", "Time counters are usually found on cards with suspend and vanishing, but may be found on other cards as well. Notably, Sagas use lore counters to track their progress, not time counters. You can't move a Saga's chapters forward and backward this way.")
    }
}
