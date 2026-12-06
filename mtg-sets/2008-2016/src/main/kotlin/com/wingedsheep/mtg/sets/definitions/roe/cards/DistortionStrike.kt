package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Distortion Strike
 * {U}
 * Sorcery
 *
 * Target creature gets +1/+0 until end of turn and can't be blocked this turn.
 * Rebound
 *
 * "Can't be blocked this turn" from a resolved spell is a rules effect, not a granted ability: the
 * engine lowers the one-shot `CANT_BE_BLOCKED` grant to a `SetCantBeBlocked` floating effect, so the
 * creature stays unblockable even if it loses all abilities (2010-06-15 ruling).
 */
val DistortionStrike = card("Distortion Strike") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target creature gets +1/+0 until end of turn and can't be blocked this turn.\n" +
        "Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your next upkeep, you may cast this card from exile without paying its mana cost.)"

    keywords(Keyword.REBOUND)

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 0, t) then Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Goran Josic"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/315f1cf8-7bde-4592-a14e-ef9e2e3e7ac0.jpg?1783941998"
    }
}
