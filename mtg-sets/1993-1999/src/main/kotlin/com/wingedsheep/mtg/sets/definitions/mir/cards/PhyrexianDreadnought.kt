package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhyrexianDreadnought = card("Phyrexian Dreadnought") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Dreadnought"
    power = 12
    toughness = 12
    oracleText = "Trample\n" +
        "When this creature enters, sacrifice it unless you sacrifice any number of creatures with total " +
        "power 12 or greater."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature, player = Player.You)
            val chosen = chooseAnyNumber(
                from = creatures,
                restrictions = listOf(SelectionRestriction.TotalPowerAtLeast(12)),
                useTargetingUI = true,
                prompt = "Sacrifice creatures with total power 12 or greater, or choose none to sacrifice Phyrexian Dreadnought",
                selectedLabel = "Sacrifice"
            )
            ifNotEmpty(chosen) {
                sacrifice(chosen)
            } orElse {
                run(Effects.SacrificeTarget(EffectTarget.Self))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "315"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b8197b9-0cd1-4fa1-9668-d1b5f1759151.jpg?1783947042"
        ruling("2013-04-15", "If you are unable to sacrifice 12 power worth of creatures, then you cannot choose that option; in that case, you must sacrifice Phyrexian Dreadnought.")
        ruling("2007-07-15", "Reverted to its original wording, this now has an \"enters\" triggered ability. During resolution of the triggered ability, you choose one option or the other.")
        ruling("2007-07-15", "If the Dreadnought is no longer on the battlefield when the triggered ability resolves, you may still choose either option.")
        ruling("2004-10-04", "The sacrifices are simultaneous, not one at a time.")
        ruling("2004-10-04", "Phasing in does not trigger \"enters\" abilities, so you don't have to sacrifice again if it phases in.")
    }
}
