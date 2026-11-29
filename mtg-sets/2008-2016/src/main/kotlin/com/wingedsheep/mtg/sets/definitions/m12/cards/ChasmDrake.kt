package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Chasm Drake
 * {4}{U}
 * Creature — Drake
 * 3 / 3
 *
 * Flying
 * Whenever this creature attacks, target creature you control gains flying until end of turn.
 */
val ChasmDrake = card("Chasm Drake") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    oracleText = "Flying\nWhenever this creature attacks, target creature you control gains flying until end of turn."
    power = 3
    toughness = 3

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.GrantKeyword(Keyword.FLYING, creature)
        description = "Whenever this creature attacks, target creature you control gains flying until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "Anthony Francisco"
        flavorText = "\"Once he's got you, hold on. Fall from a drake and you'll suffer much worse than a bruise.\"\n—Garl, drake trainer"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e7e246d-92f8-4e6e-89fc-991b888fc1e8.jpg"
    }
}
