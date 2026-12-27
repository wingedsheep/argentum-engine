package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LightningPhoenix = card("Lightning Phoenix") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phoenix"
    power = 2
    toughness = 2
    oracleText = "Flying, haste\n" +
        "This creature can't block.\n" +
        "At the beginning of your end step, if an opponent was dealt 3 or more damage this turn, you may pay {R}. If you do, return this card from your graveyard to the battlefield."

    keywords(Keyword.FLYING, Keyword.HASTE)

    staticAbility {
        ability = CantBlock()
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.greatestAmongPlayers(DynamicAmounts.damageReceivedThisTurn(), Player.EachOpponent),
            ComparisonOperator.GTE, 3
        )
        effect = Effects.MayPay(
            cost = ManaCost.parse("{R}"),
            then = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b52a3f11-6d55-4492-9a2c-c128c09b3d77.jpg?1783930502"
        ruling("2020-06-23", "Lightning Phoenix's last ability looks at how much damage was dealt to opponents in the turn, even if it wasn't in your graveyard when the damage was dealt. It doesn't care if opponents gained life, even if they gained more than they were dealt damage.")
        ruling("2020-06-23", "Lightning Phoenix's last ability triggers only if it's in your graveyard as your end step begins and only if an opponent was dealt 3 or more damage before your end step begins.")
        ruling("2020-06-23", "If an opponent is dealt 3 or more damage and loses the game, Lightning Phoenix's ability triggers as your end step begins.")
    }
}
