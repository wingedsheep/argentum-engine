package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EnigmaEidolon = card("Enigma Eidolon") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "{U}, Sacrifice this creature: Target player mills three cards.\n" +
        "Whenever you cast a multicolored spell, you may return this card from your graveyard to your hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.SacrificeSelf)
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(3, player)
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
        collectorNumber = "24"
        artist = "Shishizaru"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/814a1082-6e2c-46d3-9b45-12dab7006c0f.jpg?1783943438"
    }
}
