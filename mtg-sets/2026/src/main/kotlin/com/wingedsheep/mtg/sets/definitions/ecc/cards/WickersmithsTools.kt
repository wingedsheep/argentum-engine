package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WickersmithsTools = card("Wickersmith's Tools") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever one or more -1/-1 counters are put on a creature, put a charge counter on this artifact.\n" +
        "{T}: Add one mana of any color.\n" +
        "{5}, {T}, Sacrifice this artifact: Create X tapped 2/2 colorless Scarecrow artifact creature " +
        "tokens, where X is the number of charge counters on this artifact."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).getsCounters(CounterType.MINUS_ONE_MINUS_ONE)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = DynamicAmounts.lastKnownSourceCounters(CounterType.CHARGE),
            creatureTypes = setOf("Scarecrow"),
            artifactToken = true, tapped = true,
            imageUri = "https://cards.scryfall.io/normal/front/9/a/9ae02771-2917-4d6e-9608-1a592389439a.jpg?1783904329"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/3758af07-68ed-42da-8a13-ec321e7cd06e.jpg?1783904601"
        ruling("2025-11-17", "The value of X is calculated only once, as Wickersmith's Tools's last ability resolves.")
    }
}
