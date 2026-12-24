package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ScaleCounterPlacement
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShangChiMartialMentor = card("Shang-Chi, Martial Mentor") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Warrior Hero"
    power = 4
    toughness = 4
    oracleText = "If one or more +1/+1 counters would be put on a creature you control, twice that many +1/+1 " +
        "counters are put on that creature instead.\n" +
        "Power-up — {5}{G}{G}: Put three +1/+1 counters on Shang-Chi. (Activate each power-up ability only " +
        "once. Reduce the cost by his mana cost if he entered this turn.)"

    replacementEffect(ScaleCounterPlacement())

    activatedAbility {
        cost = Costs.Mana("{5}{G}{G}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, EffectTarget.Self)
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "732"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fbc4bf7b-cd8e-4a85-9485-c190f8f8f7fb.jpg?1783903036"
    }
}
