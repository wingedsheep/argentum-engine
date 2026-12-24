package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TrenzaloreClocktower = card("Trenzalore Clocktower") {
    colorIdentity = "U"
    typeLine = "Legendary Land"
    oracleText = "{T}: Add {U}. Put a time counter on Trenzalore Clocktower.\n" +
        "{1}{U}, {T}, Remove twelve time counters from Trenzalore Clocktower and exile it: Shuffle your " +
        "graveyard and hand into your library, then draw seven cards. Activate only if you control a Time " +
        "Lord."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE) then Effects.AddCounters(CounterType.TIME, 1, EffectTarget.Self)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}"), Costs.Tap, Costs.pay.RemoveCounters(count = 12, counterType = CounterType.TIME), Costs.ExileSelf)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND)
            val graveyard = gather(Zone.GRAVEYARD)
            toLibraryBottom(hand)
            toLibraryBottom(graveyard)
            run(Effects.ShuffleLibrary())
            run(Effects.DrawCards(7))
        }
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Time Lord"))))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "190"
        artist = "Eliz Roxs"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64444549-1198-4465-91d5-02a7903691dc.jpg?1783914609"
    }
}
