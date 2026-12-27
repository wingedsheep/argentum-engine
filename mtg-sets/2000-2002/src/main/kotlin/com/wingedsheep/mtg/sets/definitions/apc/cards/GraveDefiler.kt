package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GraveDefiler = card("Grave Defiler") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, reveal the top four cards of your library. Put all Zombie cards " +
        "revealed this way into your hand and the rest on the bottom of your library in any order.\n" +
        "{1}{B}: Regenerate this creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.revealTopPutAllMatchingToHand(
            count = 4,
            filter = GameObjectFilter.Any.withSubtype(Subtype("Zombie")),
            restOrder = CardOrder.ControllerChooses
        )
    }

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Tony Szczudlo"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8f76edc-6067-43bd-9582-1d59caf91597.jpg?1783945350"
    }
}
