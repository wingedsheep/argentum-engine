package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulbond
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ImperiousMindbreaker = card("Imperious Mindbreaker") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 4
    oracleText = "Soulbond (You may pair this creature with another unpaired creature when either enters. They " +
        "remain paired for as long as you control both of them.)\n" +
        "As long as Imperious Mindbreaker is paired with another creature, each of those creatures has " +
        "\"Whenever this creature attacks, each opponent mills cards equal to its toughness.\""

    soulbond()

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.attacks(),
                effect = Patterns.Library.mill(DynamicAmounts.sourceToughness(), EffectTarget.PlayerRef(Player.EachOpponent))
            ),
            filter = GroupFilter.soulbondPair()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Olivier Bernard"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95a9e722-d7a3-4a19-afd6-6c617aaf8eda.jpg?1783924996"
    }
}
