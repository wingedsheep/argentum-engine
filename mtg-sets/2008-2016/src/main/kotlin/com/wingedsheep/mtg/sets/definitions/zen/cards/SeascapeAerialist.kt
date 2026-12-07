package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Seascape Aerialist
 * {4}{U}
 * Creature — Merfolk Wizard Ally
 * 2/3
 * Whenever this creature or another Ally you control enters, you may have Ally creatures you control
 * gain flying until end of turn.
 *
 * Same shape as Highland Berserker: an Ally-filtered enters trigger (fires on its own arrival too),
 * optional, granting flying to the Ally creatures you control on resolution.
 */
val SeascapeAerialist = card("Seascape Aerialist") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard Ally"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature or another Ally you control enters, you may have Ally creatures " +
        "you control gain flying until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        effect = Patterns.Group.grantKeywordToAll(
            Keyword.FLYING,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Ally").youControl()),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "64"
        artist = "Andrew Robinson"
        flavorText = "\"The sky is like another sea. It teems with currents, life, and endless possibility.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/6/3690efc8-de2b-4476-87da-d8ed9572dc84.jpg?1783942161"
    }
}
