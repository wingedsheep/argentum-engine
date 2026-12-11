package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Fendeep Summoner — Morningtide #61 (canonical printing)
 * {4}{B} · Creature — Treefolk Shaman · 3/5
 *
 * {T}: Up to two target Swamps each become 3/5 Treefolk Warrior creatures in addition to their
 * other types until end of turn.
 *
 * Anthousa, Setessan Hero's "up to N target lands each become" shape: optional targets fanned out
 * with `ForEachTarget` + `BecomeCreature`. "In addition to their other types" is `BecomeCreature`'s
 * default — LAND and the Swamp subtype stay, so an animated Swamp still taps for {B}, and colors
 * are left alone (ruling). Any Swamp is a legal target, including an opponent's.
 */
val FendeepSummoner = card("Fendeep Summoner") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Treefolk Shaman"
    power = 3
    toughness = 5
    oracleText = "{T}: Up to two target Swamps each become 3/5 Treefolk Warrior creatures in addition " +
        "to their other types until end of turn."

    activatedAbility {
        cost = Costs.Tap
        targets(TargetFilter(GameObjectFilter.Land.withSubtype(Subtype.SWAMP)), count = 2, optional = true)
        effect = Effects.ForEachTarget(
            Effects.BecomeCreature(
                target = EffectTarget.ContextTarget(0),
                power = 3,
                toughness = 5,
                creatureTypes = setOf("Treefolk", "Warrior"),
                duration = Duration.EndOfTurn,
            )
        )
        description = "{T}: Up to two target Swamps each become 3/5 Treefolk Warrior creatures in " +
            "addition to their other types until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Jesper Ejsing"
        flavorText = "\"What is drowned is not forgotten. I will fulfill my oath. Come back to me, my " +
            "brethren, as I have come back for you.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10fb2b62-eea7-469f-b237-fdce20b8bdcf.jpg?1783942793"
        ruling("2008-04-01", "You may target zero, one, or two Swamps with this ability.")
        ruling("2008-04-01", "A Swamp affected by this ability is still a land, still a Swamp, and may still be tapped for black mana. If it had any other card types or subtypes, it retains those as well. This ability doesn't affect the permanent's colors, if any.")
        ruling("2008-04-01", "A Swamp affected by this ability is subject to the \"summoning sickness\" rule: If its controller hasn't continuously controlled it since the beginning of their most recent turn, it can't attack or be tapped for mana (or use any other {T} abilities).")
    }
}
