package com.wingedsheep.mtg.sets.definitions.sld.cards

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

val JawsRelentlessPredator = card("Jaws, Relentless Predator") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Shark"
    power = 5
    toughness = 5
    oracleText = "Trample, haste\n" +
        "Whenever Jaws deals combat damage to a player, create that many Blood tokens. (They're artifacts with \"{1}, {T}, Discard a card, Sacrifice this token: Draw a card.\")\n" +
        "Whenever a noncreature artifact is sacrificed or destroyed, Jaws deals 1 damage to each opponent."

    keywords(Keyword.TRAMPLE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateBlood(DynamicAmounts.triggerDamageAmount())
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact and GameObjectFilter.Noncreature)
            .leaves(sacrificedOrDestroyed = true)
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent))
        description = "Whenever a noncreature artifact is sacrificed or destroyed, Jaws deals 1 damage to each opponent."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2175"
        artist = "Stephen Andrade"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6d16a9e-98c0-46e0-987c-f0de0915a204.jpg?1791470750"
    }
}
