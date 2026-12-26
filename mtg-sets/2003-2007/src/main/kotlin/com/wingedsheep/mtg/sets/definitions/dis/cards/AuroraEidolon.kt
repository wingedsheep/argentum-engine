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

val AuroraEidolon = card("Aurora Eidolon") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "{W}, Sacrifice this creature: Prevent the next 3 damage that would be dealt to any target this turn.\n" +
        "Whenever you cast a multicolored spell, you may return this card from your graveyard to your hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.SacrificeSelf)
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(3, t)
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
        collectorNumber = "1"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51bb3d0b-8630-4373-b863-bc831cf08098.jpg?1783943456"
    }
}
