package com.wingedsheep.mtg.sets.definitions.lgn.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Caller of the Claw
 * {2}{G}
 * Creature — Elf
 * 2/2
 * Flash
 * When Caller of the Claw enters the battlefield, create a 2/2 green Bear creature
 * token for each nontoken creature put into your graveyard from the battlefield this turn.
 *
 * "Your graveyard" is its owner's, so the count is an owner filter over every seat's deaths: a
 * creature of yours an opponent controlled counts, and one of theirs you controlled doesn't.
 */
val CallerOfTheClaw = card("Caller of the Claw") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf"
    power = 2
    toughness = 2
    oracleText = "Flash\nWhen Caller of the Claw enters, create a 2/2 green Bear creature token for each nontoken creature put into your graveyard from the battlefield this turn."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            count = DynamicAmounts.creaturesDiedThisTurnMatching(GameObjectFilter.Creature.nontoken().ownedByYou()),
            power = 2,
            toughness = 2,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Bear"),
            imageUri = "https://cards.scryfall.io/normal/front/7/7/772dac39-269b-4a35-aad3-320279af833f.jpg?1675455454"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a073459e-1f00-47e0-a1b3-d30203aa35d1.jpg?1562927399"
    }
}
