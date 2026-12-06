package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dormant Gomazoa — Rise of the Eldrazi #62
 * {1}{U}{U}
 * Creature — Jellyfish
 * 5/5
 * Flying
 * This creature enters tapped.
 * This creature doesn't untap during your untap step.
 * Whenever you become the target of a spell, you may untap this creature.
 *
 * The trigger is the player-only becomes-target wording (`Triggers.you.becomesTarget`) narrowed to
 * spells: abilities never wake it, and a spell you control targeting you does (rulings).
 */
val DormantGomazoa = card("Dormant Gomazoa") {
    manaCost = "{1}{U}{U}"
    typeLine = "Creature — Jellyfish"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "This creature enters tapped.\n" +
        "This creature doesn't untap during your untap step.\n" +
        "Whenever you become the target of a spell, you may untap this creature."

    keywords(Keyword.FLYING)

    replacementEffect(EntersTapped())

    flags(AbilityFlag.DOESNT_UNTAP)

    triggeredAbility {
        trigger = Triggers.you.becomesTarget(spellsOnly = true)
        effect = Effects.May(Effects.Untap(EffectTarget.Self))
        description = "Whenever you become the target of a spell, you may untap this creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/131d2925-d87c-415f-aa84-97f14030624e.jpg?1783941998"
        ruling(
            "2010-06-15",
            "Dormant Gomazoa's last ability triggers when you become the target of any spell, including " +
                "one you control. It doesn't matter who else or what else the spell targets."
        )
        ruling(
            "2010-06-15",
            "Dormant Gomazoa's last ability won't trigger when you become the target of an ability."
        )
    }
}
