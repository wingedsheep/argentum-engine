package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val MistofStagnation = card("Mist of Stagnation") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Permanents don't untap during their controllers' untap steps.\n" +
        "At the beginning of each player's upkeep, that player chooses a permanent for each card in their graveyard, then untaps those permanents."

    staticAbility {
        ability = UntapLimitPerStep(GameObjectFilter.Permanent, max = 0)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            // Even untapped permanents and other players' permanents are legal choices.
            val chosen = chooseExactly(
                DynamicAmounts.cardsInYourGraveyard(Player.TriggeringPlayer),
                from = gather(GroupFilter.AllPermanents),
                chooser = Chooser.TriggeringPlayer,
                prompt = "Choose a permanent to untap for each card in your graveyard.",
                useTargetingUI = true,
            )
            run(Effects.TapCollection(chosen, tap = false))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Mike Ploog"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76d03121-9515-4101-9d60-e01225533f44.jpg"
    }
}
