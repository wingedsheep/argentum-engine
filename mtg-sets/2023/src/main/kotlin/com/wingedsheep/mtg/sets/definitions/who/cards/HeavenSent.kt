package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HeavenSent = card("Heaven Sent") {
    manaCost = "{U}{R}"
    colorIdentity = "UR"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I, II — Investigate.\n" +
        "III — This Saga deals 1 damage to each opponent. Then if an opponent has 0 or less life, draw " +
        "seven cards. Otherwise, exile this Saga and you may cast it this turn."

    sagaChapter(1) {
        effect = Effects.Investigate()
    }

    sagaChapter(2) {
        effect = Effects.Investigate()
    }

    sagaChapter(3) {
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent)) then
            Effects.If(
                Conditions.AnOpponentLifeAtMost(0),
                Effects.DrawCards(7),
                Effects.Pipeline {
                    val saga = gather(GameObjectFilter.Permanent.sourceItself())
                    exile(saga)
                    run(Effects.GrantMayPlayFromExile(saga.key))
                }
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "134"
        artist = "BBC Studios & Robert Cornelius"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e14692f-f1c3-4d7f-8baf-3248621e36fb.jpg?1783914635"
    }
}
