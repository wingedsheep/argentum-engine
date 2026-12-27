package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TotalCap

val TheWarInHeaven = card("The War in Heaven") {
    manaCost = "{3}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — You draw three cards and you lose 3 life.\n" +
        "II — Mill three cards.\n" +
        "III — Choose up to three target creature cards with total mana value 8 or less in your graveyard. " +
        "Return each of them to the battlefield with a necrodermis counter on it. They're artifacts in " +
        "addition to their other types."

    sagaChapter(1) {
        effect = Effects.DrawCards(3) then Effects.LoseLife(3, EffectTarget.Controller)
    }

    sagaChapter(2) {
        effect = Patterns.Library.mill(3)
    }

    sagaChapter(3) {
        targets(
            TargetFilter.CreatureInYourGraveyard, count = 3, optional = true,
            totalAtMost = TotalCap.manaValue(DynamicAmounts.fixed(8))
        )
        effect = Effects.ForEachTarget(Effects.Move(
            EffectTarget.ContextTarget(0), Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD,
            addCounterType = CounterType.NECRODERMIS,
            entersWith = EntersWithCharacteristics(addedCardTypes = setOf(CardType.ARTIFACT))
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69★"
        artist = "Darren Tan"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d4070ea-9674-4a5d-ad73-60d942447918.jpg?1783920896"
        ruling("2022-10-07", "If a card in your graveyard has an {X} in its cost, X is zero.")
    }
}
