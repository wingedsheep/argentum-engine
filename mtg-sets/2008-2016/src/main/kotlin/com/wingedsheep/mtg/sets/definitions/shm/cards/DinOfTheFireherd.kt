package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Din of the Fireherd — Shadowmoor #184
 * {5}{B/R}{B/R}{B/R} · Sorcery
 *
 * Create a 5/5 black and red Elemental creature token. Target opponent sacrifices a creature of
 * their choice for each black creature you control, then sacrifices a land of their choice for each
 * red creature you control.
 *
 * The parts happen in order, so both counts are read at resolution after the token exists — the
 * black-and-red Elemental counts toward each (ruling 2008-05-01). The counts are battlefield
 * aggregates over projected colours, so a colour-changing effect on one of your creatures is seen.
 * An illegal target opponent fizzles the whole spell, token included.
 */
val DinOfTheFireherd = card("Din of the Fireherd") {
    manaCost = "{5}{B/R}{B/R}{B/R}"
    colorIdentity = "BR"
    typeLine = "Sorcery"
    oracleText = "Create a 5/5 black and red Elemental creature token. Target opponent sacrifices a " +
        "creature of their choice for each black creature you control, then sacrifices a land of " +
        "their choice for each red creature you control."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.CreateToken(
            power = 5,
            toughness = 5,
            colors = setOf(Color.BLACK, Color.RED),
            creatureTypes = setOf("Elemental"),
            imageUri = "https://cards.scryfall.io/normal/front/0/c/0c5afb0a-a158-4995-881e-eae0f20805a6.jpg?1783942698"
        ) then Effects.Sacrifice(
            filter = GameObjectFilter.Creature,
            count = DynamicAmounts.battlefield(
                Player.You,
                GameObjectFilter.Creature.withColor(Color.BLACK)
            ).count(),
            target = opponent
        ) then Effects.Sacrifice(
            filter = GameObjectFilter.Land,
            count = DynamicAmounts.battlefield(
                Player.You,
                GameObjectFilter.Creature.withColor(Color.RED)
            ).count(),
            target = opponent
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "184"
        artist = "Dave Dorman"
        flavorText = "Vengeance in stampede form."
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bde655f-9f49-42f8-a168-9cbca0592bb8.jpg?1783942728"
        ruling("2008-05-01", "The parts of the spell happen in order. When determining how many black creatures and how many red creatures you control, keep in mind that you just put a creature onto the battlefield that's black and red.")
        ruling("2008-05-01", "If the targeted opponent becomes an illegal target, the entire spell doesn't resolve. You won't get a token.")
    }
}
