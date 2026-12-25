package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SinsOfTheFather = card("Sins of the Father") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Each opponent sacrifices a nontoken creature of their choice.\n" +
        "II — For each opponent, you create a 2/1 red Klingon Warrior creature token with haste.\n" +
        "III — Exile target player's graveyard. Each opponent loses life equal to the number of creature " +
        "cards exiled this way."

    sagaChapter(1) {
        effect = Effects.Sacrifice(GameObjectFilter.Creature.nontoken(), 1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    sagaChapter(2) {
        effect = Effects.CreateToken(
            power = 2, toughness = 1, count = DynamicAmounts.playerCount(),
            creatureTypes = setOf("Klingon", "Warrior"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.HASTE),
            imageUri = "https://cards.scryfall.io/normal/front/b/7/b7897f31-509e-4099-b9b4-c6214b80f29d.jpg?1793364577"
        )
    }

    sagaChapter(3) {
        target(Targets.Player)
        effect = Effects.Pipeline {
            val yard = gather(Zone.GRAVEYARD, Player.TargetPlayer)
            val exiled = moveTracked(yard, CardDestination.ToZone(Zone.EXILE))
            val creatures = filter(exiled, GameObjectFilter.Creature)
            run(Effects.LoseLife(creatures.count, EffectTarget.PlayerRef(Player.EachOpponent)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Peter Diamond"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebd459db-bde4-4410-b0f4-4ef6bffd956b.jpg?1793197425"
    }
}
