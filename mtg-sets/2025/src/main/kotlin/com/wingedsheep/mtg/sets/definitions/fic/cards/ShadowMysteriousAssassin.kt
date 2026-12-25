package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShadowMysteriousAssassin = card("Shadow, Mysterious Assassin") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Assassin"
    power = 3
    toughness = 3
    oracleText = "Deathtouch\n" +
        "Throw — Whenever Shadow deals combat damage to a player, you may sacrifice another nonland " +
        "permanent. If you do, draw two cards and each opponent loses life equal to the mana value of the " +
        "sacrificed permanent."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val options = gather(GameObjectFilter.NonlandPermanent.youControl(), excludeSelf = true)
            val chosen = chooseUpTo(1, options, prompt = "You may sacrifice another nonland permanent", useTargetingUI = true)
            ifNotEmpty(chosen) {
                sacrifice(chosen)
                run(Effects.DrawCards(2))
                run(Effects.LoseLife(DynamicAmounts.manaValueOf(chosen.asTarget), EffectTarget.PlayerRef(Player.EachOpponent)))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Wisnu Tan"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f88d81d9-8ded-4c20-8237-2218046595fb.jpg?1783906358"
        ruling("2025-06-06", "If a permanent has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
        ruling("2025-06-06", "Use the mana value of the sacrificed permanent as it last existed on the battlefield to determine how much life each opponent loses.")
    }
}
