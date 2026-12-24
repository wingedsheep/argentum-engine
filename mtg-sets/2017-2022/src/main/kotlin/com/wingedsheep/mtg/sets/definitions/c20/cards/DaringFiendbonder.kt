package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DaringFiendbonder = card("Daring Fiendbonder") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Warlock"
    power = 5
    toughness = 1
    oracleText = "Haste\n" +
        "This creature attacks each combat if able.\n" +
        "{1}{B}, Exile this card from your graveyard: Put an indestructible counter on target creature. " +
        "Activate only as a sorcery."

    keywords(Keyword.HASTE)

    staticAbility {
        ability = MustAttack(GroupFilter.source())
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.ExileSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.INDESTRUCTIBLE, 1, t)
        activateFromZone = Zone.GRAVEYARD
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Yongjae Choi"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27dd910a-a3ca-46ac-9350-f2a22496f4e6.jpg?1783931218"
        ruling("2020-04-17", "If Daring Fiendbonder can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, the player isn't forced to pay that cost, so it doesn't have to attack in that case either.")
    }
}
