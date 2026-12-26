package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PlagueFiend = card("Plague Fiend") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature deals combat damage to a creature, destroy that creature unless its " +
        "controller pays {2}."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{2}"),
            player = EffectTarget.ControllerOfTriggeringEntity,
            suffer = Effects.Destroy(EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73"
        artist = "David Martin"
        flavorText = "As the strange plague ravaged Jamuraa, the fiends multiplied."
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11f077f5-c0b0-4e94-8599-e2122bc87238.jpg?1783945782"
        ruling("2004-10-04", "The creature’s controller gets the option to pay when the triggered ability resolves.")
    }
}
