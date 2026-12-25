package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Grotesque Hybrid — Torment #63
 * {4}{B} · Creature — Zombie · 3/3
 *
 * Whenever this creature deals combat damage to a creature, destroy that creature. It can't be
 * regenerated.
 * Discard a card: This creature gains flying and protection from green and from white until end of
 * turn.
 *
 * "That creature" is the damaged creature, not a target, so hexproof and protection don't stop the
 * destruction.
 */
val GrotesqueHybrid = card("Grotesque Hybrid") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature deals combat damage to a creature, destroy that creature. It can't be regenerated.\n" +
        "Discard a card: This creature gains flying and protection from green and from white until end of turn."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
        effect = Effects.Destroy(EffectTarget.TriggeringEntity, noRegenerate = true)
    }

    activatedAbility {
        cost = Costs.DiscardCard
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self) then
            Effects.GrantProtectionFromColor(Color.GREEN, EffectTarget.Self) then
            Effects.GrantProtectionFromColor(Color.WHITE, EffectTarget.Self)
        description = "Discard a card: This creature gains flying and protection from green and from white until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b063c3a-267f-4f22-be51-0a14880afc24.jpg?1783945156"
    }
}
