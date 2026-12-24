package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AmbassadorKEhleyr = card("Ambassador K'Ehleyr") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Klingon Human Advisor"
    power = 2
    toughness = 2
    oracleText = "Vigilance\n" +
        "Parley — At the beginning of combat on your turn, each player reveals the top card of their " +
        "library, then draws a card. For each nonland card revealed this way, put a +1/+1 counter on " +
        "Ambassador K'Ehleyr."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(1, player = Player.Each), revealed = true)
            val nonlands = filter(cards, GameObjectFilter.Nonland)
            run(Effects.ForEachPlayer(Player.Each, Effects.DrawCards(1)))
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, nonlands.count, EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Lius Lasahido"
        flavorText = "K'Ehleyr embraced the human tradition of using humor as a shield."
        imageUri = "https://cards.scryfall.io/normal/front/5/2/5241fa80-1af1-4f9b-b2a2-cd94262e6f3d.jpg?1793111668"
        ruling("2026-10-07", "Except in some very unusual cases, the card each player reveals is the one they'll draw.")
    }
}
