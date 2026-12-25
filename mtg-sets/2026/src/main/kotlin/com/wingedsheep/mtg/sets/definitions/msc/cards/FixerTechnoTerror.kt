package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

val FixerTechnoTerror = card("Fixer, Techno Terror") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Artificer Villain"
    power = 2
    toughness = 1
    oracleText = "{T}, Pay 2 life: Draw a card. Activate only if an artifact entered the battlefield under your " +
        "control this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.PayLife(2))
        effect = Effects.DrawCards(1)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.PermanentTypeEnteredBattlefieldThisTurn(CardType.ARTIFACT)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "656"
        artist = "Filipe Pagliuso"
        flavorText = "\"You've got a problem? I'm The Fixer. I fix things. It's what I do.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f888843-4bdb-438d-8fb9-968edb2713ac.jpg?1783903062"
    }
}
