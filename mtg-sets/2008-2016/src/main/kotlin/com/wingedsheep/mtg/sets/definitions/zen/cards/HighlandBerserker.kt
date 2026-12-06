package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Highland Berserker
 * {1}{R}
 * Creature — Human Berserker Ally
 * 2/1
 * Whenever this creature or another Ally you control enters, you may have Ally creatures you control
 * gain first strike until end of turn.
 *
 * Same shape as Akoum Battlesinger: an Ally-filtered enters trigger (fires on its own arrival too),
 * optional, granting first strike to the Ally creatures you control on resolution.
 */
val HighlandBerserker = card("Highland Berserker") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Berserker Ally"
    power = 2
    toughness = 1
    oracleText = "Whenever this creature or another Ally you control enters, you may have Ally creatures " +
        "you control gain first strike until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        effect = Patterns.Group.grantKeywordToAll(
            Keyword.FIRST_STRIKE,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Ally").youControl()),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "132"
        artist = "Chris Rahn"
        flavorText = "He gets paid by the axe."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3c22bf3-2ba6-4d8f-a2b8-a5d5e26f1316.jpg?1783942143"
    }
}
