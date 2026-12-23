package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TidalControl = card("Tidal Control") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {2} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Pay 2 life or {2}: Counter target red or green spell. Any player may activate this ability."

    cumulativeUpkeep(ManaCost.parse("{2}"))

    for (payment in listOf(Costs.PayLife(2), Costs.Mana("{2}"))) {
        activatedAbility {
            cost = payment
            target(TargetFilter.SpellOnStack.withAnyColor(Color.RED, Color.GREEN))
            effect = Effects.CounterSpell()
            restrictions = listOf(ActivationRestriction.AnyPlayerMay)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb9a7b7d-3d37-4bb6-ab48-1fec2bfb4fdc.jpg?1783947189"
    }
}
