package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mentor
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val FelisaFangOfSilverquill = card("Felisa, Fang of Silverquill") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Vampire Wizard"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "Mentor (Whenever this creature attacks, put a +1/+1 counter on target attacking creature with " +
        "lesser power.)\n" +
        "Whenever a nontoken creature you control dies, if it had counters on it, create X tapped 2/1 " +
        "white and black Inkling creature tokens with flying, where X is the number of counters it had on it."

    keywords(Keyword.FLYING)
    mentor()

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().youControl()).dies()
        interveningIf = Conditions.TriggeringEntityHadCounters
        effect = Effects.CreateToken(
            power = 2,
            toughness = 1,
            colors = setOf(Color.WHITE, Color.BLACK),
            creatureTypes = setOf("Inkling"),
            keywords = setOf(Keyword.FLYING),
            tapped = true,
            count = DynamicAmounts.lastKnownCounterCount(),
            imageUri = "https://cards.scryfall.io/normal/front/c/9/c9deae5c-80d4-4701-b425-91853b7ee03b.jpg?1783927192",
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Sara Winters"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b73d2f5a-028d-4d5f-9b52-9328872bbf5e.jpg?1783927615"
        ruling("2021-04-16", "If the creature with mentor leaves the battlefield with mentor on the stack, use its power as that creature last existed on the battlefield to determine whether the target creature has less power.")
        ruling("2021-04-16", "If the target creature's power is no longer less than the attacking creature's power as the ability resolves, mentor doesn't add a +1/+1 counter. For example, if two 3/3 creatures with mentor attack and both mentor triggers target the same 2/2 creature, the first to resolve puts a +1/+1 counter on it and the second does nothing.")
        ruling("2021-04-16", "Mentor compares the power of the creature with mentor with that of the target creature at two different times: once as the triggered ability is put onto the stack, and once as the triggered ability resolves. If you wish to raise a creature's power so its mentor ability can target a bigger creature, the last chance you have to do so is during the beginning of combat step.")
        ruling("2021-04-16", "The last ability counts the number of all kinds of counters, not just +1/+1 counters.")
    }
}
