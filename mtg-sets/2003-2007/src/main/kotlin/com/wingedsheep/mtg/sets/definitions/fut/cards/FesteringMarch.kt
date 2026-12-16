package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Festering March
 * {3}{B}{B}
 * Sorcery
 * Creatures your opponents control get -1/-1 until end of turn. Exile Festering March with three
 * time counters on it.
 * Suspend 3—{2}{B}
 *
 * The shrink is Cower in Fear's shape (each creature an opponent controls as the spell resolves);
 * the spell then exiles itself suspended with three time counters, so it recurs every few turns.
 */
val FesteringMarch = card("Festering March") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Creatures your opponents control get -1/-1 until end of turn. Exile Festering March with " +
        "three time counters on it.\n" +
        "Suspend 3—{2}{B} (Rather than cast this card from your hand, you may pay {2}{B} and exile it with " +
        "three time counters on it. At the beginning of your upkeep, remove a time counter. When the last is " +
        "removed, you may cast it without paying its mana cost.)"

    keywordAbility(KeywordAbility.suspend("{2}{B}", 3))

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesOpponentsControl,
            Effects.ModifyStats(-1, -1, EffectTarget.IterationEntity)
        )
        selfExile(timeCounters = 3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "65"
        artist = "Brandon Kitkouski"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c34e6aa-0414-45ba-b6eb-1ac4255d7de8.jpg?1783943115"
    }
}
