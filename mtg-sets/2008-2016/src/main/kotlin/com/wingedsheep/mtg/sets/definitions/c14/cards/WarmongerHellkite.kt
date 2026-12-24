package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WarmongerHellkite = card("Warmonger Hellkite") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "All creatures attack each combat if able.\n" +
        "{1}{R}: Attacking creatures get +1/+0 until end of turn."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = MustAttack(GroupFilter.AllCreatures)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        effect = Patterns.Group.modifyStatsForAll(1, 0, GroupFilter.AttackingCreatures)
        description = "{1}{R}: Attacking creatures get +1/+0 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Trevor Claxton"
        flavorText = "Its wings beat to the howls of war and fan the fires of rage."
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b519029e-9cb3-4a78-8eb3-6cc4d72d7241.jpg?1783938866"
        ruling("2014-11-07", "Each creature's controller still chooses which player or planeswalker the creature attacks.")
        ruling("2014-11-07", "If there are multiple combat phases in a turn, creatures must attack during each combat phase in which they're able to.")
        ruling("2014-11-07", "If, during a player's declare attackers step, a creature is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under that player's control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack, the player isn't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2014-11-07", "Only creatures that are attacking when the last ability resolves will get +1/+0. That is, activating that ability before attackers have been declared won't give the bonus to any creatures, including ones that attack later in the turn.")
    }
}
