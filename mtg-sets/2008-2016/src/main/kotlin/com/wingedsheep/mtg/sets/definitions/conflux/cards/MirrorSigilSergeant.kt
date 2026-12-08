package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Mirror-Sigil Sergeant
 * {5}{W}
 * Creature — Rhino Soldier
 * 4 / 4
 * Trample
 * At the beginning of your upkeep, if you control a blue permanent, you may create a token that's a
 * copy of this creature.
 *
 * The blue-permanent clause is Conflux's usual intervening-"if" (CR 603.4) — checked when the
 * upkeep begins and again on resolution — over `Permanent.withColor(BLUE)`, as on Sedraxis
 * Alchemist. "You may" is `optional = true`. [Effects.CreateTokenCopyOfSelf] copies the source's
 * copiable values, falling back to its last-known values if the Sergeant has left the battlefield
 * before the trigger resolves. Each token copy carries the same trigger, so the army grows.
 */
val MirrorSigilSergeant = card("Mirror-Sigil Sergeant") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Rhino Soldier"
    power = 4
    toughness = 4
    oracleText = "Trample\nAt the beginning of your upkeep, if you control a blue permanent, you may create a token that's a copy of this creature."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.BLUE))
        optional = true
        effect = Effects.CreateTokenCopyOfSelf()
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "12"
        artist = "Chris Rahn"
        flavorText = "\"If I had many lives, I would give them all for Bant.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e94b3eec-7420-45fa-8750-7f01028836d3.jpg?1783942492"
    }
}
