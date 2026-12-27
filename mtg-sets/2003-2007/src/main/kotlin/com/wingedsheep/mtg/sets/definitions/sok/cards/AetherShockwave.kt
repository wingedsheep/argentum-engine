package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AetherShockwave = card("Aether Shockwave") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Tap all Spirits.\n" +
        "• Tap all non-Spirit creatures."

    spell {
        effect = ModalEffect.chooseOne(
            Mode.noTarget(
                Patterns.Group.tapAll(GroupFilter(GameObjectFilter.Permanent.withSubtype("Spirit"))),
                "Tap all Spirits"
            ),
            Mode.noTarget(
                Patterns.Group.tapAll(GroupFilter(GameObjectFilter.Creature.notSubtype(Subtype("Spirit")))),
                "Tap all non-Spirit creatures"
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "1"
        artist = "Stephen Tappin"
        flavorText = "\"The strain upon the veil between worlds began to show near the end of the Kami War. Strange happenings that neither side could control lashed out across Kamigawa.\"\n—*Observations of the Kami War*"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/8214d2e9-5aa1-42a7-8f1a-f4eaa2def1b1.jpg?1783944173"
        ruling("2005-06-01", "You choose the mode on announcement.")
    }
}
