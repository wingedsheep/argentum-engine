package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HourglassOfTheLost = card("Hourglass of the Lost") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "{T}: Add {W}. Put a time counter on this artifact.\n" +
        "{T}, Remove X time counters from this artifact and exile it: Return each nonland permanent card " +
        "with mana value X from your graveyard to the battlefield. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE) then Effects.AddCounters(CounterType.TIME, 1, EffectTarget.Self)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveXCounters(CounterType.TIME, self = true), Costs.ExileSelf)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromZone(
                Zone.GRAVEYARD, Player.You, GameObjectFilter.NonlandPermanent.manaValueEqualsX()
            ))
            move(cards, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Lindsey Look"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15a5bb8f-cfc5-4afa-870d-a7a7117929b2.jpg?1783911426"
        ruling("2024-06-07", "If a card in your graveyard has {X} in its mana cost, X is considered to be 0.")
    }
}
