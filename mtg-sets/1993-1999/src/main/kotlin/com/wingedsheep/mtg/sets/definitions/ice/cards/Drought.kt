package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SacrificePerManaSymbol
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val Drought = card("Drought") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, sacrifice this enchantment unless you pay {W}{W}.\n" +
        "Spells cost an additional \"Sacrifice a Swamp\" to cast for each black mana symbol in their mana " +
        "costs.\n" +
        "Activated abilities cost an additional \"Sacrifice a Swamp\" to activate for each black mana symbol " +
        "in their activation costs."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana(ManaCost.parse("{W}{W}")),
            suffer = SacrificeSelfEffect
        )
    }

    staticAbility {
        ability = SacrificePerManaSymbol(Color.BLACK, GameObjectFilter.Land.withSubtype(Subtype.SWAMP))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "NéNé Thomas"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97736696-3de3-416d-94cf-4fac792f23f0.jpg?1783947527"
        ruling("2016-06-08", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
        ruling("2008-08-01", "A hybrid symbol that is both black and another type is a black mana symbol, regardless of what cost is paid for it.")
        ruling("2004-10-04", "You have to sacrifice a Swamp for each black mana in the activation cost. If you use Pestilence with {B}{B}{B}{B}, that’s 4 activations with {B} each so you sacrifice 4 Swamps.")
    }
}
