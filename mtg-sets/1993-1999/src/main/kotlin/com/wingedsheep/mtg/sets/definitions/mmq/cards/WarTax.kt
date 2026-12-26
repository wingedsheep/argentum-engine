package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AttackTax
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WarTax = card("War Tax") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{X}{U}: This turn, creatures can't attack unless their controller pays {X} for each attacking " +
        "creature they control."

    activatedAbility {
        cost = Costs.Mana("{X}{U}")
        effect = Effects.GrantStaticAbility(
            ability = AttackTax(DynamicAmounts.xValue(), coversAllDefenders = true),
            target = EffectTarget.Controller
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "113"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        flavorText = "The worst thing about being a depraved pirate is having to work with a bunch of depraved pirates."
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7c15159-8466-43e5-9dc5-a8cc94619931.jpg?1783945957"
        ruling("2007-02-01", "In the Two-Headed Giant format, you still only have to pay once per creature.")
        ruling("2004-10-04", "You can choose X=0. This doesn’t have an effect most of the time, but it does mean that creatures can’t attack unless the controller chooses to pay the cost (a cost of zero is not automatically paid, so the controller can choose to not pay).")
        ruling("2004-10-04", "The ability only applies to attackers declared after it resolves. It will not add costs to any attackers already announced.")
    }
}
