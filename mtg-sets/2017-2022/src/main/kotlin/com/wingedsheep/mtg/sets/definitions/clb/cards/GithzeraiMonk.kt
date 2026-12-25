package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GithzeraiMonk = card("Githzerai Monk") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Gith Monk"
    power = 3
    toughness = 2
    oracleText = "Flash\n" +
        "Flying\n" +
        "Psychic Defense — When this creature enters, tap all creatures you don't control."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Group.tapAll(GroupFilter.AllCreaturesOpponentsControl)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "Dan Murayama Scott"
        flavorText = "The githzerai dwell in the heart of Limbo, shaping the chaos of that plane with their powerful psionic abilities."
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43a088ea-c397-4bdd-8779-59561ff73ec2.jpg?1783922814"
    }
}
