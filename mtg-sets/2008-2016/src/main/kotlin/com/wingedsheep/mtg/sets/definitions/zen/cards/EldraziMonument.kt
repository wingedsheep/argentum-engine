package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Eldrazi Monument — Zendikar #199
 * {5} · Artifact · Mythic
 *
 * Creatures you control get +1/+1 and have flying and indestructible.
 * At the beginning of your upkeep, sacrifice a creature. If you can't, sacrifice this artifact.
 *
 * The "if you can't" fork is the Lord of the Pit / Rust Elemental shape: you must sacrifice a
 * creature if one can be (indestructible doesn't stop sacrifice), and only when none was is the
 * Monument itself sacrificed.
 */
val EldraziMonument = card("Eldrazi Monument") {
    manaCost = "{5}"
    typeLine = "Artifact"
    oracleText = "Creatures you control get +1/+1 and have flying and indestructible.\n" +
        "At the beginning of your upkeep, sacrifice a creature. If you can't, sacrifice this artifact."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter.AllCreaturesYouControl
        )
    }
    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.AllCreaturesYouControl)
    }
    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter.AllCreaturesYouControl)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.IfYouDo(
            action = Effects.SacrificeOwn(GameObjectFilter.Creature),
            then = Effects.Nothing,
            otherwise = Effects.SacrificeTarget(EffectTarget.Self),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
        )
        description = "At the beginning of your upkeep, sacrifice a creature. " +
            "If you can't, sacrifice this artifact."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "199"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa9f4169-8c49-41f4-9e01-20de06ca4ad9.jpg?1783942127"
        ruling("2013-07-01", "Lethal damage and effects that say \"destroy\" won't cause a creature with indestructible to be put into the graveyard. However, a creature with indestructible can be put into the graveyard for a number of reasons. The most likely reasons are if it's sacrificed, if it's legendary and another legendary creature with the same name is controlled by the same player, or if its toughness is 0 or less.")
        ruling("2009-10-01", "If you control any creatures as the triggered ability resolves, you must sacrifice one. You can't choose to sacrifice Eldrazi Monument instead. You sacrifice the Monument only if you had no creatures to sacrifice.")
    }
}
