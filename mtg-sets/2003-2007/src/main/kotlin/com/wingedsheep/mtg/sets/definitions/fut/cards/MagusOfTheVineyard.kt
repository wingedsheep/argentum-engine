package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Magus of the Vineyard — Future Sight #132 (canonical and earliest real-expansion printing)
 * {G} · Creature — Human Wizard · 1/1
 *
 * At the beginning of each player's first main phase, that player adds {G}{G}.
 *
 * Eladamri's Vineyard on a body, shaped like Blinkmoth Urn: the trigger watches every player's
 * precombat (first) main phase, and [Effects.ForEachPlayer] over [Player.TriggeringPlayer] rebinds
 * the effect controller so the {G}{G} lands in the active player's pool, even on an opponent's
 * turn. It is ordinary mana and empties as that main phase ends.
 */
val MagusOfTheVineyard = card("Magus of the Vineyard") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "At the beginning of each player's first main phase, that player adds {G}{G}."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.PRECOMBAT_MAIN)
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            listOf(Effects.AddMana(Color.GREEN, 2))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Jim Murray"
        flavorText = "Battered and beaten by years of salt and claw, he never ceased to walk, and to seed. " +
            "Only now, in this time of rebirth, do his seeds take root."
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03a9453c-09b2-4dbb-969a-369f5e78a90f.jpg?1783943098"
        ruling("2007-05-01", "This ability is not optional.")
    }
}
