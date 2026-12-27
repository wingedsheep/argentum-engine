package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Aven Windreader
 * {3}{U}{U}
 * Creature — Bird Soldier Wizard
 * 3/3
 * Flying
 * {1}{U}: Target player reveals the top card of their library.
 */
val AvenWindreader = card("Aven Windreader") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Soldier Wizard"
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n{1}{U}: Target player reveals the top card of their library."
    power = 3
    toughness = 3
    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{1}{U}")
        target(Targets.Player)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.TargetPlayer))
            reveal(top)
        }
        description = "{1}{U}: Target player reveals the top card of their library."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Greg Hildebrandt"
        flavorText = "\"The tiniest ripple tells a story ten fathoms deep.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9fd2f2cb-a0f1-4844-a692-bcaf1899d41c.jpg?1783945266"
    }
}
