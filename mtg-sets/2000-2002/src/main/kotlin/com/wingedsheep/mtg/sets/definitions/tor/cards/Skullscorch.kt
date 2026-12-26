package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Skullscorch — Torment #114
 * {R}{R} · Sorcery
 *
 * Target player discards two cards at random unless that player has Skullscorch deal 4 damage to them.
 *
 * The targeted player chooses as the spell resolves. Choosing the damage is what stops the discard,
 * even if that damage is then prevented (CR 118.12, 118.12a).
 */
val Skullscorch = card("Skullscorch") {
    manaCost = "{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Target player discards two cards at random unless that player has Skullscorch deal 4 damage " +
        "to them."

    spell {
        val player = target(Targets.Player)
        effect = Effects.May(
            effect = Effects.DealDamage(4, player, damageSource = EffectTarget.Self),
            otherwise = Patterns.Hand.discardRandom(2, player),
            decisionMaker = player,
            prompt = "Have Skullscorch deal 4 damage to you? If you don't, you discard two cards at random.",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88f1343c-77bf-4f44-8226-fdfb2c2c7015.jpg?1783945145"
    }
}
