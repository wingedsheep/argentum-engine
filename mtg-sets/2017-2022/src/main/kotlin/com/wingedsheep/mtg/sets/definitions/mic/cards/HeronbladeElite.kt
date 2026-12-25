package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val HeronbladeElite = card("Heronblade Elite") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Warrior"
    power = 1
    toughness = 1
    oracleText = "Vigilance\n" +
        "Whenever another Human you control enters, put a +1/+1 counter on this creature.\n" +
        "{T}: Add X mana of any one color, where X is this creature's power."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.withSubtype("Human").youControl()).enters()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice(ManaColorSet.AnyColor, DynamicAmounts.sourcePower())
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Yigit Koroglu"
        flavorText = "\"When angels fall, humans must rise.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36938a8e-8da0-4f27-86c3-6032aa7642b5.jpg?1783925374"
        ruling("2021-09-24", "Heronblade Elite's last ability is a mana ability. It doesn't use the stack and can't be responded to. If Heronblade Elite's power is 0 or less at the time the ability resolves, no mana is added.")
    }
}
