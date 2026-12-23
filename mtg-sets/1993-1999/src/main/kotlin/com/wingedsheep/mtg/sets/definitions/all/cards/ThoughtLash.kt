package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThoughtLash = card("Thought Lash") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep—Exile the top card of your library. (At the beginning of your upkeep, put an " +
        "age counter on this permanent, then sacrifice it unless you pay its upkeep cost for each age " +
        "counter on it.)\n" +
        "When a player doesn't pay this enchantment's cumulative upkeep, that player exiles all cards from " +
        "their library.\n" +
        "Exile the top card of your library: Prevent the next 1 damage that would be dealt to you this turn."

    val age = DynamicAmounts.countersOnSelf(CounterType.AGE)
    cumulativeUpkeep(
        cost = Patterns.Library.exileTop(age),
        costText = "Exile the top card of your library",
        canPay = Conditions.CompareAmounts(
            DynamicAmounts.zone(Player.You, Zone.LIBRARY).count(), ComparisonOperator.GTE, age,
        ),
        whenUnpaid = Effects.Pipeline { exile(gather(Zone.LIBRARY)) },
    )

    activatedAbility {
        cost = Costs.ExileTopOfLibrary(1)
        effect = Effects.PreventNextDamage(1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d59bbac1-ca51-4c72-9f1f-5fc6c82a4a27.jpg?1783947191"
        ruling("2008-10-01", "If your library has no cards in it, you can’t activate the last ability.")
        ruling("2004-10-04", "If you don’t pay Thought Lash’s cumulative upkeep, you’ll sacrifice Thought Lash as normal, then, when its triggered ability resolves, you’ll exile all cards in your library.")
    }
}
