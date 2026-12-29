package com.wingedsheep.mtg.sets.definitions.spm.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Rhino's Rampage — {R/G}
 * Sorcery
 *
 * Target creature you control gets +1/+0 until end of turn. It fights target creature an opponent
 * controls. When excess damage is dealt to the creature an opponent controls this way, destroy up
 * to one target noncreature artifact with mana value 3 or less.
 *
 * Modeling notes:
 *  - A single cast-time "target creature you control" ([yourCreature]) is both the +1/+0 recipient
 *    ([Effects.ModifyStats], default end-of-turn) and the fight's first participant, matching
 *    "Target creature ... gets +1/+0 ... It fights ...". The pump runs first so its +1 power is in
 *    the projected state the fight reads. "target creature an opponent controls" is the second,
 *    independent cast-time target.
 *  - The fight ([Effects.Fight]) stores the excess damage (CR 120.4a) it deals **to the opponent's
 *    creature** into the pipeline number `excess` via `excessDamageVariable` — the same capture The
 *    Last Agni Kai uses. `excess` stays 0 when the fought creature is dealt only lethal/sub-lethal
 *    damage (or has died to another effect first).
 *  - "When excess damage is dealt ... this way" is a reflexive trigger (CR 603.12), raised only when
 *    `excess >= 1`: it goes on the stack with its own "up to one" target, so players can respond to it.
 */
val RhinosRampage = card("Rhino's Rampage") {
    manaCost = "{R/G}"
    colorIdentity = "RG"
    typeLine = "Sorcery"
    oracleText = "Target creature you control gets +1/+0 until end of turn. It fights target " +
        "creature an opponent controls. When excess damage is dealt to the creature an opponent " +
        "controls this way, destroy up to one target noncreature artifact with mana value 3 or less."

    spell {
        val yourCreature = target(TargetFilter.CreatureYouControl)
        val theirCreature = target(TargetFilter.CreatureOpponentControls)

        effect = Effects.Pipeline {
            run(Effects.ModifyStats(1, 0, yourCreature))
            val excess = runStoringNumber { Effects.Fight(yourCreature, theirCreature, excessDamageVariable = it) }
            run(Effects.If(
                condition = Conditions.CompareAmounts(
                    excess.amount,
                    ComparisonOperator.GTE,
                    1,
                ),
                then = Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                    val artifact = target(
                        TargetFilter(GameObjectFilter.Artifact.notCreature().manaValueAtMost(3)),
                        optional = true,
                    )
                    effect = Effects.Destroy(artifact)
                },
                descriptionOverride = "When excess damage is dealt to the creature an opponent " +
                    "controls this way, destroy up to one target noncreature artifact with " +
                    "mana value 3 or less.",
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Nino Is"
        flavorText = "Spider-Man wasn't looking to fight, but that was all Rhino wanted."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f668817c-1cab-44c5-b6a8-95113e480d5e.jpg?1783905314"
    }
}
