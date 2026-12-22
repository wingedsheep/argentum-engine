package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AttackTax
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ElephantGrass = card("Elephant Grass") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Black creatures can't attack you.\n" +
        "Nonblack creatures can't attack you unless their controller pays {2} for each creature they " +
        "control that's attacking you."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    staticAbility {
        ability = CantAttackYou(GroupFilter(GameObjectFilter.Creature.withColor(Color.BLACK)))
    }

    staticAbility {
        // Black creatures are already prohibited from attacking this player.
        ability = AttackTax(amountPerAttacker = DynamicAmounts.fixed(2))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "104"
        artist = "Tony Roberts"
        flavorText = "\"How have I angered nature that she would imprison me in a labyrinth of grass?\"\n—Kasib ibn Naji, Letters"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4c1f5a7-0d28-43ab-9b66-937e963f42cd.jpg?1783946983"
        ruling("2014-02-01", "Unless some effect explicitly says otherwise, a creature that can’t attack you can still attack a planeswalker you control.")
    }
}
