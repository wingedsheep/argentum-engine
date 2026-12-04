package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Glint Hawk — Scars of Mirrodin #10
 * {W} · Creature — Bird · 2/2
 *
 * Flying
 * When this creature enters, sacrifice it unless you return an artifact you control to its
 * owner's hand.
 *
 * Faerie Impostor's / Drake Familiar's shape: the artifact is chosen as the trigger resolves and
 * paying is optional (2011-01-01 rulings).
 */
val GlintHawk = card("Glint Hawk") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 2
    toughness = 2
    oracleText = "Flying\nWhen this creature enters, sacrifice it unless you return an artifact you control to its owner's hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.ReturnToHand(filter = GameObjectFilter.Artifact),
            suffer = SacrificeSelfEffect
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Dave Allsop"
        flavorText = "Its eyes burned nearly blind by the Whitesun, it hunts by metallic gleam."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/284c4710-4183-4743-9c8b-515cc98cbbb8.jpg?1783941745"
        ruling(
            "2011-01-01",
            "You may choose to sacrifice Glint Hawk as its triggered ability resolves even if you control an artifact."
        )
        ruling(
            "2011-01-01",
            "You choose which artifact to return to its owner's hand as the triggered ability resolves. If you control no artifacts at that time, you must sacrifice Glint Hawk. Although players can respond to the ability, once it starts to resolve and you choose an artifact you control to return to its owner's hand, it's too late for players to respond."
        )
    }
}
