package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Confound = card("Confound") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell that targets a creature.\n" +
        "Draw a card."

    spell {
        target(TargetFilter(GameObjectFilter.Any.targetsMatching(GameObjectFilter.Creature), zone = Zone.STACK))
        effect = Effects.CounterSpell() then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "22"
        artist = "Doug Chaffee"
        flavorText = "\"Did I know Szat would betray us?\" Urza asked quizzically. \"I was counting on it.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f3b7d39-ce98-48e2-b2bf-0d55b4d3102b.jpg?1783945626"
        ruling("2004-10-04", "Confound doesn’t resolve if the targeted spell has been countered or does not still target one or more permanents that are still creatures and are still on the battlefield. Confound is different from other such spells in that it actually specifies that the spell must target a creature, not just be able to target a creature or that the spell has a certain number of targets.")
    }
}
