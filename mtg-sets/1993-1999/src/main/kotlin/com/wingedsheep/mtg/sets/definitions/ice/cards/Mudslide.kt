package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Mudslide = card("Mudslide") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Creatures without flying don't untap during their controllers' untap steps.\n" +
        "At the beginning of each player's upkeep, that player may choose any number of tapped creatures " +
        "without flying they control and pay {2} for each creature chosen this way. If the player does, " +
        "untap those creatures."

    val grounded = GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING)

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name, GroupFilter(grounded))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val tapped = gather(CardSource.BattlefieldMatching(filter = grounded.tapped(), player = Player.ActivePlayer))
            val chosen = chooseAnyNumber(tapped, chooser = Chooser.TriggeringPlayer, prompt = "Choose creatures to untap for {2} each")
            ifNotEmpty(chosen) {
                run(Effects.MayPay(
                    cost = Effects.PayDynamicMana(chosen.count, Player.ActivePlayer, ManaCost.parse("{2}")),
                    decisionMaker = EffectTarget.PlayerRef(Player.ActivePlayer),
                    then = Effects.ForEachInCollection(chosen, Effects.Untap(EffectTarget.IterationEntity))
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "204"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/65acce56-8674-471e-9d5e-91b7e3f672c1.jpg?1783947486"
        ruling("2008-10-01", "First the player chooses all the tapped creatures they would like to untap this way. Then the entire payment is made at once, then all of those creatures untap at the same time. If the entire payment can’t be paid (because the player chose too many creatures, for example), none of it is paid and none of those creatures untap.")
    }
}
