package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EntropicEidolon = card("Entropic Eidolon") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "{B}, Sacrifice this creature: Target player loses 1 life and you gain 1 life.\n" +
        "Whenever you cast a multicolored spell, you may return this card from your graveyard to your hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.SacrificeSelf)
        val player = target(Targets.Player)
        effect = Effects.LoseLife(1, player) then Effects.GainLife(1)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Multicolored)
        triggerZone = Zone.GRAVEYARD
        effect = Effects.May(
            Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/5998cab0-77cd-4a22-8049-37d39928df6d.jpg?1783943429"
    }
}
