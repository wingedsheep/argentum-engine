package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeathCharmer = card("Death Charmer") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Worm Mercenary"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature deals combat damage to a creature, that creature's controller loses 2 life " +
        "unless they pay {2}."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
        val player = EffectTarget.ControllerOfTriggeringEntity
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{2}"),
            player = player,
            suffer = Effects.LoseLife(2, player),
            consequenceDescription = "lose 2 life"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "David Martin"
        flavorText = "It vents the chill of the grave."
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e58a303a-9f7a-43e7-bcba-c58b378a53ce.jpg?1783945784"
    }
}
