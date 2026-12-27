package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TenWizardsMountain = card("Ten Wizards Mountain") {
    colorIdentity = ""
    typeLine = "Plane — Shenmeng"
    oracleText = "Whenever you roll the planar die, put a +1/+1 counter on up to one target creature.\nWhenever chaos ensues, creatures you control gain flying until end of turn."

    triggeredAbility {
        trigger = VariantTriggers.planarDieRolled()
        val creature = target(TargetFilter.Creature, optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Patterns.Group.grantKeywordToAll(Keyword.FLYING, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66"
        artist = "Iris Compiet"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2603e7a-1b1b-4f71-81d9-7e84c766312d.jpg?1783917263"
    }
}
