package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Pentarch Paladin — Time Spiral #32
 * {2}{W}{W}{W} · Creature — Human Knight · 3/3 · Rare
 *
 * Flanking
 * As this creature enters, choose a color.
 * {W}{W}, {T}: Destroy target permanent of the chosen color.
 *
 * The target filter compares the permanent's current colors with the color recorded on this
 * creature, both when targeting and on resolution. If this creature leaves first, the color it
 * had chosen is read from its last-known information.
 */
val PentarchPaladin = card("Pentarch Paladin") {
    manaCost = "{2}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 3
    toughness = 3
    oracleText = "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets -1/-1 until end of turn.)\n" +
        "As this creature enters, choose a color.\n" +
        "{W}{W}, {T}: Destroy target permanent of the chosen color."

    keywords(Keyword.FLANKING)

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}{W}"), Costs.Tap)
        val permanent = target(TargetFilter(GameObjectFilter.Permanent.sharingChosenColorWithSource()))
        effect = Effects.Destroy(permanent)
        description = "{W}{W}, {T}: Destroy target permanent of the chosen color."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ced01039-e19f-466b-bbc6-9bcb8d3ae845.jpg?1783943252"
    }
}
