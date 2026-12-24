package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val TheBeaconOfKahless = card("The Beacon of Kahless") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Artifact"
    oracleText = "{T}: Add one mana of any color.\n" +
        "Battlefront — {T}: Choose a color. Add an amount of mana of that color equal to the number of " +
        "opponents you attacked this turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(DynamicAmounts.opponentsAttackedThisTurn())
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Colin Searle"
        flavorText = "Once lit, the Beacon's intense light convinced observers across the quadrant a new star had emerged."
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d356fdd-3bbc-418a-8b6d-5410bf7a1138.jpg?1793196998"
        ruling("2026-10-07", "Opponents you attacked this turn that left the game later in the turn are still counted by battlefront abilities. For example, if you attack three opponents and one of them loses the game as a result, then you cast Own the Day during your second main phase, it will cost {3} less to cast.")
        ruling("2026-10-07", "Battlefront abilities won't count an opponent if you attacked only planeswalkers that player controlled and/or battles that player protected and not the player themself.")
    }
}
