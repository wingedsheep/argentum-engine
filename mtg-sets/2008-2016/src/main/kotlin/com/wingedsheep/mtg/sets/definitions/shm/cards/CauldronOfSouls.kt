package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cauldron of Souls
 * {5}
 * Artifact
 *
 * {T}: Choose any number of target creatures. Each of those creatures gains persist until end of turn.
 *
 * - Cauldron Haze's shape on a repeatable `{T}` ability: zero or more targets (`unlimited = true`),
 *   and [Effects.ForEachTarget] grants persist until end of turn to each still-legal one. The grant
 *   lives on that object, so a creature persist returns is a new object without persist (2008-05-01
 *   ruling).
 */
val CauldronOfSouls = card("Cauldron of Souls") {
    manaCost = "{5}"
    typeLine = "Artifact"
    oracleText = "{T}: Choose any number of target creatures. Each of those creatures gains persist until end of turn. " +
        "(When it dies, if it had no -1/-1 counters on it, return it to the battlefield under its owner's " +
        "control with a -1/-1 counter on it.)"

    activatedAbility {
        cost = Costs.Tap
        targets(TargetFilter.Creature, unlimited = true)
        effect = Effects.ForEachTarget(
            Effects.GrantKeyword(Keyword.PERSIST, EffectTarget.ContextTarget(0)),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "248"
        artist = "Ron Brown"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c7546996-aa71-45f2-93df-3e1f61b252a9.jpg?1783942712"
        ruling("2008-05-01", "If a nontoken creature that gains persist this way is put into a graveyard, that card will be returned to the battlefield with a -1/-1 counter on it. However, because it's a new object with no relation to its previous existence, the returned creature will not have persist.")
    }
}
