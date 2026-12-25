package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DoraMilajeElite = card("Dora Milaje Elite") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Warrior"
    power = 2
    toughness = 2
    oracleText = "First strike\n" +
        "When this creature enters, if an opponent controls more lands than you, create a tapped Vibranium " +
        "token. (It's an artifact with indestructible and \"{T}: Add {C}. This mana can't be spent to cast " +
        "a nonartifact spell.\")\n" +
        "Sacrifice this creature: Legendary permanents you control gain indestructible until end of turn."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.OpponentControlsMoreLands
        effect = Effects.CreatePredefinedToken("Vibranium", tapped = true)
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Patterns.Group.grantKeywordToAll(Keyword.INDESTRUCTIBLE, GroupFilter(GameObjectFilter.Permanent.youControl().legendary()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Mateus Manhanini"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d1e00e3-7f3c-4a49-859b-398283c38e61.jpg?1783903300"
    }
}
