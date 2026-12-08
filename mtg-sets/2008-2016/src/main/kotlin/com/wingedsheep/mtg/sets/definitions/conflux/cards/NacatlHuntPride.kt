package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Nacatl Hunt-Pride
 * {5}{W}
 * Creature — Cat Warrior
 * 5/4
 * Vigilance
 * {R}, {T}: Target creature can't block this turn.
 * {G}, {T}: Target creature blocks this turn if able.
 */
val NacatlHuntPride = card("Nacatl Hunt-Pride") {
    manaCost = "{5}{W}"
    colorIdentity = "WRG"
    typeLine = "Creature — Cat Warrior"
    oracleText = "Vigilance\n{R}, {T}: Target creature can't block this turn.\n{G}, {T}: Target creature blocks this turn if able."
    power = 5
    toughness = 4

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.CantBlock(creature)
        description = "Target creature can't block this turn."
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.MarkMustBlockThisTurn(creature)
        description = "Target creature blocks this turn if able."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "13"
        artist = "Steve Prescott"
        flavorText = "\"We must hunt and kill the dragon before it can return to raze our ancient city.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49096592-5bd8-4db7-b38b-dcb5dea8c088.jpg"
    }
}
