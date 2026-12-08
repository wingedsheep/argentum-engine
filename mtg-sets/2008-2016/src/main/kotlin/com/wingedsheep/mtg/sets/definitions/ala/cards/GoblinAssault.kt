package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Goblin Assault
 * {2}{R}
 * Enchantment
 * At the beginning of your upkeep, create a 1/1 red Goblin creature token with haste.
 * Goblin creatures attack each combat if able.
 */
val GoblinAssault = card("Goblin Assault") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, create a 1/1 red Goblin creature token with haste.\n" +
        "Goblin creatures attack each combat if able."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Goblin"),
            keywords = setOf(Keyword.HASTE),
            imageUri = "https://cards.scryfall.io/normal/front/2/b/2b2b01b8-3dcb-4eab-9402-0db343543c38.jpg?1783942525",
        )
    }

    // All Goblin creatures, regardless of controller.
    staticAbility {
        ability = MustAttack(GroupFilter.allCreaturesWithSubtype("Goblin"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Jaime Jones"
        flavorText = "A goblin raid is a delicate gambit—a blend of stealth, precision, and screaming death."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d039402e-2c74-4bea-b360-b93979b52698.jpg?1783942561"
    }
}
