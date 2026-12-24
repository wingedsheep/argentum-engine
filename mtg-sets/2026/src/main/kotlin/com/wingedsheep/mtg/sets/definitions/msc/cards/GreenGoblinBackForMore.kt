package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mayhem
import com.wingedsheep.sdk.model.Rarity

val GreenGoblinBackForMore = card("Green Goblin, Back for More") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Goblin Human Villain"
    power = 4
    toughness = 4
    oracleText = "Flying, menace\n" +
        "At the beginning of combat on your turn, you may discard a card. If you do, each opponent " +
        "discards a card.\n" +
        "Mayhem {3}{B}{B} (You may cast this card from your graveyard for {3}{B}{B} if you discarded it " +
        "this turn. Timing rules still apply.)"

    keywords(Keyword.FLYING, Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.May(Effects.IfYouDo(Effects.Discard(1), Effects.EachOpponentDiscards(1)))
    }

    mayhem("{3}{B}{B}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "657"
        artist = "Colin Boyer"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a1d3cb7-cd6a-4a81-b2b1-8fb5eeb49595.jpg?1783903062"
    }
}
