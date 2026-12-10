package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Prismwake Merrow
 * {2}{U}
 * Creature — Merfolk Wizard
 * 2/1
 * Flash
 * When this creature enters, target permanent becomes the color or colors of your choice until end
 * of turn.
 *
 * The same recolor as Quickchange and Scuttlemutt, aimed at any permanent: the colors are chosen on
 * resolution ([Effects.ChooseColorsThen], any nonempty set) and [Effects.ChangeColorToChosen]
 * overwrites the target's colors in layer 5 until end of turn.
 */
val PrismwakeMerrow = card("Prismwake Merrow") {
    manaCost = "{2}{U}"
    typeLine = "Creature — Merfolk Wizard"
    power = 2
    toughness = 1
    oracleText = "Flash\nWhen this creature enters, target permanent becomes the color or colors of your choice until end of turn."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.ChooseColorsThen(Effects.ChangeColorToChosen(permanent))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Wayne England"
        flavorText = "\"Seeing is believing\" is a fact the merrows ruthlessly exploit in their dealings " +
            "with the other residents of Shadowmoor."
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d7ac836-07c9-469d-9ed0-4a0aab457e31.jpg?1783942759"
        ruling("2008-05-01", "An effect that changes a permanent's colors overwrites all its old colors unless it specifically says \"in addition to its other colors.\"")
        ruling("2008-05-01", "You can choose any single color or any combination of more than one color. You can't choose colorless.")
        ruling("2008-05-01", "This ability won't make an artifact stop being an artifact. It'll just be a colorful artifact.")
    }
}
