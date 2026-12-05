package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Dawnglare Invoker
 * {2}{W}
 * Creature — Kor Wizard
 * 2/1
 *
 * Flying
 * {8}: Tap all creatures target player controls.
 *
 * The invoker cycle's untapped `{8}` activation ([Costs.Mana] alone, repeatable at instant speed),
 * with Naya Charm's tap mode: a target player (self included) and [Patterns.Group.tapAll] over that
 * player's creatures.
 */
val DawnglareInvoker = card("Dawnglare Invoker") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Wizard"
    power = 2
    toughness = 1
    oracleText = "Flying\n{8}: Tap all creatures target player controls."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{8}")
        val player = target(Targets.Player)
        effect = Patterns.Group.tapAll(
            GroupFilter(GameObjectFilter.Creature.targetPlayerControls(player))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "16"
        artist = "Steve Argyle"
        flavorText = "\"What we knew as Emeria, Ula, and Cosi were not divine beings at all, but a cruel trick, and a grave error.\"\n—*The Invokers' Tales*"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e255235f-9e0c-44c0-b903-47af24d87d1f.jpg?1783942010"
    }
}
