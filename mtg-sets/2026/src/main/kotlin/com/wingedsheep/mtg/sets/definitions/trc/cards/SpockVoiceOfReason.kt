package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val SpockVoiceOfReason = card("Spock, Voice of Reason") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Vulcan Human Scientist"
    power = 3
    toughness = 2
    oracleText = "{2}, {T}: Draw a card for each nontoken permanent you control that entered this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.nontoken().enteredThisTurn()).count())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "181"
        artist = "JB Casacop"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e4610a4-42ea-4de8-b46a-555d28ee519d.jpg?1793187627"
        ruling("2026-10-07", "Spock's ability considers only nontoken permanents you control as his ability resolves. If a nontoken permanent you controlled entered earlier in the turn but leaves the battlefield before that ability resolves, it won't count.")
    }
}
