package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OrderOfSacredDusk = card("Order of Sacred Dusk") {
    manaCost = "{6}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Vampire Knight"
    power = 5
    toughness = 5
    oracleText = "Convoke (Your creatures can help cast this spell. Each creature you tap while casting this spell " +
        "pays for {1} or one mana of that creature's color.)\n" +
        "Flying, lifelink, haste\n" +
        "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of " +
        "turn.)\n" +
        "Other Vampires you control have exalted."

    keywords(Keyword.CONVOKE, Keyword.FLYING, Keyword.LIFELINK, Keyword.HASTE, Keyword.EXALTED)

    staticAbility {
        ability = GrantKeyword(Keyword.EXALTED, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Vampire"), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Bartek Fedyczak"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/134fe0d8-4326-43f3-ba0c-95589079164e.jpg?1783913916"
        ruling("2023-11-10", "A creature attacks alone if it's the only creature declared as an attacker during the declare attackers step (including creatures controlled by your teammates, if applicable). For example, exalted won't trigger if you attack with multiple creatures and all but one of them are removed from combat.")
        ruling("2024-01-12", "Because convoke isn't an alternative cost, it can be used in conjunction with alternative costs.")
        ruling("2024-01-12", "Tapping a multicolored creature using convoke will pay for {1} or one mana of your choice of any of that creature's colors.")
        ruling("2024-01-12", "Tapping an untapped creature that's attacking or blocking to convoke a spell won't cause that creature to stop attacking or blocking.")
        ruling("2024-01-12", "When calculating a spell's total cost, include any alternative costs, additional costs, or anything else that increases or reduces the cost to cast the spell. Convoke applies after the total cost is calculated. Convoke doesn't change a spell's mana cost or mana value.")
        ruling("2024-01-12", "You can tap any untapped creature you control to convoke a spell, even one you haven't controlled continuously since the beginning of your most recent turn.")
        ruling("2024-01-12", "If a creature you control has a mana ability with {T} in the cost, activating that ability while casting a spell with convoke will result in the creature being tapped before you pay the spell's costs. You won't be able to tap it again for convoke. Similarly, if you sacrifice a creature to activate a mana ability while casting a spell with convoke, that creature won't be on the battlefield when you pay the spell's costs, so you won't be able to tap it for convoke.")
    }
}
