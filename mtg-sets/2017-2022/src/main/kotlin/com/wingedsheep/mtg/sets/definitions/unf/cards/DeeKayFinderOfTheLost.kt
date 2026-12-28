package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeeKayFinderOfTheLost = card("Dee Kay, Finder of the Lost") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "BU"
    typeLine = "Legendary Creature — Zombie Employee"
    power = 1
    toughness = 4
    oracleText = "When Dee Kay enters, open an Attraction.\n" +
        "Whenever you roll a 2, each opponent loses 1 life and you gain 1 life.\n" +
        "Whenever you roll a 4, you may tap or untap target artifact or creature.\n" +
        "Whenever you roll a 6, return target creature card from your graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    triggeredAbility {
        trigger = Triggers.you.rollsDie(2, 2)
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(1)
    }

    triggeredAbility {
        trigger = Triggers.you.rollsDie(4, 4)
        val permanent = target(TargetFilter.CreatureOrArtifact)
        effect = Effects.May(Effects.Modal(
            modes = listOf(
                Mode.noTarget(Effects.Tap(permanent), "Tap that permanent"),
                Mode.noTarget(Effects.Untap(permanent), "Untap that permanent")
            ),
            countsAsModalSpell = false
        ))
    }

    triggeredAbility {
        trigger = Triggers.you.rollsDie(6, 6)
        effect = Effects.ReturnToHandFromGraveyard(target(TargetFilter.CreatureInYourGraveyard))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "167"
        artist = "Vladimir Krisetskiy"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/6607b2ac-e196-4586-b7a5-7c68621084c4.jpg?1783920541"
        ruling("2022-10-07", "If the spell or ability that caused you to roll a die includes any effects due to the result, resolve those effects before putting Dee Kay's triggered abilities on the stack.")
        ruling("2022-10-07", "If you roll a 2, a 4, or a 6 while rolling to visit your attractions, and one or more visit abilities also trigger from that roll, you choose the order in which those abilities and Dee Kay's ability go on the stack. You can have Dee Kay's ability resolve before those visit abilities, after them, or in between any of them.")
        ruling("2022-10-07", "It doesn't matter why you rolled a die or how many sides that die has: if you roll a 2, a 4, or a 6, the corresponding ability will trigger.")
        ruling("2022-10-07", "If you roll more than one die at a time, Dee Kay's abilities will trigger for each corresponding result. For example, if I roll 2, 2, and 4 on three six-sided dice, her second ability will trigger twice and her third ability will trigger once.")
    }
}
