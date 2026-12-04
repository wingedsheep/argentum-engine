package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Emerge Unscathed
 * {W}
 * Instant
 *
 * Target creature you control gains protection from the color of your choice until end of turn.
 * Rebound
 *
 * Authored to `oracle-assay compile`: [Effects.ChooseColorThen] over
 * [Effects.GrantProtectionFromChosenColor] bound to the single "creature you control" target, plus
 * the live [Keyword.REBOUND] (read by `StackResolver` on resolution). Same shape as Center Soul.
 */
val EmergeUnscathed = card("Emerge Unscathed") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target creature you control gains protection from the color of your choice until end of turn.\n" +
        "Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your " +
        "next upkeep, you may cast this card from exile without paying its mana cost.)"

    keywords(Keyword.REBOUND)

    spell {
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(creature))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "Steve Argyle"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c23013b-4202-45c1-a756-b9a8c5a9dc05.jpg?1783942009"
    }
}
