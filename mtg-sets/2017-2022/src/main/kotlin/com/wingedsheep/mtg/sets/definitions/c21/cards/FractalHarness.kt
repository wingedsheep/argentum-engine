package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FractalHarness = card("Fractal Harness") {
    manaCost = "{X}{2}{G}"
    colorIdentity = "G"
    typeLine = "Artifact — Equipment"
    oracleText = "When this Equipment enters, create a 0/0 green and blue Fractal creature token. Put X +1/+1 " +
        "counters on it and attach this Equipment to it.\n" +
        "Whenever equipped creature attacks, double the number of +1/+1 counters on it.\n" +
        "Equip {2}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 0,
            toughness = 0,
            colors = setOf(Color.GREEN, Color.BLUE),
            creatureTypes = setOf("Fractal"),
            imageUri = "https://cards.scryfall.io/normal/front/9/1/910f48ab-b04e-4874-b31d-a86a7bc5af14.jpg?1783927192",
        ) then Effects.AddCountersToCollection(
            CollectionSlot.CreatedTokens,
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.castX(),
        ) then Effects.AttachEquipment(CollectionSlot.CreatedTokens.asTarget)
    }

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Effects.DoubleCounters(CounterType.PLUS_ONE_PLUS_ONE, EffectTarget.TriggeringEntity)
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7fdad91-fa92-42b6-ad44-f4a3819212f2.jpg?1783927590"
        ruling("2021-04-16", "If you put Fractal Harness onto the battlefield without casting it, or if you choose 0 as the value of X, the token you create will be 0/0. Unless something else is raising its toughness, that token will enter the battlefield and die before you could take any actions.")
        ruling("2021-04-16", "To double the number of +1/+1 counters on a permanent, put a number of +1/+1 counters on it equal to the number it already has. Other cards that interact with putting counters on it will interact with this effect accordingly.")
    }
}
