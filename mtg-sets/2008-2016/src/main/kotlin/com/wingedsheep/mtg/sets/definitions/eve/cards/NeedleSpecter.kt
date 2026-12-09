package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Needle Specter
 * {1}{B}{B}
 * Creature — Specter
 * 1/1
 *
 * Flying
 * Wither (This deals damage to creatures in the form of -1/-1 counters.)
 * Whenever this creature deals combat damage to a player, that player discards that many cards.
 *
 * Dreamstealer's trigger: "that many" is the damage on the triggering event
 * (`triggerDamageAmount()`), not the creature's power, so pumps count the damage actually dealt.
 */
val NeedleSpecter = card("Needle Specter") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Specter"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "Whenever this creature deals combat damage to a player, that player discards that many cards."

    keywords(Keyword.FLYING, Keyword.WITHER)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Discard(
            DynamicAmounts.triggerDamageAmount(),
            EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21af9e72-fbaf-460a-a2eb-a09b925ebd9a.jpg?1783942687"
    }
}
