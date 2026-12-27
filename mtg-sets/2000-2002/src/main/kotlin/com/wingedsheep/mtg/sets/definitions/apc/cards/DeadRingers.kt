package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DeadRingers = card("Dead Ringers") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy two target nonblack creatures unless either one is a color the other isn't. They can't be " +
        "regenerated."

    spell {
        targets(TargetFilter.Creature.notColor(Color.BLACK), 2)
        val sameColors = Color.entries.map { color ->
            val hasColor = GameObjectFilter.Any.withColor(color, fixedColor = true)
            val first = Conditions.TargetMatchesFilter(hasColor, targetIndex = 0)
            val second = Conditions.TargetMatchesFilter(hasColor, targetIndex = 1)
            Conditions.Any(
                Conditions.All(first, second),
                Conditions.All(Conditions.Not(first), Conditions.Not(second))
            )
        }
        effect = Effects.Pipeline {
            val legal = gather(CardSource.ChosenTargets)
            ifNotEmpty(legal, minSize = 2) {
                run(Effects.If(Conditions.All(*sameColors.toTypedArray()), Effects.Pipeline {
                    destroy(legal, noRegenerate = true)
                }))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "37"
        artist = "Greg Staples"
        flavorText = "\"Beautiful, isn't it?\" crowed Crovax. \"They fought together. Now they will die together.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b78028c-3ebd-432d-b628-e1fa284f08f3.jpg?1783945349"
        ruling("2004-10-04", "Both of the target creatures must be exactly the same color or combination of colors. Both being colorless is also okay. If they differ in any way, you can still cast the spell, but it does not do anything on resolution.")
        ruling("2004-10-04", "Colors are checked on resolution.")
    }
}
