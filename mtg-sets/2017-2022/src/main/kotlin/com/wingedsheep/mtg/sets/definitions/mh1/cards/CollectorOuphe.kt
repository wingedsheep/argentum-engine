package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities
import com.wingedsheep.sdk.scripting.references.Player

val CollectorOuphe = card("Collector Ouphe") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ouphe"
    power = 2
    toughness = 2
    oracleText = "Activated abilities of artifacts can't be activated."

    staticAbility {
        ability = PlayersCantActivateAbilities(affected = Player.Each, permanentFilter = GameObjectFilter.Artifact)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "158"
        artist = "Filip Burburan"
        flavorText = "\"He steals power from treasure after treasure, and what does it do for the ouphe? Nothing.\"\n—Jhoira"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/085107a2-c1ec-473c-81d8-23e5a7197776.jpg?1783933099"
        ruling("2019-06-14", "If you control Collector Ouphe, you can't activate any abilities of your artifacts, even if you'd sacrifice Collector Ouphe as a cost to activate one of those abilities.")
        ruling("2019-06-14", "No abilities of artifacts can be activated, including mana abilities.")
        ruling("2019-06-14", "Collector Ouphe's ability affects only artifacts on the battlefield. Activated abilities that work in other zones (such as cycling) can still be activated.")
        ruling("2019-06-14", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keyword abilities (such as equip) are activated abilities and will have a colon in their reminder text. Triggered abilities (starting with \"when,\" \"whenever,\" or \"at\") are unaffected.")
    }
}
