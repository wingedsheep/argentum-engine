package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EnergyStorm = card("Energy Storm") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Prevent all damage that would be dealt by instant and sorcery spells.\n" +
        "Creatures with flying don't untap during their controllers' untap steps."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    replacementEffect(
        PreventDamage(appliesTo = EventPattern.DamageEvent(source = GameObjectFilter.InstantOrSorcery))
    )

    staticAbility {
        ability = GrantKeyword(
            AbilityFlag.DOESNT_UNTAP.name,
            GroupFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Sandra Everingham"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/3955e358-4285-44e2-9e24-9804346a6e58.jpg?1783947525"
    }
}
