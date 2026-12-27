package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Warren Weirding — Morningtide #82
 * {1}{B} · Kindred Sorcery — Goblin
 *
 * Target player sacrifices a creature of their choice. If a Goblin is sacrificed this way, that
 * player creates two 1/1 black Goblin Rogue creature tokens, and those tokens gain haste until end
 * of turn.
 *
 * The edict records a last-known snapshot of what it sacrificed (CR 608.2h), so "if a Goblin is
 * sacrificed this way" reads the creature's subtypes as it last existed on the battlefield —
 * changelings and type-granting effects included, and never those of a creature sacrificed to cast
 * the spell (casualty). The tokens go to the targeted player
 * (`controller = player`), and the haste grant iterates exactly the tokens just created.
 *
 * Originally printed as "Tribal Sorcery"; the type was renamed to Kindred (2024).
 */
val WarrenWeirding = card("Warren Weirding") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Kindred Sorcery — Goblin"
    oracleText = "Target player sacrifices a creature of their choice. If a Goblin is sacrificed this " +
        "way, that player creates two 1/1 black Goblin Rogue creature tokens, and those tokens gain " +
        "haste until end of turn."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline(
            descriptionOverride = "Target player sacrifices a creature of their choice. If a Goblin is sacrificed " +
                "this way, that player creates two 1/1 black Goblin Rogue creature tokens, and those tokens gain " +
                "haste until end of turn"
        ) {
            val sacrificed = sacrificing(Effects.Sacrifice(GameObjectFilter.Creature, 1, player))
            run(Effects.If(
                sacrificed.matches(GameObjectFilter.Any.withSubtype(Subtype.GOBLIN)),
                Effects.CreateToken(
                    count = 2,
                    power = 1,
                    toughness = 1,
                    colors = setOf(Color.BLACK),
                    creatureTypes = setOf("Goblin", "Rogue"),
                    controller = player,
                    imageUri = "https://cards.scryfall.io/normal/front/f/4/f44d5271-5d10-46b2-9ba2-5788d99de2e6.jpg?1783942839"
                ) then Effects.ForEachInCollection(
                    CollectionSlot.CreatedTokens,
                    Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)
                )
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "Matt Cavotta"
        flavorText = "\"And that's when it was discovered that boggarts have just half a brain.\"\n" +
            "—*The Book of Other Folk*"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0c1288b-5515-497f-b15d-520a29322f5b.jpg?1783942788"
    }
}
