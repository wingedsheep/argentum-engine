package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cosi's Trickster
 * {U}
 * Creature — Merfolk Wizard
 * 1/1
 * Whenever an opponent shuffles their library, you may put a +1/+1 counter on this creature.
 *
 * The shuffle trigger is the one Psychic Surgery uses: it fires when a spell or ability makes an
 * opponent shuffle (fetchlands, tutors), never on the game-start or mulligan shuffles.
 */
val CosisTrickster = card("Cosi's Trickster") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 1
    oracleText = "Whenever an opponent shuffles their library, you may put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.anOpponent.shufflesLibrary()
        optional = true
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Igor Kieryluk"
        flavorText = "She watches the chaos created by the Roil, seeking strength in the patterns of anarchy."
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e1eb7372-481a-44a6-937d-21430ee02ff9.jpg?1783942165"
    }
}
