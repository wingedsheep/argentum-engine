package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Desecrated Earth — Zendikar #86 (canonical printing)
 * {4}{B} · Sorcery
 *
 * Destroy target land. Its controller discards a card.
 *
 * "Its controller" is the destroyed land's last-known controller, who picks the card from their own
 * hand — the same composition as Assassin's Strike. If the land is an illegal target on resolution,
 * the spell doesn't resolve and no one discards.
 */
val DesecratedEarth = card("Desecrated Earth") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target land. Its controller discards a card."

    spell {
        val t = target(TargetFilter.Land)
        effect = Effects.Destroy(t) then Effects.Discard(1, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "Daarken"
        flavorText = "\"The land is swollen with mana, cursed relics, and secrets. If you puncture it, " +
            "you never know what will burst out.\"\n—Javad Nasrin, Ondu relic hunter"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f05e478-8712-41de-94af-ecb90432e562.jpg?1783942155"
        ruling(
            "2009-10-01",
            "If the targeted land is an illegal target by the time Desecrated Earth resolves, the entire " +
                "spell doesn't resolve. No one discards a card."
        )
    }
}
