package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SandstormEidolon = card("Sandstorm Eidolon") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "{R}, Sacrifice this creature: Target creature can't block this turn.\n" +
        "Whenever you cast a multicolored spell, you may return this card from your graveyard to your hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBlock(t)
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
        collectorNumber = "70"
        artist = "Brian Hagan"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49e61ce3-e2cc-401c-b998-8baf8836e83a.jpg?1783943418"
    }
}
