package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Marshaling Cry
 * {1}{W}{W}
 * Sorcery
 *
 * Creatures you control get +1/+1 and gain vigilance until end of turn.
 * Cycling {2} ({2}, Discard this card: Draw a card.)
 * Flashback {3}{W} (You may cast this card from your graveyard for its flashback cost. Then exile it.)
 */
val MarshalingCry = card("Marshaling Cry") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Creatures you control get +1/+1 and gain vigilance until end of turn.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)\n" +
        "Flashback {3}{W} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl()),
            Effects.ModifyStats(1, 1, EffectTarget.IterationEntity) then
                Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.IterationEntity)
        )
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    keywordAbility(KeywordAbility.flashback("{3}{W}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "Vance Kovacs"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/920d7f7e-8df3-4465-be07-83cb340cffc1.jpg"
    }
}
