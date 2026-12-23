package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DulcetSirens = card("Dulcet Sirens") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Siren"
    power = 1
    toughness = 3
    oracleText = "{U}, {T}: Target creature attacks target opponent this turn if able.\n" +
        "Morph {U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time " +
        "for its morph cost.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        val opponent = target(Targets.Opponent)
        effect = Effects.MarkMustAttackThisTurn(creature, opponent)
        description = "{U}, {T}: Target creature attacks target opponent this turn if able."
    }

    morph = "{U}"

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Magali Villeneuve"
        flavorText = "What are the orders of a king or the demands of a creed next to such melodies?"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/045e15fd-6e2b-40a9-89ba-2f4c9e445416.jpg?1783938871"
        ruling("2014-11-07", "If either the target creature or the target player is an illegal target when the activated ability tries to resolve, the ability will have no effect. The creature won’t be forced to attack that opponent, but it still can if able.")
        ruling("2014-11-07", "If, as attackers are declared, the target creature is tapped, is affected by a spell or ability that says it can’t attack, or hasn’t been under its controller’s control continuously since their last turn began (and doesn’t have haste), then it doesn’t attack. If there’s a cost associated with having the creature attack the opponent, its controller isn’t forced to pay that cost, so it doesn’t have to attack that player in that case either.")
        ruling("2014-11-07", "The target creature must attack the target opponent if able, not a planeswalker controlled by that player.")
        ruling("2014-11-07", "“Target opponent” means one of your opponents. In other words, Dulcet Sirens’s ability can’t make a creature attack you.")
        ruling("2014-11-07", "If the creature can’t attack the player for one of the above reasons but it can still attack elsewhere, its controller may choose to have it attack another player, attack a planeswalker, or not attack at all.")
    }
}
