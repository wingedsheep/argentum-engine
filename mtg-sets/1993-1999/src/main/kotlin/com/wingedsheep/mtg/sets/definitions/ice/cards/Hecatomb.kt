package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val Hecatomb = card("Hecatomb") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, sacrifice this enchantment unless you sacrifice four creatures.\n" +
        "Tap an untapped Swamp you control: This enchantment deals 1 damage to any target."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Sacrifice(GameObjectFilter.Creature, count = 4),
            suffer = SacrificeSelfEffect
        )
    }

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Land.withSubtype(Subtype.SWAMP))
        val victim = target(Targets.Any)
        effect = Effects.DealDamage(1, victim)
        description = "Tap an untapped Swamp you control: This enchantment deals 1 damage to any target."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "130"
        artist = "NéNé Thomas"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f59620f-ff9e-44d8-9c4e-be9de1a919e8.jpg?1783947502"
        ruling("2004-10-04", "If you have less than 4 creatures, you do not partially sacrifice. You pay 4 creatures or none.")
        ruling("2004-10-04", "The sacrifice is done as a triggered ability just after it enters. It is not done on casting.")
        ruling("2004-10-04", "You choose whether to sacrifice creatures or not on resolution. If not, then you sacrifice Hecatomb. You can choose to not sacrifice creatures if you no longer control this card on resolution.")
    }
}
