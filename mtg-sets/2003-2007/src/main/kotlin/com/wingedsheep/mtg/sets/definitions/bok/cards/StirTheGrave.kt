package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StirTheGrave = card("Stir the Grave") {
    manaCost = "{X}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return target creature card with mana value X or less from your graveyard to the battlefield."

    spell {
        val t = target(TargetFilter.CreatureInYourGraveyard.manaValueAtMostX())
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "85"
        artist = "Jim Nelson"
        flavorText = "\"Your lungs may not draw breath, but while your hands can grip a sword, you will be useful to me.\"\n—Nighteyes, nezumi necromancer"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/7287f68f-f2e2-4e6f-a772-29a629bb9ccd.jpg?1783944195"
    }
}
