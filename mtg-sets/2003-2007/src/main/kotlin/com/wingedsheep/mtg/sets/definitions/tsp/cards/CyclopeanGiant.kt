package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cyclopean Giant — Time Spiral #100
 * {2}{B}{B} · Creature — Zombie Giant · 4/2 · Common
 *
 * When this creature dies, target land becomes a Swamp. Exile this card.
 *
 * "Becomes a Swamp" has no duration and replaces the land's other land types and rules-text
 * abilities ([Effects.SetLandType] with [Duration.Permanent], as Thelonite Monk). The exile is part
 * of the same targeted ability, so an illegal target leaves the Giant in the graveyard; it moves
 * the card only from the graveyard, so a Giant that already left is not followed.
 */
val CyclopeanGiant = card("Cyclopean Giant") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Giant"
    power = 4
    toughness = 2
    oracleText = "When this creature dies, target land becomes a Swamp. Exile this card."

    triggeredAbility {
        trigger = Triggers.self.dies()
        val land = target(TargetFilter.Land)
        effect = Effects.SetLandType(landType = "Swamp", target = land, duration = Duration.Permanent) then
            Effects.Exile(EffectTarget.Self, fromZone = Zone.GRAVEYARD)
        description = "When this creature dies, target land becomes a Swamp. Exile this card."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "Mark Tedin"
        flavorText = "A tomb-eye may remain shut for centuries. It opens when it sees a world as twisted and hollow as the wretch beneath its lid."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fab6bc89-492a-46a4-90dc-95ae2e2bc483.jpg?1783943235"
        ruling("2006-09-25", "If the triggered ability doesn’t resolve (the targeted land becomes an illegal target, for example), Cyclopean Giant remains in the graveyard.")
        ruling("2006-09-25", "If a Vesuvan Shapeshifter that’s copying Cyclopean Giant is put into a graveyard, the Shapeshifter will be exiled when the ability resolves even though it’s not a Cyclopean Giant anymore.")
    }
}
