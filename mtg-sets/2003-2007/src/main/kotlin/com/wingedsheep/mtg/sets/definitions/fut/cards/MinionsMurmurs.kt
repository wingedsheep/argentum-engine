package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Minions' Murmurs
 * {2}{B}{B}
 * Sorcery
 *
 * You draw X cards and you lose X life, where X is the number of creatures you control.
 */
val MinionsMurmurs = card("Minions' Murmurs") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "You draw X cards and you lose X life, where X is the number of creatures you control."

    spell {
        effect = Effects.DrawCards(DynamicAmounts.creaturesYouControl()) then
            Effects.LoseLife(DynamicAmounts.creaturesYouControl(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "71"
        artist = "Nils Hamm"
        flavorText = "\"They are quick to offer advice, those whose mistakes doomed them to undeath. How can I not listen to the wisdom of failure?\"\n—Ratadrabik of Urborg"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6438a3b-6acb-4b49-8a46-9db80811d17c.jpg"
    }
}
