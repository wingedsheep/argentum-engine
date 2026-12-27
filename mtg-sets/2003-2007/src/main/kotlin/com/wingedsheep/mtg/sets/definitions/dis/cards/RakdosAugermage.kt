package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.Chooser

val RakdosAugermage = card("Rakdos Augermage") {
    manaCost = "{B}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Human Wizard"
    power = 3
    toughness = 2
    oracleText = "First strike\n" +
        "{T}: Reveal your hand and discard a card of target opponent's choice. Then that player reveals their hand and discards a card of your choice. Activate only as a sorcery."

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND)
            reveal(hand)
            discard(chooseExactly(1, hand, chooser = Chooser.TargetPlayer))
            val theirs = gather(Zone.HAND, t.asPlayer)
            reveal(theirs)
            discard(chooseExactly(1, theirs), t.asPlayer)
        }
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "\"Great minds bleed alike.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5507ec6-430e-41bf-8ac8-42a79f11012d.jpg?1783943395"
    }
}
