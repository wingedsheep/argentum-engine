package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OjiTheExquisiteBlade = card("Oji, the Exquisite Blade") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Monk"
    power = 2
    toughness = 3
    oracleText = "When Oji enters, you gain 2 life and scry 2.\n" +
        "Whenever you cast your second spell each turn, exile up to one target creature you control, then " +
        "return it to the battlefield under its owner's control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(2) then Effects.Scry(2)
    }

    triggeredAbility {
        trigger = Triggers.you.castsNth(2)
        val t = target(TargetFilter.CreatureYouControl, optional = true)
        effect = Effects.Exile(t) then Effects.Move(t, Zone.BATTLEFIELD)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "290"
        artist = "Andreas Zafiratos"
        flavorText = "They walk the Path of Kensei with perfect balance."
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13129e63-558d-415d-87eb-616868205341.jpg?1783922686"
        ruling("2022-06-10", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2022-06-10", "When the card returns to the battlefield, it will be a new object with no connection to the card that was exiled. Auras attached to the exiled creature will be put into their owners' graveyards. Any Equipment will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist.")
    }
}
