package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Hellspark Elemental
 * {1}{R}
 * Creature — Elemental
 * 3/1
 * Trample, haste
 * At the beginning of the end step, sacrifice this creature.
 * Unearth {1}{R}
 *
 * "The end step" is every end step, not only its controller's — the Ball Lightning trigger.
 * Sacrificed while unearthed, the unearth leave-the-battlefield replacement exiles it instead.
 */
val HellsparkElemental = card("Hellspark Elemental") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 1
    oracleText = "Trample, haste\n" +
        "At the beginning of the end step, sacrifice this creature.\n" +
        "Unearth {1}{R} ({1}{R}: Return this card from your graveyard to the battlefield. It gains " +
        "haste. Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    keywords(Keyword.TRAMPLE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = SacrificeSelfEffect
    }

    unearth("{1}{R}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "65"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/256a861a-c488-4834-a419-5bd1eeba6873.jpg?1783942479"
    }
}
