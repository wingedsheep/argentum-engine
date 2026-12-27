package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val PatronOfTheOrochi = card("Patron of the Orochi") {
    manaCost = "{6}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Spirit"
    power = 7
    toughness = 7
    oracleText = "Snake offering (You may cast this spell any time you could cast an instant by sacrificing a Snake and paying the difference in mana costs between this and the sacrificed Snake. Mana cost includes color.)\n" +
        "{T}: Untap all Forests and all green creatures. Activate only once each turn."

    keywordAbility(KeywordAbility.offering("Snake"))

    activatedAbility {
        cost = Costs.Tap
        restrictions = listOf(ActivationRestriction.OncePerTurn)
        effect = Patterns.Group.untapGroup(
            GroupFilter(GameObjectFilter.Land.withSubtype(Subtype.FOREST) or GameObjectFilter.Creature.withColor(Color.GREEN))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "138"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d6787c4-170a-45b6-8792-af3ea32ef538.jpg?1783944182"
        ruling("2005-02-01", "Patron of the Orochi’s ability untaps nonbasic lands that are also Forests (such as some of the Revised dual lands) and multicolored creatures that are also green.")
        ruling("2005-02-01", "The Patron’s ability can be activated only once per turn, even if control of Patron of the Orochi changes.")
    }
}
