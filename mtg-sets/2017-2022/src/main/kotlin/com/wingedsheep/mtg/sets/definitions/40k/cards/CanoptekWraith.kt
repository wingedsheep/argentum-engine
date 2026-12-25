package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CanoptekWraith = card("Canoptek Wraith") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Wraith"
    power = 2
    toughness = 1
    oracleText = "Wraith Form — This creature can't be blocked.\n" +
        "Transdimensional Scout — When this creature deals combat damage to a player, you may pay {3} and " +
        "sacrifice it. If you do, choose a land you control. Then search your library for up to two basic " +
        "land cards which have the same name as the chosen land, put them onto the battlefield tapped, " +
        "then shuffle."

    flags(AbilityFlag.CANT_BE_BLOCKED)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.MayPay(
            ManaCost.parse("{3}"),
            Effects.IfYouDo(
                Effects.SacrificeTarget(EffectTarget.Self),
                Effects.Pipeline {
                    val lands = gather(GameObjectFilter.Land.youControl())
                    val land = chooseExactly(1, lands, prompt = "Choose a land you control", useTargetingUI = true)
                    val name = storeCardName(land)
                    run(Patterns.Library.searchLibrary(
                        filter = GameObjectFilter.BasicLand.namedFromVariable(name), count = 2,
                        destination = SearchDestination.BATTLEFIELD, entersTapped = true
                    ))
                },
                successCriterion = SuccessCriterion.PermanentsSacrificed
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "153★"
        artist = "Hector Ortiz"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02e11c4e-15b3-41b5-8bf7-2eb8ebf1bef3.jpg?1783920823"
        ruling("2022-10-07", "Canoptek Wraith has received an update to its Oracle text to make it clearer that the two lands must have the same name as each other. Its triggered ability now reads \"When Canoptek Wraith deals combat damage to a player, you may pay {3} and sacrifice it. If you do, choose a land you control. Then search your library for up to two basic land cards which have the same name as the chosen land, put them onto the battlefield tapped, then shuffle.\"")
    }
}
