package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoulCharmer = card("Soul Charmer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature deals combat damage to a creature, you gain 2 life unless that creature's " +
        "controller pays {2}."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{2}"),
            suffer = Effects.GainLife(2),
            player = EffectTarget.ControllerOfTriggeringEntity,
            consequenceDescription = "let Soul Charmer's controller gain 2 life"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Glen Angus"
        flavorText = "She seeks the warmth of the living."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1656bd2a-e7ce-48b1-8fa1-5f470fe6058e.jpg?1783945795"
    }
}
