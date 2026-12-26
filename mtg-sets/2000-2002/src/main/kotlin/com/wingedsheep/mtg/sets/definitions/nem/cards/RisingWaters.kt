package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val RisingWaters = card("Rising Waters") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Lands don't untap during their controllers' untap steps.\n" +
        "At the beginning of each player's upkeep, that player untaps a land they control."

    staticAbility {
        ability = UntapLimitPerStep(GameObjectFilter.Land, max = 0)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val land = chooseExactly(
                1, from = gather(GameObjectFilter.Land, Player.TriggeringPlayer),
                chooser = Chooser.TriggeringPlayer,
                prompt = "Choose a land you control to untap",
                useTargetingUI = true
            )
            run(Effects.TapCollection(land, tap = false))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Scott M. Fischer"
        flavorText = "Rising waters, sinking hope."
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec9c84db-cf45-43e1-b38f-8bbf53cf088b.jpg?1783945834"
    }
}
