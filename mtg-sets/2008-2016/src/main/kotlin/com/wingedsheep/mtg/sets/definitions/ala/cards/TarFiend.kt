package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

/**
 * Tar Fiend
 * {5}{B}
 * Creature — Elemental
 * 4/4
 * Devour 2 (As this creature enters, you may sacrifice any number of creatures. It enters with
 * twice that many +1/+1 counters on it.)
 * When this creature enters, target player discards a card for each creature it devoured.
 *
 * "Each creature it devoured" is [EntityNumericProperty.DevouredCount] on the Fiend itself — the
 * number of creatures sacrificed to its devour, not its +1/+1 counters — read the same way Marrow
 * Chomper reads it, so the count survives the Fiend leaving before the trigger resolves. Devouring
 * nothing still puts the trigger on the stack (it has a target), and it discards zero cards.
 */
val TarFiend = card("Tar Fiend") {
    manaCost = "{5}{B}"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "Devour 2 (As this creature enters, you may sacrifice any number of creatures. It enters with twice that many +1/+1 counters on it.)\n" +
        "When this creature enters, target player discards a card for each creature it devoured."

    keywords(Keyword.DEVOUR)
    keywordAbility(KeywordAbility.devour(2))

    replacementEffect(EntersWithDevour(multiplier = 2))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.Discard(
            DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.DevouredCount()),
            player
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa1903f8-2863-4203-9552-a75759fa8c94.jpg?1783942563"
    }
}
