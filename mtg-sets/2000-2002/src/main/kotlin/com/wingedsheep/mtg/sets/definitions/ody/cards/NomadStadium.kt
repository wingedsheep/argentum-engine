package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NomadStadium = card("Nomad Stadium") {
    colorIdentity = "W"
    typeLine = "Land"
    oracleText = "{T}: Add {W}. This land deals 1 damage to you.\n" +
        "Threshold — {W}, {T}, Sacrifice this land: You gain 4 life. Activate only if there are seven or " +
        "more cards in your graveyard."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE) then Effects.DealDamage(1, EffectTarget.PlayerRef(Player.You))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.GainLife(4)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "322"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64300b71-050f-47a3-83be-f24480bdc01d.jpg?1783945198"
    }
}
