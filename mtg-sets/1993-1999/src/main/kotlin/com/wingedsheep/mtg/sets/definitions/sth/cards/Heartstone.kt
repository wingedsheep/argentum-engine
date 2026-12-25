package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Heartstone = card("Heartstone") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Activated abilities of creatures cost {1} less to activate. This effect can't reduce the mana in " +
        "that cost to less than one mana."

    staticAbility {
        ability = ReduceActivatedAbilityCost(GroupFilter.AllCreatures, DynamicAmounts.fixed(1), manaFloor = 1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "John Matson"
        flavorText = "\"Finding a true heartstone is even harder than finding a true heart.\"\n—Hanna"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0ed17325-6d2f-404e-b13f-d2d419d522b7.jpg?1783946540"
        ruling("2016-06-08", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
        ruling("2006-07-15", "Can’t reduce Snow mana costs.")
        ruling("2004-10-04", "The cost reduction can be applied to additional costs.")
        ruling("2004-10-04", "It will not add a {1} to abilities with no generic mana in their activation cost.")
        ruling("2004-10-04", "It will never reduce any colored mana portion of an activation cost.")
    }
}
