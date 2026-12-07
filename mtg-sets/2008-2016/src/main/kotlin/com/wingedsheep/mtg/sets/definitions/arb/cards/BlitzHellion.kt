package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Blitz Hellion — Alara Reborn #49
 * {3}{R}{G} · Creature — Hellion · 7/7
 * Trample, haste
 * At the beginning of the end step, this creature's owner shuffles it into their library.
 *
 * Same shape as `frf/cards/LightningShrieker.kt`: "the end step" is every end step, a card moved to a
 * library always lands in its owner's, and `fromZone = BATTLEFIELD` honours the ruling that nothing
 * happens (no shuffle) if it has left the battlefield by resolution.
 */
val BlitzHellion = card("Blitz Hellion") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Hellion"
    power = 7
    toughness = 7
    oracleText = "Trample, haste\n" +
        "At the beginning of the end step, this creature's owner shuffles it into their library."

    keywords(Keyword.TRAMPLE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.ShuffleIntoLibrary(EffectTarget.Self, fromZone = Zone.BATTLEFIELD)
        description = "At the beginning of the end step, this creature's owner shuffles it into their library."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Anthony S. Waters"
        flavorText = "Alarans commemorated its appearances with new holidays bearing names like the " +
            "Great Cataclysm and the Fall of Ilson Gate."
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b4a16be-ab3b-4020-9f26-631c0ee6730a.jpg?1783942431"
        ruling("2009-05-01", "Blitz Hellion's last ability triggers at the end of each turn in which it's on the battlefield. If it's not on the battlefield by the time this ability resolves, nothing happens. Blitz Hellion stays wherever it is, and its owner doesn't shuffle their library.")
    }
}
