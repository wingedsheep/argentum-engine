package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RoarOfResistance = card("Roar of Resistance") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Creature tokens you control have haste.\n" +
        "Whenever one or more creatures attack, you may pay {1}{R}. If you do, creatures attacking your " +
        "opponents and/or planeswalkers they control get +2/+0 until end of turn."

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.youControl().token()))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacks()
        effect = Effects.MayPay(
            ManaCost.parse("{1}{R}"),
            Patterns.Group.modifyStatsForAll(
                2, 0, GroupFilter(GameObjectFilter.Creature.attackingAnOpponentOrTheirPlaneswalkers())
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5eb9570-6203-4a03-9a3e-e5c679df5903.jpg?1783918159"
        ruling("2023-02-04", "Roar of Resistance's last ability triggers whenever any creatures attack, not just whenever creatures you control attack.")
    }
}
