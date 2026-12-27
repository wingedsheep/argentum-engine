package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ClatteringAugur = card("Clattering Augur") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Skeleton Shaman"
    power = 1
    toughness = 1
    oracleText = "This creature can't block.\n" +
        "When this creature enters, you draw a card and you lose 1 life.\n" +
        "{2}{B}{B}: Return this card from your graveyard to your hand."

    staticAbility {
        ability = CantBlock(GroupFilter.source())
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{B}{B}")
        activateFromZone = Zone.GRAVEYARD
        effect = Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Josh Hass"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a22dd28d-eb65-410a-af17-51b5064c6033.jpg?1783926863"
    }
}
