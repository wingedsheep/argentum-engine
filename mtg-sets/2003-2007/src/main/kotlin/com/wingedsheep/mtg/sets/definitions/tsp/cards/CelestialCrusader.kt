package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Celestial Crusader — Time Spiral #7
 * {2}{W}{W} · Creature — Spirit · 2/2 · Uncommon
 *
 * Flash
 * Split second
 * Flying
 * Other white creatures get +1/+1.
 *
 * The anthem covers every white creature on the battlefield, opponents' included, and reads
 * projected colour.
 */
val CelestialCrusader = card("Celestial Crusader") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "Split second (As long as this spell is on the stack, players can't cast spells or activate " +
        "abilities that aren't mana abilities.)\n" +
        "Flying\n" +
        "Other white creatures get +1/+1."

    keywords(Keyword.FLASH, Keyword.SPLIT_SECOND, Keyword.FLYING)

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(GameObjectFilter.Creature.withColor(Color.WHITE), excludeSelf = true)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f5624d6-2c27-4c7a-8001-73edb2512ffb.jpg?1783943257"
        ruling(
            "2021-03-19",
            "Because damage remains marked on a creature until the damage is removed as the turn ends, " +
                "nonlethal damage dealt to a white creature may become lethal if Celestial Crusader leaves " +
                "the battlefield during that turn."
        )
        ruling(
            "2021-03-19",
            "Players still get priority while a card with split second is on the stack; their options are " +
                "just limited to mana abilities and certain special actions."
        )
        ruling(
            "2021-03-19",
            "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the " +
                "Void. If one does, its controller puts it on the stack and chooses targets for it, if any. " +
                "Those abilities will resolve as normal."
        )
        ruling(
            "2021-03-19",
            "Casting a spell with split second won't affect spells and abilities that are already on the stack."
        )
    }
}
