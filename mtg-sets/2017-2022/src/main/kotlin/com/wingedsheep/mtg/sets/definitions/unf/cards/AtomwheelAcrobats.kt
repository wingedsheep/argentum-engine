package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AtomwheelAcrobats = card("Atomwheel Acrobats") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Performer"
    power = 3
    toughness = 2
    oracleText = "Whenever you roll a 1 or 2, put that many +1/+1 counters on this creature.\n" +
        "{2}{G}: Roll a six-sided die."

    triggeredAbility {
        trigger = Triggers.you.rollsDie(minimumResult = 1, maximumResult = 2)
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggerDieResult(), EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        effect = Effects.RollDice()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "Tomek Larek"
        flavorText = "\"If the acrobatic show doesn't wow the audience, we have no one to blame but our elves.\"\n—Myra the Magnificent"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d13cc109-0f43-4957-a4a8-6313b851edae.jpg?1783920559"
        ruling("2022-10-07", "The die roll caused by the activated ability has no inherent effect: you just roll a six-sided die, but any ability that triggers whenever you roll a die will trigger. Abilities that trigger whenever you roll a specific result, such as Atomwheel Acrobats' first ability, may also trigger. ")
    }
}
