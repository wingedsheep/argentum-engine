package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Enigma Sphinx
 * {4}{W}{U}{B}
 * Artifact Creature — Sphinx
 * 5/4
 * Flying
 * When this creature is put into your graveyard from the battlefield, put it into your library third
 * from the top.
 * Cascade
 *
 * "Your graveyard" is ownership: a permanent always goes to its owner's graveyard (CR 400.3), so the
 * trigger is narrowed to a Sphinx its controller owns — one that dies under an opponent's control
 * lands in your graveyard, not theirs, and doesn't trigger. `positionFromTop` is 0-indexed, so 2 is
 * third from the top. [Keyword.CASCADE] is display-only; the cascade itself is the
 * `Triggers.self.isCast()` trigger feeding [Effects.Cascade] (as in `KathariRemnant.kt`).
 */
val EnigmaSphinx = card("Enigma Sphinx") {
    manaCost = "{4}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Artifact Creature — Sphinx"
    power = 5
    toughness = 4
    oracleText = "Flying\n" +
        "When this creature is put into your graveyard from the battlefield, put it into your library " +
        "third from the top.\n" +
        "Cascade (When you cast this spell, exile cards from the top of your library until you exile a " +
        "nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards " +
        "on the bottom in a random order.)"

    keywords(Keyword.FLYING, Keyword.CASCADE)

    triggeredAbility {
        trigger = Triggers.self.matching(GameObjectFilter.Any.ownedByYou()).dies()
        effect = Effects.Move(EffectTarget.Self, Zone.LIBRARY, fromZone = Zone.GRAVEYARD, positionFromTop = 2)
        description = "When this creature is put into your graveyard from the battlefield, put it into your " +
            "library third from the top."
    }

    // Cascade — the cast trigger the keyword abbreviates.
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Cascade
        description = "Cascade"
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fcfe9da-4c82-4476-8e83-24297fe5c176.jpg?1783942417"
    }
}
