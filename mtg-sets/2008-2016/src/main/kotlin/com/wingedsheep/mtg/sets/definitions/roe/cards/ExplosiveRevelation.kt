package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Explosive Revelation
 * {3}{R}{R}
 * Sorcery
 * Choose any target. Reveal cards from the top of your library until you reveal a nonland card.
 * Explosive Revelation deals damage equal to that card's mana value to that permanent or player.
 * Put the nonland card into your hand and the rest on the bottom of your library in any order.
 *
 * Erratic Explosion's reveal-until-nonland pipeline, with the stopper split back out of the
 * revealed pile (Goblin Charbelcher's `filterSplit`) so it goes to hand while the lands revealed
 * before it go to the bottom in the controller's order. If the library holds only lands, the
 * nonland slot stays empty: no damage, nothing to hand, every land to the bottom (2010-06-15 ruling).
 */
val ExplosiveRevelation = card("Explosive Revelation") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose any target. Reveal cards from the top of your library until you reveal a nonland card. " +
        "Explosive Revelation deals damage equal to that card's mana value to that permanent or player. " +
        "Put the nonland card into your hand and the rest on the bottom of your library in any order."

    spell {
        val t = target(Targets.Any)
        effect = Effects.Pipeline {
            val (nonland, revealed) = gatherUntilMatch(GameObjectFilter.Nonland)
            reveal(revealed)
            run(Effects.DealDamage(amount = DynamicAmounts.manaValueOf(nonland), target = t))
            val (toHandPile, rest) = filterSplit(revealed, GameObjectFilter.Nonland)
            toHand(toHandPile)
            toLibraryBottom(rest)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "143"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7a38cd0-2cd3-436d-bb44-79778d5808ad.jpg?1783941976"
        ruling("2010-06-15", "If the targeted permanent or player is an illegal target by the time Explosive Revelation resolves, the spell doesn't resolve. You won't reveal any cards from your library.")
        ruling("2010-06-15", "Once you start revealing cards from your library, it's too late for players to respond. If you target a creature, for example, its controller can't wait to see how much damage will be dealt to it before casting a damage prevention spell, activating a regeneration ability, sacrificing it for some benefit, or anything else. Any such actions must be done before Explosive Revelation starts to resolve.")
        ruling("2010-06-15", "If all the cards in your library are land cards, you'll reveal all of them, then arrange them in your library in whatever order you like. No damage is dealt.")
    }
}
