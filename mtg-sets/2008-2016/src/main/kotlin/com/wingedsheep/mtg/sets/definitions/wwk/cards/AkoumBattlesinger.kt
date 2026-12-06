package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Akoum Battlesinger
 * {1}{R}
 * Creature — Human Berserker Ally
 * 1/1
 * Haste
 * Whenever this creature or another Ally you control enters, you may have Ally creatures you control
 * get +1/+0 until end of turn.
 *
 * "This creature or another Ally you control" is exactly "an Ally you control" — the source is itself
 * an Ally — so the trigger is an Ally-filtered enters event that also fires on its own arrival. The
 * pump is [Patterns.Group.modifyStatsForAll] over the Ally creatures you control on resolution, gated
 * by the printed "you may" (`optional = true`).
 */
val AkoumBattlesinger = card("Akoum Battlesinger") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Berserker Ally"
    power = 1
    toughness = 1
    oracleText = "Haste\n" +
        "Whenever this creature or another Ally you control enters, you may have Ally creatures you control get +1/+0 until end of turn."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        effect = Patterns.Group.modifyStatsForAll(
            1, 0,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Ally").youControl())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "Adi Granov"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/031950b6-110f-4e20-b31b-afe5ffdd6086.jpg?1783942052"
    }
}
