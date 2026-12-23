package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SpectralGuardian = card("Spectral Guardian") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 3
    oracleText = "As long as this creature is untapped, noncreature artifacts have shroud. (They can't be the " +
        "targets of spells or abilities.)"

    staticAbility {
        condition = Conditions.SourceIsUntapped
        ability = GrantKeyword(Keyword.SHROUD, GroupFilter(GameObjectFilter.Artifact.notCreature()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Mike Dringenberg"
        flavorText = "\"A treasure to guard other treasures is worth the highest price.\"\n—Mtai, Civic Guildmage"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a0bea61-8fd2-4802-90b4-651bebbe9638.jpg?1783947115"
    }
}
