package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.div
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val BrassInfiniscope = card("Brass Infiniscope") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add {C}{C}. When you next cast a spell with {X} in its mana cost this turn, you draw a card " +
        "and gain half X life, rounded down."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(2) then Effects.CreateDelayedTrigger(
            trigger = Triggers.you.casts(GameObjectFilter.Any.hasXInManaCost()),
            fireOnce = true,
            effect = Effects.DrawCards(1) then Effects.GainLife(DynamicAmounts.xValueOfTriggeringSpell() / 2)
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Nino Vecia"
        flavorText = "Styluses are tools used by students to channel their magic. For young Quandrix mages, they can help navigate difficult calculations and focus perspective."
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7dbab676-0bc4-47a8-9fd2-1f58c6bd71bd.jpg?1783903849"
        ruling("2026-03-20", "The value of X in the delayed triggered ability created by Brass Infiniscope's ability is the value of X of the spell you cast as it exists on the stack when that ability resolves. (Usually this will be the same as the value chosen for X when the spell was cast.)")
        ruling("2026-03-20", "The delayed triggered ability created by Brass Infiniscope's ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack without resolving. In that case, use the value of X as that spell last existed on the stack to determine the value of X for the delayed triggered ability.")
        ruling("2026-03-20", "You'll only gain half X life no matter how many instances of {X} are in the mana cost of the spell you cast.")
    }
}
