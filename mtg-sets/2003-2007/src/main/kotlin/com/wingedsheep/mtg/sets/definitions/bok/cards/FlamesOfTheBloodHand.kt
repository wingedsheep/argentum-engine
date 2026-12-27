package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlamesOfTheBloodHand = card("Flames of the Blood Hand") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Flames of the Blood Hand deals 4 damage to target player or planeswalker. The damage can't be prevented. If that player or that planeswalker's controller would gain life this turn, that player gains no life instead."

    spell {
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(4, t, cantBePrevented = true) then Effects.If(
            Conditions.TargetIsPlayer(),
            Effects.LockLifeGain(t, Duration.EndOfTurn),
            Effects.LockLifeGain(EffectTarget.TargetController, Duration.EndOfTurn)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "101"
        artist = "Aleksi Briclot"
        flavorText = "Many ogres extracted blood oaths from the oni they summoned. Others simply extracted blood."
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a79701b4-d220-4c3e-b96c-7a77a22ba899.jpg?1783944191"
        ruling("2005-02-01", "The damage is unpreventable, and the targeted player’s life gain that turn is replaced with nothing.")
        ruling("2005-02-01", "The replacement effect applies only to the target player, not to a permanent or player the damage might be redirected to.")
    }
}
