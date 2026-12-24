package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Blink = card("Blink") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after IV.)\n" +
        "I, III — Choose target creature. Its owner shuffles it into their library, then investigates. " +
        "(They create a Clue token.)\n" +
        "II, IV — Create a 2/2 black Alien Angel artifact creature token with first strike, vigilance, and " +
        "\"Whenever an opponent casts a creature spell, this token isn't a creature until end of turn.\""

    sagaChapter(1) {
        val t = target(TargetFilter.Creature)
        effect = Effects.ShuffleIntoLibrary(t) then Effects.ForEachPlayer(Player.OwnerOf("target creature", t), Effects.Investigate())
    }

    sagaChapter(2) {
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Alien", "Angel"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.FIRST_STRIKE, Keyword.VIGILANCE),
            artifactToken = true,
            triggeredAbilities = listOf(TriggeredAbility.create(
                trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature),
                effect = Effects.BecomeArtifact(
                    EffectTarget.Self, subtypes = null, colors = null, loseAllAbilities = false, duration = Duration.EndOfTurn
                )
            )),
            imageUri = "https://cards.scryfall.io/normal/front/d/9/d928b9e7-2b21-4fd3-bb33-d69c0e91b415.jpg?1783914704"
        )
    }

    sagaChapter(3) {
        val t = target(TargetFilter.Creature)
        effect = Effects.ShuffleIntoLibrary(t) then Effects.ForEachPlayer(Player.OwnerOf("target creature", t), Effects.Investigate())
    }

    sagaChapter(4) {
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Alien", "Angel"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.FIRST_STRIKE, Keyword.VIGILANCE),
            artifactToken = true,
            triggeredAbilities = listOf(TriggeredAbility.create(
                trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature),
                effect = Effects.BecomeArtifact(
                    EffectTarget.Self, subtypes = null, colors = null, loseAllAbilities = false, duration = Duration.EndOfTurn
                )
            )),
            imageUri = "https://cards.scryfall.io/normal/front/d/9/d928b9e7-2b21-4fd3-bb33-d69c0e91b415.jpg?1783914704"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Colin Boyer"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/032adfbd-3898-410c-acf0-79b88f924520.jpg?1783914639"
        ruling("2023-10-13", "People often assume that Sagas are a strict progression from top to bottom, but actually, from a non-linear, non-subjective viewpoint, it's more like a big ball of wibbly wobbly, timey-wimey . . . stuff. That is, the rules support chapter abilities that appear to be out of order, like those on Blink. The first ability triggers when the first and third lore counters are added. The last ability triggers when the second and fourth lore counters are placed on it.")
        ruling("2023-10-13", "If an opponent casts a creature spell with flash while the token is attacking or blocking, the token is removed from combat because it stops being a creature. However, any creatures that it was blocking are still considered blocked.")
        ruling("2023-10-13", "As the triggered ability of the Alien Angel token resolves, it continues to be an artifact but will stop being both an Alien and an Angel until it becomes a creature again.")
    }
}
