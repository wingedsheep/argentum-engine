package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CopiedAbilities
import com.wingedsheep.sdk.scripting.GainActivatedAbilitiesOfPermanents
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RobaranMercenaries = card("Robaran Mercenaries") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Mercenary"
    power = 3
    toughness = 4
    oracleText = "Vigilance\n" +
        "This creature has all activated abilities of all legendary creatures you control."

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = GainActivatedAbilitiesOfPermanents(
            grantedTo = GroupFilter.source(),
            sourceFilter = GameObjectFilter.Creature.legendary().youControl(),
            abilities = CopiedAbilities.ALL
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Chuck Lukacs"
        flavorText = "\"We learned from the best. And the worst. Pretty much whoever was available.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32e9a83f-be4b-4116-8e0d-61c159286ae0.jpg?1783921470"
        ruling("2022-09-09", "If Robaran Mercenaries gains an activated ability that's normally linked to a non-activated ability of the creature it came from, the ability Robaran Mercenaries has isn't linked to any ability.")
        ruling("2022-09-09", "If Robaran Mercenaries gains an activated ability that's normally linked to another activated ability of the creature it came from, those two abilities Robaran Mercenaries gains are linked for as long as that creature remains on the battlefield.")
        ruling("2022-09-09", "The costs of activated abilities that Robaran Mercenaries gains must be paid as normal.")
        ruling("2022-09-09", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keywords are activated abilities and will have colons in their reminder text.")
    }
}
