package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LokiTheDeceiver = card("Loki, the Deceiver") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — God Sorcerer Villain"
    power = 4
    toughness = 4
    oracleText = "Whenever Loki attacks, create a tapped and attacking token that's a copy of another target " +
        "Villain you control, except it isn't legendary and it's an Illusion in addition to its other " +
        "types. Sacrifice that token at the beginning of the next end step.\n" +
        "Whenever one or more Villains you control deal combat damage to a player, draw a card."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Villain").youControl()).other())
        effect = Effects.CreateTokenCopyOfTarget(
            target = t, tapped = true, attacking = true,
            attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
            removedSupertypes = setOf(Supertype.LEGENDARY),
            addedSubtypes = setOf(Subtype.ILLUSION),
            sacrificeAtStep = Step.END
        )
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Permanent.youControl().withSubtype("Villain")).dealCombatDamageToAPlayer()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "86"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0cd3d41-909b-4f20-a44b-db82807d10ae.jpg?1783903269"
    }
}
