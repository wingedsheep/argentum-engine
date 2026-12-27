package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GruulWarPlow = card("Gruul War Plow") {
    manaCost = "{4}"
    colorIdentity = "RG"
    typeLine = "Artifact"
    oracleText = "Creatures you control have trample.\n" +
        "{1}{R}{G}: This artifact becomes a 4/4 Juggernaut artifact creature until end of turn."

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.AllCreaturesYouControl)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{R}{G}")
        effect = Effects.BecomeCreature(
            power = 4,
            toughness = 4,
            creatureTypes = setOf("Juggernaut"),
            addTypes = setOf("ARTIFACT"),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "151"
        artist = "Martina Pilcerova"
        flavorText = "\"Steering apparatus?! What for? Rip it out, sharpen it, and lash it to the front!\"\n—Ktank, Gruul plowmaster"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92efc66e-4112-413b-ae7c-85f270abc4ff.jpg"
        ruling("2006-02-01", "While it's a creature, Gruul War Plow has creature type Juggernaut. It doesn't have any abilities associated with the card named Juggernaut.")
        ruling("2006-02-01", "While it's a creature, Gruul War Plow gives itself trample.")
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
    }
}
