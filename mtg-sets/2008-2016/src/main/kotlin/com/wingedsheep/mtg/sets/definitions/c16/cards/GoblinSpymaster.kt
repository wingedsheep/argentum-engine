package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinSpymaster = card("Goblin Spymaster") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Rogue"
    power = 2
    toughness = 1
    oracleText = "First strike\n" +
        "At the beginning of each opponent's end step, that player creates a 1/1 red Goblin creature token " +
        "with \"Creatures you control attack each combat if able.\""

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.END)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Goblin"),
            controller = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            staticAbilities = listOf(MustAttack(GroupFilter.AllCreaturesYouControl)),
            imageUri = "https://cards.scryfall.io/normal/front/9/9/99a6ebce-f391-4642-857a-4dc1466895f3.jpg?1783937012",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Wayne Reynolds"
        flavorText = "\"Infiltrate and infuriate!\"\n—Goblin Espionage League motto"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bca3cf0f-8c86-4454-bfe5-d2d3bf952550.jpg?1783937088"
        ruling("2016-11-08", "If, during your declare attackers step, a creature you control is tapped or is affected by a spell or ability that says it can't attack, then it doesn't attack, even if you control one of Goblin Spymaster's tokens. If there's a cost associated with having a creature attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
    }
}
