package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ThreadsOfDisloyalty = card("Threads of Disloyalty") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature with mana value 2 or less\n" +
        "You control enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature.manaValueAtMost(2))

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Anthony S. Waters"
        flavorText = "\"Over time, Konda grew ever more suspicious, fearing even his most loyal allies were being manipulated by unseen hands.\"\n—*The History of Kamigawa*"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/999440a5-9659-4218-8594-1950f1155975.jpg?1783944204"
        ruling("2005-02-01", "Creatures on the battlefield treat {X} in their mana cost as 0 for the purposes of calculating mana values.")
        ruling("2005-02-01", "Tokens usually have a mana value of 0.")
        ruling("2005-02-01", "Threads of Disloyalty can't target a creature with mana value 3 or greater. If it somehow enchants a creature with mana value 3 or greater, Threads of Disloyalty is put into the graveyard the next time state-based actions are checked.")
    }
}
