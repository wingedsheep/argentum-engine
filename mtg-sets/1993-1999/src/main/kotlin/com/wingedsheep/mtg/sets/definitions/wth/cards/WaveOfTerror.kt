package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WaveOfTerror = card("Wave of Terror") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "At the beginning of your draw step, destroy each creature with mana value equal to the number of " +
        "age counters on this enchantment. They can't be regenerated."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.DRAW)
        effect = Effects.DestroyAll(
            GameObjectFilter.Creature.manaValueEqualsDynamic(DynamicAmounts.countersOnSelf(CounterType.AGE)),
            noRegenerate = true
        )
        description = "At the beginning of your draw step, destroy each creature with mana value equal to the number of age counters on this enchantment. They can't be regenerated."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Adrian Smith"
        flavorText = "The sea of fear has endless depths."
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d40ab3e7-9abb-4acc-9932-de03b533722f.jpg?1783946730"
        ruling("2008-04-01", "This destroys creatures with mana value exactly equal to the appropriate number, not equal to or less than that number.")
        ruling("2008-04-01", "If you don't pay the cumulative upkeep, you'll sacrifice Wave of Terror before your draw step begins. It won't destroy any creatures that turn.")
        ruling("2005-06-01", "Will not generally kill zero cost creatures because the age counters go on before the ability triggers. If would be possible if something like Power Conduit were removing counters.")
    }
}
