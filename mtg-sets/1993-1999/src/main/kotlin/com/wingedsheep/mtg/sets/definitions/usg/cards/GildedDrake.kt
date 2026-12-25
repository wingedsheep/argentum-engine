package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GildedDrake = card("Gilded Drake") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, exchange control of this creature and up to one target creature an " +
        "opponent controls. If you don't or can't make an exchange, sacrifice this creature. This ability " +
        "still resolves if its target becomes illegal."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        resolvesWithIllegalTargets = true
        val t = target(TargetFilter.CreatureOpponentControls, optional = true)
        effect = Effects.IfYouDo(
            action = Effects.ExchangeControl(EffectTarget.Self, t),
            then = Effects.Nothing,
            otherwise = Effects.SacrificeTarget(EffectTarget.Self),
            successCriterion = SuccessCriterion.ControlChanged
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Bob Eggleton"
        flavorText = "Buyer beware."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8de3fdae-cc2c-4a14-b15b-4fe1a983dfbf.jpg?1783946361"
        ruling("2004-10-04", "If the chosen creature to exchange is not on the battlefield at resolution, then sacrifice this card.")
        ruling("2004-10-04", "This ability is targeted, so Protection can prevent targeting if it exists when the ability would be put on the stack. Once the ability is on the stack, adding Protection will not counter the ability but the exchange will not take place since the target is illegal and you sacrifice this card on resolution.")
    }
}
