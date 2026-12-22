package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DreamTides = card("Dream Tides") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Creatures don't untap during their controllers' untap steps.\n" +
        "At the beginning of each player's upkeep, that player may choose any number of tapped nongreen " +
        "creatures they control and pay {2} for each creature chosen this way. If the player does, untap " +
        "those creatures."

    staticAbility {
        ability = UntapLimitPerStep(GameObjectFilter.Creature, 0)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val eligible = gather(CardSource.ControlledPermanents(
                player = Player.TriggeringPlayer,
                filter = GameObjectFilter.Creature.notColor(Color.GREEN).tapped()
            ))
            val chosen = chooseAnyNumber(
                from = eligible,
                chooser = Chooser.TriggeringPlayer,
                useTargetingUI = true,
                prompt = "Choose tapped nongreen creatures to untap for {2} each",
                restrictions = listOf(SelectionRestriction.MaxAffordablePayment(
                    manaPerSelected = 2,
                    payer = Player.TriggeringPlayer
                ))
            )
            ifNotEmpty(chosen) {
                run(Effects.MayPay(
                    cost = Effects.PayDynamicMana(chosen.count * 2, payer = Player.TriggeringPlayer),
                    decisionMaker = EffectTarget.PlayerRef(Player.TriggeringPlayer),
                    then = Effects.TapCollection(chosen, tap = false),
                    descriptionOverride = "Pay {2} for each chosen creature to untap them?"
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Jerry Tiritilli"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bd292a0-ec08-4250-8d75-0802e985d6e6.jpg?1783947002"
        ruling("2006-02-01", "You can only untap nongreen creatures once, since this has a beginning of upkeep triggered ability.")
    }
}
