package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val RoothaMasteringTheMoment = card("Rootha, Mastering the Moment") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Orc Sorcerer"
    power = 3
    toughness = 4
    oracleText = "At the beginning of combat on your turn, if you've cast an instant or sorcery spell this turn, " +
        "create an X/X blue and red Elemental creature token with flying and haste, where X is the " +
        "greatest mana value among instant and sorcery spells you've cast this turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.InstantOrSorcery)
        effect = Effects.CreateDynamicToken(
            dynamicPower = DynamicAmounts.greatestManaValueOfSpellsCastThisTurn(filter = GameObjectFilter.InstantOrSorcery),
            dynamicToughness = DynamicAmounts.greatestManaValueOfSpellsCastThisTurn(filter = GameObjectFilter.InstantOrSorcery),
            colors = setOf(Color.BLUE, Color.RED),
            creatureTypes = setOf("Elemental"),
            keywords = setOf(Keyword.FLYING, Keyword.HASTE)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Lie Setiawan"
        flavorText = "\"The great thrill of perfection is that we'll always be chasing it.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5b3dbb2-c090-4118-9e47-56c16202572c.jpg?1783903866"
        ruling("2026-03-20", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
        ruling("2026-03-20", "Rootha's ability will check as your beginning of combat step starts to see if you've cast an instant or sorcery spell this turn. If you haven't, the ability won't trigger at all. It's not possible to cast an instant or sorcery spell during your beginning of combat step in time to have the ability trigger.")
        ruling("2026-03-20", "For spells you cast with {X} in their mana costs, use the value chosen for X to determine the spell's mana value.")
    }
}
