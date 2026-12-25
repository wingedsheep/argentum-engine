package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KurokiThiefOfTalents = card("Kuroki, Thief of Talents") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Spirit"
    power = 4
    toughness = 4
    oracleText = "Menace\n" +
        "At the beginning of your end step, target opponent may draw four cards. If they do, look at that " +
        "player's hand and you may cast a spell from their hand without paying its mana cost. If they " +
        "don't, put two +1/+1 counters on Kuroki."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val t = target(Targets.Opponent)
        effect = Effects.May(
            Effects.DrawCards(4, t) then Effects.Pipeline {
                val hand = gather(CardSource.FromZone(Zone.HAND, Player.TargetOpponent))
                castOneForFree(hand, showAllCards = true)
            },
            otherwise = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self),
            decisionMaker = t,
            prompt = "Draw four cards and let Kuroki's controller cast a spell from your hand?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Adam Vehige"
        flavorText = "Ever seeking a voice all its own."
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95a0a609-216b-42e1-83fa-6570c08a4a11.jpg?1792739830"
    }
}
