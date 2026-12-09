package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.UntapFilteredDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Murkfiend Liege
 * {2}{G/U}{G/U}{G/U}
 * Creature — Horror
 * 4/4
 * Other green creatures you control get +1/+1.
 * Other blue creatures you control get +1/+1.
 * Untap all green and/or blue creatures you control during each other player's untap step.
 *
 * The untap clause is Prophet of Kruphix's [UntapFilteredDuringOtherUntapSteps] restricted to
 * green-or-blue creatures.
 */
val MurkfiendLiege = card("Murkfiend Liege") {
    manaCost = "{2}{G/U}{G/U}{G/U}"
    colorIdentity = "GU"
    typeLine = "Creature — Horror"
    power = 4
    toughness = 4
    oracleText = "Other green creatures you control get +1/+1.\n" +
        "Other blue creatures you control get +1/+1.\n" +
        "Untap all green and/or blue creatures you control during each other player's untap step."

    // Other green creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.GREEN).youControl(),
                excludeSelf = true
            )
        )
    }

    // Other blue creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.BLUE).youControl(),
                excludeSelf = true
            )
        )
    }

    // Untap all green and/or blue creatures you control during each other player's untap step.
    staticAbility {
        ability = UntapFilteredDuringOtherUntapSteps(
            filter = GameObjectFilter.Creature.withAnyColor(Color.GREEN, Color.BLUE)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "156"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d8250af-696f-4e28-86ba-29e316d01e56.jpg?1783942660"
        ruling("2008-08-01", "The abilities are separate and cumulative. If another creature you control is both of the listed colors, it will get a total of +2/+2.")
        ruling("2008-08-01", "All your green and/or blue creatures untap during each other player's untap step. You have no choice about what untaps. Those creatures untap at the same time as the active player's permanents.")
        ruling("2008-08-01", "During each other player's untap step, effects that would otherwise cause your green and/or blue creatures to stay tapped don't apply because they only apply during *your* untap step. For example, if you control Nettle Sentinel (a green creature that says \"Nettle Sentinel doesn't untap during your untap step\"), you untap it during each other player's untap step.")
        ruling("2008-08-01", "Multiple Murkfiend Lieges are redundant when it comes to the untap effect. You can't untap your permanents more than once in a single untap step.")
    }
}
