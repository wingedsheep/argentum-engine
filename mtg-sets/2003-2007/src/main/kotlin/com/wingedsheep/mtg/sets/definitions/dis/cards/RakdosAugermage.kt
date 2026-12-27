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
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RakdosAugermage = card("Rakdos Augermage") {
    manaCost = "{B}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Human Wizard"
    power = 3
    toughness = 2
    oracleText = "First strike\n" +
        "{T}: Reveal your hand and discard a card of target opponent's choice. Then that player reveals their " +
        "hand and discards a card of your choice. Activate only as a sorcery."

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Tap
        timing = TimingRule.SorcerySpeed
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(EffectTarget.Controller))
            val yours = chooseExactly(
                1,
                from = gather(Zone.HAND),
                chooser = Chooser.TargetPlayer,
                prompt = "Choose a card for your opponent to discard"
            )
            discard(yours)
            run(Effects.RevealHand(opponent))
            val theirs = chooseExactly(
                1,
                from = gather(Zone.HAND, opponent.asPlayer),
                prompt = "Choose a card for that player to discard"
            )
            discard(theirs, opponent.asPlayer)
        }
        description = "{T}: Reveal your hand and discard a card of target opponent's choice. Then that player " +
            "reveals their hand and discards a card of your choice. Activate only as a sorcery."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "\"Great minds bleed alike.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5507ec6-430e-41bf-8ac8-42a79f11012d.jpg?1783943395"
    }
}
