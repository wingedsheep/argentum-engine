package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mirrorweave — Shadowmoor #143 (canonical printing; reprinted in C16)
 * {2}{W/U}{W/U} · Instant
 *
 * Each other creature becomes a copy of target nonlegendary creature until end of turn.
 *
 * [Effects.EachPermanentBecomesCopyOfTarget] over every creature on the battlefield, whoever
 * controls it, with `excludeTarget = true` for "each other" and `Duration.EndOfTurn` so cleanup
 * reverts the copies (two Mirrorweaves in one turn wear off together). The copy takes copiable
 * values only — printed values plus copy effects on the target, never its counters or pump
 * effects — and noncopy effects already on the affected creatures keep applying (rulings).
 */
val Mirrorweave = card("Mirrorweave") {
    manaCost = "{2}{W/U}{W/U}"
    typeLine = "Instant"
    oracleText = "Each other creature becomes a copy of target nonlegendary creature until end of turn."

    spell {
        val creature = target(TargetFilter(GameObjectFilter.Creature.nonlegendary()))
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = creature,
            filter = GroupFilter(GameObjectFilter.Creature),
            duration = Duration.EndOfTurn,
            excludeTarget = true,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Jim Pavelec"
        flavorText = "\"Those who are different are untrustworthy, unpredictable. Put your safety in the " +
            "hands of your own kind.\"\n—Bowen, Barrenton guardcaptain"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/dea002c6-d15f-4536-9349-92c77ae5021a.jpg?1783942736"
        ruling(
            "2008-05-01",
            "Each other creature copies the printed values of the targeted creature, plus any copy effects " +
                "that have been applied to that creature. They won't copy other effects that have changed the " +
                "targeted creature's power, toughness, types, color, or so on. They also won't copy counters on " +
                "the targeted creature (they'll each just retain the counters they already have).",
        )
        ruling(
            "2008-05-01",
            "Noncopy effects that have already applied to the other creatures will continue to apply to them. " +
                "For example, if Giant Growth had given one of them +3/+3 earlier in the turn, then Mirrorweave " +
                "made it a copy of Grizzly Bears, it will be a 5/5 Grizzly Bears.",
        )
        ruling(
            "2008-05-01",
            "If the targeted creature is a token, each other creature copies the original characteristics of " +
                "that token as stated by the effect that put it onto the battlefield. Those creatures don't " +
                "become tokens.",
        )
        ruling(
            "2008-05-01",
            "As the turn ends, the other creatures revert to what they were before. If two Mirrorweaves are " +
                "cast on the same turn, they'll both wear off at the same time.",
        )
    }
}
