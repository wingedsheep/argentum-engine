package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AvatarOfSlaughter = card("Avatar of Slaughter") {
    manaCost = "{6}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Avatar"
    power = 8
    toughness = 8
    oracleText = "All creatures have double strike and attack each combat if able."

    staticAbility {
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter.AllCreatures)
    }
    staticAbility {
        ability = MustAttack(GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111"
        artist = "Jason A. Engle"
        flavorText = "\"Diplomacy has solved nothing. Only bloodspill can end this now. Call forth the warbringer.\"\n—Basandra, Battle Seraph"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2e0978f-8577-443b-9f7d-59f439510d78.jpg?1783941212"
        ruling("2011-09-22", "If, during a player's declare attackers step, a creature is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack, the player isn't forced to pay that cost, so it doesn't have to attack in that case either.")
    }
}
