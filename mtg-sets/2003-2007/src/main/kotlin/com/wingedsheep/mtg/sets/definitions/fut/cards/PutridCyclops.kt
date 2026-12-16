package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Putrid Cyclops
 * {2}{B}
 * Creature — Zombie Cyclops
 * 3/3
 *
 * When this creature enters, scry 1, then reveal the top card of your library. This creature
 * gets -X/-X until end of turn, where X is that card's mana value.
 *
 * The same scry-then-reveal shape as Stormchaser Chimera, with the amount negated. The revealed
 * card stays on top of the library; an empty library reveals nothing, so X is 0.
 */
val PutridCyclops = card("Putrid Cyclops") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Cyclops"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, scry 1, then reveal the top card of your library. This creature gets -X/-X until end of turn, where X is that card's mana value. (To scry 1, look at the top card of your library, then you may put that card on the bottom.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Scry(1) then Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.You))
            reveal(top)
            val shrink = -DynamicAmounts.manaValueOf(top)
            run(Effects.ModifyStats(shrink, shrink, EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14e82edf-8acc-4024-bb88-f727f632b061.jpg?1783943111"
    }
}
