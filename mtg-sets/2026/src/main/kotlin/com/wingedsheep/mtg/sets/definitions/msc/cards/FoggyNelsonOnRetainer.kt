package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FoggyNelsonOnRetainer = card("Foggy Nelson, On Retainer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Advisor"
    power = 1
    toughness = 3
    oracleText = "Flash\n" +
        "When Foggy Nelson enters, put a +1/+1 counter on another target creature you control. It gains " +
        "hexproof until end of turn. (It can't be the target of spells or abilities your opponents control.)"

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then Effects.GrantKeyword(Keyword.HEXPROOF, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "594"
        artist = "Javier Charro"
        flavorText = "\"Matt! I think I found our exculpatory . . . Matt? Where does he get off to?\""
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75e5a931-ad2d-4976-9c4e-b00325eb0fe1.jpg?1783903084"
    }
}
