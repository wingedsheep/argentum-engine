package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Cytoshape = card("Cytoshape") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Instant"
    oracleText = "Choose a nonlegendary creature on the battlefield. Target creature becomes a copy of that " +
        "creature until end of turn."

    spell {
        val affected = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            // Not a target: the creature to copy is chosen on resolution.
            val chosen = chooseExactly(
                1,
                from = gather(GameObjectFilter.Creature.nonlegendary()),
                prompt = "Choose a nonlegendary creature to copy",
                useTargetingUI = true
            )
            ifNotEmpty(chosen) {
                run(
                    Effects.EachPermanentBecomesCopyOfTarget(
                        target = chosen.asTarget,
                        duration = Duration.EndOfTurn,
                        affected = affected
                    )
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108"
        artist = "Alan Pollack"
        flavorText = "\"Though highly effective at reshaping flesh, these specially bred cytoplasts leave the " +
            "subject reeking of omnibian mucus.\"\n—Simic research notes"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/758023cb-548a-4a98-a355-f5c6e9eab5ff.jpg?1783943404"
        ruling(
            "2006-05-01",
            "Only the creature that’s becoming a copy is targeted. The creature that it will copy isn’t chosen " +
                "until Cytoshape resolves."
        )
        ruling(
            "2006-05-01",
            "The creature copies the printed values of the chosen creature, plus any copy effects that have been " +
                "applied to it. It won’t copy counters on that creature. It won’t copy effects that have changed " +
                "the creature’s power, toughness, types, color, or so on."
        )
        ruling(
            "2006-05-01",
            "If the creature becomes a copy of a face-down creature, it will become a 2/2 creature with no name, " +
                "creature type, abilities, mana cost, or color. It will not become face-down and thus can’t be " +
                "turned face up."
        )
        ruling(
            "2006-05-01",
            "Effects that have already applied to the target creature will continue to apply to it. For example, " +
                "if Giant Growth had given it +3/+3 earlier in the turn, then Cytoshape makes it a copy of " +
                "Grizzly Bears, it will be a 5/5 Grizzly Bears."
        )
    }
}
