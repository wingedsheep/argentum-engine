package com.wingedsheep.mtg.sets.definitions.yotj.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PearlCollector = card("Pearl Collector") {
    manaCost = "{2}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Human Warlock"
    power = 3
    toughness = 3
    oracleText = "Deathtouch, Lifelink\n" +
        "At the beginning of your second main phase, if you gained 4 or more life this turn, conjure a " +
        "card named Mox Pearl into your hand. This ability triggers only once.\n" +
        "{2}{W}: Another target creature perpetually gains lifelink."

    keywords(Keyword.DEATHTOUCH, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.POSTCOMBAT_MAIN)
        triggersOnce = true
        interveningIf = Conditions.YouGainedLifeThisTurnAtLeast(4)
        effect = Effects.Conjure("Mox Pearl")
    }

    activatedAbility {
        cost = Costs.Mana("{2}{W}")
        val t = target(TargetFilter.OtherCreature)
        effect = Effects.GrantKeywordPerpetually(Keyword.LIFELINK, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Andreas Zafiratos"
        flavorText = "\"Duplicity dominates the naive.\"\n—Amulet inscription"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c394092a-aa15-4d29-88fd-c7e99a2b8a75.jpg?1793878068"
    }
}
