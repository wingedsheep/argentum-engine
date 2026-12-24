package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CrypticTrilobite = card("Cryptic Trilobite") {
    manaCost = "{X}{X}"
    colorIdentity = ""
    typeLine = "Creature — Trilobite"
    power = 0
    toughness = 0
    oracleText = "This creature enters with X +1/+1 counters on it.\n" +
        "Remove a +1/+1 counter from this creature: Add {C}{C}. Spend this mana only to activate abilities.\n" +
        "{1}, {T}: Put a +1/+1 counter on this creature."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castX()))

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
        effect = Effects.AddColorlessMana(2, ManaRestriction.AbilityActivationOnly)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Leesha Hannigan"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a73c630c-c98d-4f8a-9e6a-2576d5fec4ee.jpg?1783931224"
        ruling("2020-04-17", "You can spend the two colorless mana produced by Cryptic Trilobite on two different activated abilities.")
        ruling("2020-04-17", "A mana cost of {X}{X} means that you pay twice X. If you want X to be 3, you pay {6} to cast Cryptic Trilobite.")
        ruling("2020-04-17", "Activated abilities contain a colon, such as Cryptic Trilobite’s activated mana ability and its last activated ability. They’re generally written “[Cost]: [Effect].” Some keyword abilities are activated abilities (such as cycling) and will have colons in their reminder text.")
    }
}
