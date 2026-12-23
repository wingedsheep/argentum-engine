package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HammerOfBogardan = card("Hammer of Bogardan") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Hammer of Bogardan deals 3 damage to any target.\n" +
        "{2}{R}{R}{R}: Return this card from your graveyard to your hand. Activate only during your upkeep."

    spell {
        val recipient = target(Targets.Any)
        effect = Effects.DealDamage(3, recipient)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{R}{R}{R}")
        activateFromZone = Zone.GRAVEYARD
        restrictions = listOf(
            ActivationRestriction.OnlyDuringYourTurn,
            ActivationRestriction.DuringStep(Step.UPKEEP)
        )
        effect = Effects.Move(EffectTarget.Self, Zone.HAND)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "181"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7285f52-5df0-4f90-9cf7-a57295d90fd4.jpg?1783947076"
    }
}
