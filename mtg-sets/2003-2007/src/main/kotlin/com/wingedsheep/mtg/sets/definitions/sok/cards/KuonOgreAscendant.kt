package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

private val KuonOgreAscendantUpright = card("Kuon, Ogre Ascendant") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Ogre Monk"
    power = 2
    toughness = 4
    oracleText = "At the beginning of the end step, if three or more creatures died this turn, flip Kuon."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.creaturesDiedThisTurn(Player.Each), ComparisonOperator.GTE, 3
        )
        effect = Effects.Flip()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Hideaki Takamura"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41004bdf-8e09-4b2c-9e9c-26c25eac9854.jpg?1783944153"
        ruling("2005-06-01", "Kuon’s flip ability looks at everything that happened during that turn, even before Kuon entered the battlefield.")
        ruling("2005-06-01", "Each Ascendant is legendary in both its unflipped and flipped forms. This means that effects that look for legendary creature cards, such as Time of Need and Captain Sisay, can find an Ascendant.")
        ruling("2005-06-01", "Creatures put into graveyards after the end-of-turn step begins have no particular effect on Kuon.")
    }
}

private val KuonsEssence = card("Kuon's Essence") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Enchantment"
    power = 2
    toughness = 4
    oracleText = "At the beginning of each player's upkeep, that player sacrifices a creature of their choice."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Hideaki Takamura"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41004bdf-8e09-4b2c-9e9c-26c25eac9854.jpg?1783944153"
        ruling("2005-06-01", "Kuon’s flip ability looks at everything that happened during that turn, even before Kuon entered the battlefield.")
        ruling("2005-06-01", "Each Ascendant is legendary in both its unflipped and flipped forms. This means that effects that look for legendary creature cards, such as Time of Need and Captain Sisay, can find an Ascendant.")
        ruling("2005-06-01", "Creatures put into graveyards after the end-of-turn step begins have no particular effect on Kuon.")
    }
}

val KuonOgreAscendant: CardDefinition = CardDefinition.flipCard(
    unflipped = KuonOgreAscendantUpright,
    flipped = KuonsEssence
)
