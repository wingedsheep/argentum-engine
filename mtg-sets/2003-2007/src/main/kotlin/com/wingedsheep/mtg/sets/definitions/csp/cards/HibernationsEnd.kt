package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val HibernationsEnd = card("Hibernation's End") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Whenever you pay this enchantment's cumulative upkeep, you may search your library for a creature " +
        "card with mana value equal to the number of age counters on this enchantment, put it onto the " +
        "battlefield, then shuffle."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    triggeredAbility {
        trigger = Triggers.self.keywordCostPaid(Keyword.CUMULATIVE_UPKEEP, by = Player.You)
        effect = Effects.May(
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Creature.manaValueEqualsDynamic(DynamicAmounts.countersOnSelf(CounterType.AGE)),
                destination = SearchDestination.BATTLEFIELD
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/093ab03a-99e3-4596-a19a-033845f77a93.jpg?1783943329"
        ruling("2006-07-15", "The mana value of the creature you find must be exactly equal to the number of age counters on Hibernation's End.")
    }
}
