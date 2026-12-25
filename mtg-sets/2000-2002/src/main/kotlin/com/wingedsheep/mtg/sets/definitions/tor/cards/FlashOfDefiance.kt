package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Flash of Defiance — Torment #99
 * {1}{R} · Sorcery
 *
 * Green creatures and white creatures can't block this turn.
 * Flashback—{1}{R}, Pay 3 life.
 *
 * The restriction changes the rules of the game rather than any creature's characteristics, so it also
 * covers creatures that enter or become green or white later in the turn (CR 611.2c).
 */
val FlashOfDefiance = card("Flash of Defiance") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Green creatures and white creatures can't block this turn.\n" +
        "Flashback—{1}{R}, Pay 3 life. (You may cast this card " +
        "from your graveyard for its flashback cost. Then exile it.)"

    spell {
        effect = Effects.CantBlockGroup(
            GroupFilter(GameObjectFilter.Creature.withAnyColor(Color.GREEN, Color.WHITE))
        )
    }

    keywordAbility(KeywordAbility.flashback("{1}{R}", Costs.additional.PayLife(3)))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "99"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e550776-b806-4f66-8aab-e6a5dac6d5cc.jpg?1783945148"
    }
}
