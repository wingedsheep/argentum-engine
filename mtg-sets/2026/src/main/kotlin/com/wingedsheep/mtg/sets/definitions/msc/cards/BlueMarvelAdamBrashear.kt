package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlueMarvelAdamBrashear = card("Blue Marvel, Adam Brashear") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Scientist Hero"
    power = 3
    toughness = 5
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Ward {2} (Whenever this creature becomes the target of a spell or ability an opponent controls, " +
        "counter it unless that player pays {2}.)\n" +
        "Whenever you draw your second card each turn, put a +1/+1 counter on Blue Marvel."

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "530"
        artist = "Mateus Manhanini"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de5c8482-462a-49ee-ae4d-1e0e8e0a4b97.jpg?1783903104"
    }
}
