package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GauFeralYouth = card("Gau, Feral Youth") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Berserker"
    power = 2
    toughness = 2
    oracleText = "Rage — Whenever Gau attacks, put a +1/+1 counter on it.\n" +
        "At the beginning of each end step, if a card left your graveyard this turn, Gau deals damage " +
        "equal to its power to each opponent."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CardsLeftGraveyardThisTurn(1)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Eglė Mosakaitė"
        flavorText = "\"Uwao! Aooh! I'm Gau! Your friend! Frieeend!!!\""
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89175ce1-0746-4ba1-970e-617d134b0527.jpg?1783906357"
        ruling("2025-06-06", "If Gau is no longer on the battlefield when its last ability resolves, use its power as it last existed on the battlefield to determine how much damage the ability deals.")
        ruling("2025-06-06", "Gau's last ability checks at the moment it would trigger to see if a card left your graveyard this turn. If none did, the ability won't trigger at all. Once your end step begins, it's too late to make a card leave your graveyard in order to cause this ability to trigger.")
    }
}
