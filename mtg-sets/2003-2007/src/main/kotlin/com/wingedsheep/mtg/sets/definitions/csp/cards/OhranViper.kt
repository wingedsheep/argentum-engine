package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OhranViper = card("Ohran Viper") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Snow Creature — Snake"
    power = 1
    toughness = 3
    oracleText = "Whenever this creature deals combat damage to a creature, destroy that creature at end of combat.\n" +
        "Whenever this creature deals combat damage to a player, you may draw a card."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.Destroy(EffectTarget.TriggeringEntity)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Kev Walker"
        flavorText = "The ohran viper is not cold-blooded. Its veins course with the same antigelid venom used to kill its prey."
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd5fd0ee-2350-4eb0-8417-700459879f74.jpg?1783943328"
    }
}
