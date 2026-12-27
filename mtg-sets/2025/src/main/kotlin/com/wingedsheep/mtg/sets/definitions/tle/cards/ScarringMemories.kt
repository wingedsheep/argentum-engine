package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ScarringMemories = card("Scarring Memories") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery — Lesson"
    oracleText = "You may cast this spell as though it had flash if you control an attacking legendary creature.\n" +
        "Target opponent sacrifices a creature of their choice, discards a card, and loses 3 life."

    conditionalFlash = Conditions.YouControl(GameObjectFilter.Creature.legendary().attacking())

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Sacrifice(GameObjectFilter.Creature, target = t) then
            Effects.Discard(1, t) then
            Effects.LoseLife(3, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "111"
        artist = "Boell Oyino"
        flavorText = "Zuko's scar reminded him of the day he refused to fight his father, and the brutal lessons that followed."
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6fcab890-2ab0-4ab3-a8bb-884c836a253e.jpg?1783904823"
    }
}
