package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Viridian Corrupter — Mirrodin Besieged #94
 * {1}{G}{G} · Creature — Phyrexian Elf Shaman · 2/2
 *
 * Infect
 * When this creature enters, destroy target artifact.
 */
val ViridianCorrupter = card("Viridian Corrupter") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Elf Shaman"
    power = 2
    toughness = 2
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "When this creature enters, destroy target artifact."

    keywords(Keyword.INFECT)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cc13aee-5a74-4dab-a6af-7dc31255981d.jpg?1783941371"
        ruling(
            "2011-06-01",
            "If there are no artifacts on the battlefield when Viridian Corrupter enters the battlefield, " +
                "its enters-the-battlefield does nothing. Viridian Corrupter will simply enter the battlefield."
        )
        ruling(
            "2011-06-01",
            "The enters-the-battlefield ability is not optional. You must target an artifact you control " +
                "if there are no other artifacts on the battlefield."
        )
    }
}
