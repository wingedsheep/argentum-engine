package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Magosi, the Waterveil — Zendikar #218 (canonical printing)
 * Land
 *
 * This land enters tapped.
 * {T}: Add {U}.
 * {U}, {T}: Put an eon counter on this land. Skip your next turn.
 * {T}, Remove an eon counter from this land and return it to its owner's hand: Take an extra turn after this one.
 *
 * The eon counter is a passive store: the second ability banks one at the cost of a skipped turn, and
 * the third spends it — removing the counter and bouncing the land are both costs, so the extra turn
 * still happens if the ability is responded to.
 */
val MagosiTheWaterveil = card("Magosi, the Waterveil") {
    manaCost = ""
    colorIdentity = "U"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {U}.\n" +
        "{U}, {T}: Put an eon counter on this land. Skip your next turn.\n" +
        "{T}, Remove an eon counter from this land and return it to its owner's hand: Take an extra turn after this one."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.EON, 1, EffectTarget.Self) then Effects.SkipNextTurn()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.EON), Costs.ReturnSelfToHand)
        effect = Effects.TakeExtraTurn()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "218"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c84cf70-4164-47ea-8da1-c0ca1ac132e1.jpg?1783942123"
    }
}
