package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeathCloud = card("Death Cloud") {
    manaCost = "{X}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player loses X life, discards X cards, sacrifices X creatures of their choice, then " +
        "sacrifices X lands of their choice."

    spell {
        effect = Effects.Pipeline {
            val x = DynamicAmounts.xValue()
            run(Effects.LoseLife(x, EffectTarget.PlayerRef(Player.Each)))
            discardTogether(Player.Each, x)

            // Finish each round of choices and sacrifices before gathering the next kind.
            for (kind in listOf(GameObjectFilter.Creature, GameObjectFilter.Land)) {
                val chosen = collectFrom(Player.ActivePlayerFirst) {
                    val pool = gather(CardSource.ControlledPermanents(Player.You, kind, forSacrifice = true))
                    chooseExactly(
                        x, pool, useTargetingUI = true,
                        prompt = "Choose ${kind.description}s to sacrifice"
                    )
                }
                sacrifice(chosen)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Stephen Tappin"
        flavorText = "The swarm's million wings stir the foulest of breezes."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97a0bfb9-859b-4fed-a1c4-1f0924715801.jpg?1783944444"
        ruling("2013-06-07", "If you control a permanent that’s a creature and a land, and you choose to sacrifice it as you sacrifice creatures, it won’t be on the battlefield when you sacrifice lands. You can’t sacrifice it again.")
    }
}
