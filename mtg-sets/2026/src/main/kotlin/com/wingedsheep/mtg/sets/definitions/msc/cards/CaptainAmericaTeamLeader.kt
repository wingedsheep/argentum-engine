package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaptainAmericaTeamLeader = card("Captain America, Team Leader") {
    manaCost = "{R}{W}{U}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Soldier Hero"
    power = 3
    toughness = 3
    oracleText = "Whenever another Hero you control enters, it gains vigilance and haste until end of turn. Put a " +
        "+1/+1 counter on that Hero and a +1/+1 counter on Captain America."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.youControl().withSubtype("Hero")).enters()
        effect = Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.TriggeringEntity) then
            Effects.GrantKeyword(Keyword.HASTE, EffectTarget.TriggeringEntity) then
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity) then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "Mark Spears"
        flavorText = "\"Avengers assemble!\""
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61a51b67-d941-4e07-9c12-ffe583cb65d4.jpg?1783903303"
    }
}
