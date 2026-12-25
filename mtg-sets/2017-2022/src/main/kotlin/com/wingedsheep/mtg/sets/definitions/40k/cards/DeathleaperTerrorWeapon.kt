package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DeathleaperTerrorWeapon = card("Deathleaper, Terror Weapon") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Tyranid"
    power = 3
    toughness = 3
    oracleText = "Flash\n" +
        "Haste\n" +
        "Flesh Hooks — Creatures you control that entered this turn have double strike."

    keywords(Keyword.FLASH, Keyword.HASTE)

    staticAbility {
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter(GameObjectFilter.Creature.youControl().enteredThisTurn()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115★"
        artist = "Mirko Failoni"
        flavorText = "Created to break will and bone with equal ferocity."
        imageUri = "https://cards.scryfall.io/normal/front/6/5/651939e8-5de0-4a6b-b318-a3a25ee50fc1.jpg?1783920856"
    }
}
