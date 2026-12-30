package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JoelResoluteSurvivor = card("Joel, Resolute Survivor") {
    manaCost = "{3}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Human Survivor"
    power = 4
    toughness = 4
    oracleText = "Menace\n" +
        "Whenever a creature token dies, put a +1/+1 counter on Joel and draw a card. This ability triggers only once each turn.\n" +
        "Partner—Survivors (You can have two commanders if both have this ability.)"

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.token()).dies()
        oncePerTurn = true
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.DrawCards(1)
    }

    keywordAbility(KeywordAbility.partnerNamed("Survivors"))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2198"
        artist = "Yongjae Choi"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/713ab02f-cd48-420d-a2fe-ef460e6ce2d2.jpg?1783905136"
    }
}
