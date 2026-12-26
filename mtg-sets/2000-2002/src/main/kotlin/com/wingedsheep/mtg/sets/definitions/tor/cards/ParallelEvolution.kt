package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Parallel Evolution — Torment #136
 * {3}{G}{G} · Sorcery
 *
 * For each creature token on the battlefield, its controller creates a token that's a copy of that
 * creature.
 * Flashback {4}{G}{G}{G}
 *
 * Each token's controller creates the copy, so they own it as well (CR 111.2). All the copies are
 * created at once: none of them is copied in turn, and none changes how the others are created.
 */
val ParallelEvolution = card("Parallel Evolution") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "For each creature token on the battlefield, its controller creates a token that's a copy " +
        "of that creature.\n" +
        "Flashback {4}{G}{G}{G} (You may cast this card from your graveyard for its flashback cost. " +
        "Then exile it.)"

    spell {
        effect = Effects.ForEachInGroup(
            filter = GroupFilter(GameObjectFilter.Creature.token()),
            effect = Effects.CreateTokenCopyOfTarget(
                target = EffectTarget.IterationEntity,
                controller = EffectTarget.PlayerRef(Player.ControllerOfIterationEntity),
            ),
        )
    }

    keywordAbility(KeywordAbility.flashback("{4}{G}{G}{G}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "136"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73cce010-a8e7-477b-9179-bbad38aa6438.jpg?1783945140"
        ruling(
            "2021-03-19",
            "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or " +
                "leaves the stack in some other way."
        )
        ruling(
            "2021-03-19",
            "You can cast a spell using flashback even if it was somehow put into your graveyard without having " +
                "been cast."
        )
    }
}
