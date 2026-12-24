package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CrimsonHonorGuard = card("Crimson Honor Guard") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Vampire Knight"
    power = 4
    toughness = 5
    oracleText = "Trample\n" +
        "At the beginning of each player's end step, this creature deals 4 damage to that player unless " +
        "they control a commander."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.battlefield(Player.ActivePlayer, GameObjectFilter.Permanent.commander()).count(),
                ComparisonOperator.EQ, 0,
            ),
            then = Effects.DealDamage(4, EffectTarget.PlayerRef(Player.ActivePlayer)),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Kieran Yanner"
        flavorText = "The finest soldiers aren't worth a whit without a set of hands to lead them and a set of eyes to guide them."
        imageUri = "https://cards.scryfall.io/normal/front/9/5/9597255c-2657-40e4-855f-c8701a70aa39.jpg?1783935943"
        ruling("2017-08-25", "Crimson Honor Guard's last ability triggers at the beginning of each player's end step whether that player controls a commander or not. Whether that player controls a commander is checked only as the ability resolves.")
        ruling("2017-08-25", "The player could control any player's commander to satisfy Crimson Honor Guard's ability. If a player gains control of another player's commander “until end of turn,” the player who gained control of it will still control that commander during the end step.")
        ruling("2017-08-25", "Crimson Honor Guard will deal 4 damage to you, too, if you don't control a commander.")
    }
}
