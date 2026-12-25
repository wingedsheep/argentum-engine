package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StorvaldFrostGiantJarl = card("Storvald, Frost Giant Jarl") {
    manaCost = "{4}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Giant"
    power = 7
    toughness = 7
    oracleText = "Ward {3}\n" +
        "Other creatures you control have ward {3}.\n" +
        "Whenever Storvald enters or attacks, choose one or both —\n" +
        "• Target creature has base power and toughness 7/7 until end of turn.\n" +
        "• Target creature has base power and toughness 1/1 until end of turn."

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{3}")))

    staticAbility {
        ability = GrantWard(WardCost.Mana("{3}"), GroupFilter.AllCreaturesYouControl.other())
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.Modal(
            modes = listOf(
                mode("Set target creature’s base power and toughness to 7/7") {
                    val creature = target(TargetFilter.Creature)
                    effect = Effects.SetBasePowerAndToughness(7, 7, creature)
                },
                mode("Set target creature’s base power and toughness to 1/1") {
                    val creature = target(TargetFilter.Creature)
                    effect = Effects.SetBasePowerAndToughness(1, 1, creature)
                }
            ),
            chooseCount = 2, minChooseCount = 1
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "55"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a5a45a7-d159-4821-8916-697b92fb80bf.jpg?1783926238"
        ruling("2021-07-23", "Storvald's triggered ability will overwrite any previous effects that set the creature's power and toughness to specific numbers. Effects that otherwise modify that creature's power and toughness will still apply no matter when they took effect. The same is true for +1/+1 counters.")
        ruling("2021-07-23", "You can choose the same creature as the target for both modes if you wanted to—I don't know . . . give it a small taste of phenomenal cosmic power before shrinking it so it could live in an itty-bitty living space?")
        ruling("2021-07-23", "If you choose both modes, the effects will happen in the listed order.")
        ruling("2021-07-23", "If a player casts a spell that targets multiple permanents their opponent controls with ward, each of those ward abilities will trigger. If that player doesn't pay for all of them, the spell will be countered.")
    }
}
