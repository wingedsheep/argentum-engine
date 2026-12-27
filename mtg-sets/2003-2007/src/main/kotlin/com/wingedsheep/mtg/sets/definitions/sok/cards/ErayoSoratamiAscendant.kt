package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

private val ErayoSoratamiAscendantUpright = card("Erayo, Soratami Ascendant") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Moonfolk Monk"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever the fourth spell of a turn is cast, flip Erayo."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.spellsCastThisTurn(player = Player.Each), ComparisonOperator.EQ, 4
        )
        effect = Effects.Flip()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b61d772-2d8b-4acf-9dd2-b2e8b03538c8.jpg?1783944164"
        ruling("2005-06-01", "Each Ascendant is legendary in both its unflipped and flipped forms. This means that effects that look for legendary creature cards, such as Time of Need and Captain Sisay, can find an Ascendant.")
        ruling("2005-06-01", "If Erayo, Soratami Ascendant flips while an opponent’s first spell for the turn is still on the stack, the ability of Erayo’s Essence doesn’t trigger because the opponent’s spell has already been cast. The spell isn’t countered.")
        ruling("2005-06-01", "Erayo’s Essence triggers only for the first spell an opponent casts in a given turn. It doesn’t trigger off any other spell that player casts after the first.")
        ruling("2005-06-01", "If you have multiple opponents, Erayo’s Essence can trigger once for each opponent.")
    }
}

private val ErayosEssence = card("Erayo's Essence") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Enchantment"
    power = 1
    toughness = 1
    oracleText = "Whenever an opponent casts their first spell each turn, counter that spell."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.spellsCastThisTurn(player = Player.TriggeringPlayer), ComparisonOperator.EQ, 1
        )
        effect = Effects.CounterTriggeringSpell()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b61d772-2d8b-4acf-9dd2-b2e8b03538c8.jpg?1783944164"
        ruling("2005-06-01", "Each Ascendant is legendary in both its unflipped and flipped forms. This means that effects that look for legendary creature cards, such as Time of Need and Captain Sisay, can find an Ascendant.")
        ruling("2005-06-01", "If Erayo, Soratami Ascendant flips while an opponent’s first spell for the turn is still on the stack, the ability of Erayo’s Essence doesn’t trigger because the opponent’s spell has already been cast. The spell isn’t countered.")
        ruling("2005-06-01", "Erayo’s Essence triggers only for the first spell an opponent casts in a given turn. It doesn’t trigger off any other spell that player casts after the first.")
        ruling("2005-06-01", "If you have multiple opponents, Erayo’s Essence can trigger once for each opponent.")
    }
}

val ErayoSoratamiAscendant: CardDefinition = CardDefinition.flipCard(
    unflipped = ErayoSoratamiAscendantUpright,
    flipped = ErayosEssence
)
