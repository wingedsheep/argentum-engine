package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HulkbusterArmor = card("Hulkbuster Armor") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Equipped creature has base power and toughness 9/9 and has flying.\n" +
        "Equip Hero {3}\n" +
        "Equip {6}"

    staticAbility {
        ability = SetBasePowerToughnessStatic(9, 9, filter = Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, Filters.EquippedCreature)
    }

    equipAbility("{3}", quality = "Hero", targetFilter = TargetFilter(GameObjectFilter.Creature.youControl().withSubtype("Hero")))

    equipAbility("{6}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Maxim Ruabtsev"
        flavorText = "\"You wouldn't like me when I'm angry either, Banner.\"\n—Iron Man, Tony Stark"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cd857a3-ad93-4d74-80e0-c99d0a04a60a.jpg?1783903258"
    }
}
